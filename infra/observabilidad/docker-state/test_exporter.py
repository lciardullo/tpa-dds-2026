import http.client
import json
import threading
import unittest
from unittest.mock import patch
from http.server import ThreadingHTTPServer
from urllib.parse import parse_qs, urlsplit, urlencode
import exporter

class ExporterTest(unittest.TestCase):
    def test_stopped_containers_and_health_are_present(self):
        containers = [{"Id": "a"*64, "Names": ["/demo"], "Labels": {"com.docker.compose.service": "auth-service"}}]
        details = {"Name": "/demo", "State": {"Status": "exited", "Health": {"Status": "unhealthy"}}, "RestartCount": 3}
        with patch.object(exporter, "PROJECT", ""):
            metrics = "\n".join(exporter.inventory(containers, lambda _: details))
        self.assertIn('state="exited"} 1', metrics)
        self.assertIn('state="running"} 0', metrics)
        self.assertIn('health="unhealthy"} 1', metrics)
        self.assertIn('donatrack_container_restarts_total{service_name="auth-service",container_name="demo"} 3', metrics)

    def test_unrelated_projects_are_not_inspected(self):
        with patch.object(exporter, "PROJECT", "our-project"):
            self.assertEqual([], exporter.inventory([{"Labels": {"com.docker.compose.project": "another"}}], lambda _: self.fail("unexpected inspect")))

    def test_proxy_never_exposes_environment_commands_or_mounts(self):
        safe = exporter.sanitized_details({"Id": "a", "State": {"Health": {"Status": "healthy", "Log": [{"Output": "secret"}]}}, "Config": {"Tty": True, "Env": ["JWT_SECRET=secret"], "Cmd": ["secret"], "Labels": {"com.docker.compose.service": "auth"}}, "Mounts": [{"Source": "secret"}]})
        self.assertNotIn("secret", str(safe))
        self.assertNotIn("Env", str(safe))
        self.assertIn("auth", str(safe))
        self.assertTrue(safe["Config"]["Tty"])
        self.assertEqual("healthy", safe["State"]["Health"]["Status"])

    def test_proxy_path_allowlist(self):
        for path in ("/containers/" + "a"*64 + "/stats?stream=false", "/v1.53/containers/json", "/version", "/_ping", "/events", "/v1.53/events?since=123"):
            self.assertTrue(exporter.permitted_path(path), path)
        for path in ("/images/json", "/containers/create", "/containers/" + "a"*64 + "/archive", "/volumes", "/exec/abc/start"):
            self.assertFalse(exporter.permitted_path(path), path)

    def test_inspect_retains_collector_resources_without_host_secrets(self):
        details = {
            "Id": "a" * 64, "Name": "/donantes", "Image": "sha256:123", "RestartCount": 2,
            "State": {"Status": "running", "StartedAt": "2026-11-21T17:13:01Z"},
            "Config": {"Hostname": "donantes", "Image": "donantes:local", "Tty": False,
                       "Labels": {"com.docker.compose.project": "our-project"}, "Env": ["SECRET=private"], "Cmd": ["private"]},
            "HostConfig": {"CpuShares": 512, "CpuPeriod": 100000, "CpuQuota": 50000,
                           "NanoCpus": 500000000, "CpusetCpus": "0-1", "Memory": 1073741824,
                           "Binds": ["/private:/private"], "LogConfig": {"Config": {"token": "private"}}},
        }
        result = exporter.sanitized_details(details)
        self.assertEqual(512, result["HostConfig"]["CpuShares"])
        self.assertEqual(50000, result["HostConfig"]["CpuQuota"])
        self.assertEqual(100000, result["HostConfig"]["CpuPeriod"])
        self.assertEqual(500000000, result["HostConfig"]["NanoCpus"])
        self.assertEqual("0-1", result["HostConfig"]["CpusetCpus"])
        self.assertEqual(1073741824, result["HostConfig"]["Memory"])
        self.assertEqual("sha256:123", result["Image"])
        self.assertEqual("donantes:local", result["Config"]["Image"])
        self.assertEqual("donantes", result["Config"]["Hostname"])
        self.assertNotIn("private", json.dumps(result))
        self.assertEqual({}, exporter.sanitized_details({})["HostConfig"])

    def test_events_accept_moby_go_client_value_sets(self):
        filters = {"type": {"container": True}, "event": {"start": True, "die": True, "pause": False}}
        path = "/v1.44/events?" + urlencode({"filters": json.dumps(filters)})
        with patch.object(exporter, "PROJECT", "our-project"):
            forwarded = parse_qs(urlsplit(exporter.scoped_events_path(path)).query)
        result = json.loads(forwarded["filters"][0])
        self.assertEqual(["start", "die"], result["event"])
        self.assertEqual(["container"], result["type"])
        self.assertEqual(["com.docker.compose.project=our-project"], result["label"])

    def test_events_are_always_scoped_to_project_containers(self):
        filters = {"type": ["image"], "label": ["com.docker.compose.project=other"], "event": ["start", "die"]}
        path = "/v1.53/events?" + urlencode({"since": "123", "until": "456", "filters": json.dumps(filters)})
        with patch.object(exporter, "PROJECT", "our-project"):
            result = urlsplit(exporter.scoped_events_path(path))
        query = parse_qs(result.query)
        scoped = json.loads(query["filters"][0])
        self.assertEqual("/v1.53/events", result.path)
        self.assertEqual(["container"], scoped["type"])
        self.assertEqual(["com.docker.compose.project=our-project"], scoped["label"])
        self.assertEqual(["start", "die"], scoped["event"])
        self.assertEqual(["123"], query["since"])
        self.assertEqual(["456"], query["until"])

    def test_events_fail_closed_for_missing_project_or_invalid_filters(self):
        with patch.object(exporter, "PROJECT", ""):
            with self.assertRaises(ValueError):
                exporter.scoped_events_path("/events")
        with patch.object(exporter, "PROJECT", "our-project"):
            for query in ("filters=invalid", "filters=[]", "filters=null", "filters=%7B%22event%22%3A%22start%22%7D", "filters={}&filters={}",
                          "filters=" + json.dumps({"event": {"start": "true"}})):
                with self.subTest(query=query), self.assertRaises(ValueError):
                    exporter.scoped_events_path("/events?" + query)

    def test_http_events_forward_scoped_stream_without_idle_timeout(self):
        server = ThreadingHTTPServer(("127.0.0.1", 0), exporter.ReadOnlyProxy)
        threading.Thread(target=server.serve_forever, daemon=True).start()
        try:
            with patch.object(exporter, "PROJECT", "our-project"), patch.object(exporter, "DockerConnection") as docker:
                response = docker.return_value.getresponse.return_value
                response.status = 200
                response.getheader.side_effect = lambda name, default=None: default
                response.read1.side_effect = [b'{"Type":"container","Action":"start"}\n', b'']
                client = http.client.HTTPConnection(*server.server_address, timeout=3)
                client.request("GET", "/v1.53/events?" + urlencode({"since": "123", "filters": json.dumps({"event": {"start": True, "die": True}})}))
                result = client.getresponse()
                self.assertEqual(200, result.status)
                self.assertIn(b'"Action":"start"', result.read())
                forwarded = docker.return_value.request.call_args.args
                self.assertEqual("GET", forwarded[0])
                filters = json.loads(parse_qs(urlsplit(forwarded[1]).query)["filters"][0])
                self.assertEqual(["com.docker.compose.project=our-project"], filters["label"])
                self.assertEqual(["start", "die"], filters["event"])
                docker.return_value.sock.settimeout.assert_called_once_with(None)
                docker.return_value.close.assert_called_once()
                client.close()
        finally:
            server.shutdown()
            server.server_close()

    def test_http_proxy_rejects_mutations_and_other_project(self):
        server = ThreadingHTTPServer(("127.0.0.1", 0), exporter.ReadOnlyProxy)
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        try:
            for method in ("POST", "PUT", "PATCH", "DELETE"):
                client = http.client.HTTPConnection(*server.server_address)
                client.request(method, "/containers/create", body=b"{}")
                self.assertEqual(405, client.getresponse().status)
                client.close()
            with patch.object(exporter, "PROJECT", "our-project"), patch.object(exporter, "get", return_value={"Config": {"Labels": {"com.docker.compose.project": "other"}}}):
                client = http.client.HTTPConnection(*server.server_address)
                client.request("GET", "/containers/" + "a"*64 + "/json")
                self.assertEqual(403, client.getresponse().status)
                client.close()
        finally:
            server.shutdown()
            server.server_close()

    def test_docker_api_negotiation_head_is_read_only(self):
        server = ThreadingHTTPServer(("127.0.0.1", 0), exporter.ReadOnlyProxy)
        threading.Thread(target=server.serve_forever, daemon=True).start()
        try:
            with patch.object(exporter, "DockerConnection") as docker:
                response = docker.return_value.getresponse.return_value
                response.status = 200
                response.getheader.side_effect = lambda name: "1.53" if name == "API-Version" else None
                client = http.client.HTTPConnection(*server.server_address)
                client.request("HEAD", "/_ping")
                result = client.getresponse()
                self.assertEqual(200, result.status)
                self.assertEqual("1.53", result.getheader("API-Version"))
                self.assertEqual(b"", result.read())
                docker.return_value.request.assert_called_once_with("HEAD", "/_ping")
                client.close()
        finally:
            server.shutdown()
            server.server_close()

if __name__ == "__main__":
    unittest.main()

