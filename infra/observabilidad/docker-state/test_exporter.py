import http.client
import threading
import unittest
from unittest.mock import patch
from http.server import ThreadingHTTPServer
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
        for path in ("/containers/" + "a"*64 + "/stats?stream=false", "/v1.53/containers/json", "/version", "/_ping"):
            self.assertTrue(exporter.permitted_path(path), path)
        for path in ("/images/json", "/containers/create", "/containers/" + "a"*64 + "/archive", "/volumes", "/exec/abc/start"):
            self.assertFalse(exporter.permitted_path(path), path)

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

