import hashlib
import json
import tempfile
import threading
import unittest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

from local_engine import _reply, LocalError, verify_model, LIMIT

TOKEN = "fixture_test_token_" + "a" * 32

class EngineTest(unittest.TestCase):
    def setUp(self):
        self.calls = []
        self.status = 200
        self.body = json.dumps({"choices": [{"message": {"content": "Olá, senhor Lucas!"}}]}).encode()
        test = self
        class Handler(BaseHTTPRequestHandler):
            def do_POST(self):
                test.calls.append((self.path, self.headers.get("Authorization"),
                                   json.loads(self.rfile.read(int(self.headers["Content-Length"])))))
                self.send_response(test.status)
                if test.status == 302:
                    self.send_header("Location", "http://127.0.0.1:1/other")
                self.send_header("Content-Length", str(len(test.body)))
                self.end_headers()
                try:
                    self.wfile.write(test.body)
                except (BrokenPipeError, ConnectionResetError):
                    pass
            def log_message(self, *_):
                pass
        self.server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()
    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.thread.join()
    def send(self, text="Olá", token=TOKEN, approved=True, context=""):
        return _reply(text, token, approved, context, self.server.server_port)
    def test_http_contract(self):
        self.assertEqual(self.send(context="Prefiro respostas curtas."), "Olá, senhor Lucas!")
        path, auth, body = self.calls[0]
        self.assertEqual(path, "/v1/chat/completions")
        self.assertEqual(auth, "Bearer " + TOKEN)
        self.assertEqual(body["model"], "mahoraga")
        self.assertFalse(body["stream"])
        self.assertEqual(body["max_tokens"], 512)
        self.assertIn("Prefiro respostas curtas.", body["messages"][1]["content"])
    def test_no_consent_or_bad_token(self):
        for kw in ({"approved": False}, {"token": "bad\r\nheader"}):
            with self.assertRaises(LocalError):
                self.send(**kw)
        self.assertEqual(self.calls, [])
    def test_strict_consent_and_types(self):
        for kw in ({"approved": 1}, {"approved": "yes"}, {"text": None},
                   {"context": False}, {"token": None}):
            with self.assertRaises(LocalError):
                self.send(**kw)
        self.assertEqual(self.calls, [])
    def test_nested_invalid_response(self):
        self.body = b"[" * 2000 + b"]" * 2000
        with self.assertRaises(LocalError):
            self.send()
    def test_rh_and_bounds(self):
        for kw in ({"text": "Meu R\u200bH"}, {"context": "espelho de ponto"},
                   {"text": "a" * 4001}, {"context": "a" * 2001}):
            with self.assertRaises(LocalError):
                self.send(**kw)
        self.assertEqual(self.calls, [])
    def test_bad_status_no_redirect(self):
        for status in (302, 401, 429, 503, 500):
            self.status = status
            with self.assertRaises(LocalError):
                self.send()
        self.assertEqual(len(self.calls), 5)
    def test_invalid_and_oversize(self):
        for body in (b"invalid", b'{"choices":[]}', b"x" * (LIMIT + 1),
                     b'{"choices":[{"message":{"content":123}}]}'):
            self.body = body
            with self.assertRaises(LocalError):
                self.send()
    def test_blocks_rh_reply(self):
        self.body = b'{"choices":[{"message":{"content":"TOTVS"}}]}'
        with self.assertRaises(LocalError):
            self.send()
    def test_file_identity_fixture(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "fixture.gguf"
            data = b"GGUFfixture-not-real-weights"
            path.write_bytes(data)
            self.assertEqual(verify_model(path, hashlib.sha256(data).hexdigest()), hashlib.sha256(data).hexdigest())
            with self.assertRaises(LocalError):
                verify_model(path, "0" * 64)
            path.write_bytes(b"fake")
            with self.assertRaises(LocalError):
                verify_model(path, hashlib.sha256(b"fake").hexdigest())
