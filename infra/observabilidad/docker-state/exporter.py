"""Docker inventory includes stopped containers; resource metrics are collected by OTel docker_stats."""
import http.client
import json
import os
import socket
import re
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import quote
from urllib.parse import parse_qsl, urlencode, urlsplit, urlunsplit

STATES = ("created", "running", "paused", "restarting", "removing", "exited", "dead")
HEALTH = ("none", "starting", "healthy", "unhealthy")
PROJECT = os.environ.get("COMPOSE_PROJECT_NAME", "")

class DockerConnection(http.client.HTTPConnection):
    def __init__(self):
        super().__init__("localhost", timeout=5)
    def connect(self):
        self.sock = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
        self.sock.settimeout(self.timeout)
        self.sock.connect("/var/run/docker.sock")

def get(path):
    connection = DockerConnection()
    try:
        connection.request("GET", path)
        response = connection.getresponse()
        if response.status != 200:
            raise RuntimeError("Docker API returned " + str(response.status))
        return json.load(response)
    finally:
        connection.close()

def label(value):
    return str(value).replace("\\", "\\\\").replace("\n", "\\n").replace('"', '\\"')

def inventory(containers, inspect):
    lines = []
    for container in containers:
        labels = container.get("Labels", {})
        if PROJECT and labels.get("com.docker.compose.project") != PROJECT:
            continue
        name = labels.get("com.docker.compose.service", container["Names"][0].lstrip("/"))
        details = inspect(container["Id"])
        state = details.get("State", {})
        tags = 'service_name="' + label(name) + '",container_name="' + label(details.get("Name", "").lstrip("/")) + '"'
        for status in STATES:
            lines.append('donatrack_container_state{' + tags + ',state="' + status + '"} ' + str(int(state.get("Status") == status)))
        health = state.get("Health", {}).get("Status", "none")
        for status in HEALTH:
            lines.append('donatrack_container_health{' + tags + ',health="' + status + '"} ' + str(int(health == status)))
        lines.append("donatrack_container_restarts_total{" + tags + "} " + str(details.get("RestartCount", 0)))
    return lines

class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path != "/metrics":
            self.send_error(404)
            return
        try:
            containers = get("/containers/json?all=true")
            lines = inventory(containers, lambda container_id: get("/containers/" + quote(container_id, safe="") + "/json"))
            lines.append("donatrack_docker_scrape_success 1")
        except (OSError, ValueError, RuntimeError, http.client.HTTPException):
            lines = ["donatrack_docker_scrape_success 0"]
        body = ("\n".join(lines) + "\n").encode()
        self.send_response(200)
        self.send_header("Content-Type", "text/plain; version=0.0.4; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)
    def log_message(self, format, *args):
        pass

def permitted_path(path):
    path = re.sub(r"^/v[0-9.]+/", "/", urlsplit(path).path)
    return path in ("/version", "/_ping", "/info", "/containers/json", "/events") or bool(
        re.fullmatch(r"/containers/[a-f0-9]{12,64}/(json|stats|logs)", path))

def scoped_events_path(path):
    if not PROJECT:
        raise ValueError("COMPOSE_PROJECT_NAME is required for events")
    parts = urlsplit(path)
    query = parse_qsl(parts.query, keep_blank_values=True)
    values = [value for key, value in query if key == "filters"]
    if len(values) > 1:
        raise ValueError("Duplicate event filters")
    filters = json.loads(values[0]) if values else {}
    if not isinstance(filters, dict):
        raise ValueError("Invalid event filters")
    for key, value in filters.items():
        # Moby's Go client sends value sets as objects; the API also accepts lists.
        if isinstance(value, dict) and all(isinstance(enabled, bool) for enabled in value.values()):
            filters[key] = [item for item, enabled in value.items() if enabled]
        elif not isinstance(value, list) or not all(isinstance(item, str) for item in value):
            raise ValueError("Invalid event filters")
    # Replace these filters: multiple values can mean OR and widen access.
    filters["type"] = ["container"]
    filters["label"] = ["com.docker.compose.project=" + PROJECT]
    query = [(key, value) for key, value in query if key != "filters"]
    query.append(("filters", json.dumps(filters)))
    return urlunsplit(("", "", parts.path, urlencode(query), ""))

def sanitized_details(details):
    # Never expose Config.Env, command arguments, mounts or filesystem locations.
    state = details.get("State", {})
    safe_state = {key: state[key] for key in ("Status", "Running", "Paused", "Restarting", "OOMKilled", "Dead", "Pid", "ExitCode", "StartedAt", "FinishedAt") if key in state}
    if "Health" in state:
        safe_state["Health"] = {key: state["Health"][key] for key in ("Status", "FailingStreak") if key in state["Health"]}
    network = details.get("NetworkSettings", {})
    config = details.get("Config") or {}
    host = details.get("HostConfig") or {}
    # docker_stats dereferences HostConfig even when no CPU limit is configured.
    safe_host = {key: host[key] for key in (
        "CpuShares", "CpuPeriod", "CpuQuota", "NanoCpus", "CpusetCpus",
        "CpuCount", "CpuPercent", "Memory", "MemorySwap", "MemoryReservation", "PidsLimit"
    ) if key in host}
    return {key: details[key] for key in ("Id", "Name", "Image", "RestartCount") if key in details} | {
        "State": safe_state,
        "HostConfig": safe_host,
        "NetworkSettings": {key: network[key] for key in ("Networks", "Ports") if key in network},
        "Config": {key: config[key] for key in ("Labels", "Tty", "Hostname", "Image") if key in config}}

class ReadOnlyProxy(BaseHTTPRequestHandler):
    def do_HEAD(self):
        # Docker clients negotiate their API version with HEAD /_ping.
        if re.sub(r"^/v[0-9.]+/", "/", urlsplit(self.path).path) != "/_ping":
            self.send_error(405)
            return
        connection = DockerConnection()
        try:
            connection.request("HEAD", self.path)
            response = connection.getresponse()
            self.send_response(response.status)
            for name in ("API-Version", "Docker-Experimental", "OSType"):
                value = response.getheader(name)
                if value:
                    self.send_header(name, value)
            self.end_headers()
        except (OSError, http.client.HTTPException):
            self.close_connection = True
        finally:
            connection.close()
    def do_GET(self):
        if not permitted_path(self.path):
            self.send_error(403)
            return
        route = re.sub(r"^/v[0-9.]+/", "/", urlsplit(self.path).path)
        upstream_path = self.path
        if route == "/events":
            try:
                upstream_path = scoped_events_path(self.path)
            except ValueError:
                self.send_error(400)
                return
        connection = None
        try:
            match = re.fullmatch(r"/containers/([a-f0-9]{12,64})/(json|stats|logs)", route)
            if match:
                details = get("/containers/" + match[1] + "/json")
                if PROJECT and details.get("Config", {}).get("Labels", {}).get("com.docker.compose.project") != PROJECT:
                    self.send_error(403)
                    return
            if route == "/containers/json":
                data = [c for c in get(self.path) if not PROJECT or c.get("Labels", {}).get("com.docker.compose.project") == PROJECT]
                # Docker's list endpoint includes the original command, which can carry secrets.
                for item in data:
                    item.pop("Command", None)
                    item.pop("Mounts", None)
                self.json_response(data)
            elif route.endswith("/json") and match:
                self.json_response(sanitized_details(details))
            elif route == "/info":
                data = get(self.path)
                self.json_response({key: data.get(key) for key in ("NCPU", "MemTotal", "OSType", "Containers", "ContainersRunning", "ContainersStopped")})
            else:
                connection = DockerConnection()
                connection.request("GET", upstream_path)
                response = connection.getresponse()
                if (route == "/events" or (match and match[2] in ("logs", "stats"))) and connection.sock is not None:
                    connection.sock.settimeout(None)
                self.send_response(response.status)
                self.send_header("Content-Type", response.getheader("Content-Type", "application/json"))
                for name in ("API-Version", "Docker-Experimental", "OSType"):
                    value = response.getheader(name)
                    if value:
                        self.send_header(name, value)
                self.end_headers()
                while chunk := response.read1(65536):
                    self.wfile.write(chunk)
                    self.wfile.flush()
        except (OSError, ValueError, RuntimeError, http.client.HTTPException):
            self.close_connection = True
        finally:
            if connection:
                connection.close()
    def json_response(self, data):
        body = json.dumps(data).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)
    def do_POST(self):
        self.send_error(405)
    do_DELETE = do_PUT = do_PATCH = do_POST
    def log_message(self, format, *args):
        pass

if __name__ == "__main__":
    if not PROJECT:
        raise RuntimeError("COMPOSE_PROJECT_NAME is required to scope Docker access")
    threading.Thread(target=ThreadingHTTPServer(("0.0.0.0", 2375), ReadOnlyProxy).serve_forever, daemon=True).start()
    ThreadingHTTPServer(("0.0.0.0", 9105), Handler).serve_forever()

