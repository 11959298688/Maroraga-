"""Real HTTP round trip through the bridge and engine client, fake inference only."""
import http.client
import json
import threading
import unittest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from server import LocalServer
import local_engine

TOKEN = "fixture_" + "z"*32

class RoundTripFixture(unittest.TestCase):
    def setUp(self):
        self.requests = []
        owner = self
        class FakeEngine(BaseHTTPRequestHandler):
            def log_message(self, *_): pass
            def do_POST(self):
                body = self.rfile.read(int(self.headers["Content-Length"]))
                owner.requests.append((self.path,self.headers.get("Authorization"),json.loads(body)))
                data = json.dumps({"choices":[{"message":{"content":"Resposta sintética da fixture"}}]}).encode()
                self.send_response(200);self.send_header("Content-Length",str(len(data)))
                self.end_headers();self.wfile.write(data)
        self.engine = ThreadingHTTPServer(("127.0.0.1",0),FakeEngine)
        def transport(text, token, *, approved, context):
            return local_engine._reply(text, token, approved, context, self.engine.server_port)
        self.bridge = LocalServer(TOKEN,port=0,infer=transport)
        self.threads = []
        for srv in (self.engine,self.bridge):
            thread = threading.Thread(target=srv.serve_forever,kwargs={"poll_interval":0.03},daemon=True)
            thread.start();self.threads.append(thread)
    def tearDown(self):
        for srv,thread in zip((self.bridge,self.engine),reversed(self.threads)):
            srv.shutdown();srv.server_close();thread.join()
    def post(self,text,approved=True,context=""):
        conn = http.client.HTTPConnection("127.0.0.1",self.bridge.server_port,timeout=5)
        try:
            conn.request("POST","/api/chat",json.dumps({"text":text,"approved":approved,"context":context}),
                         {"Origin":self.bridge.origin,"Content-Type":"application/json"})
            res=conn.getresponse();return res.status,json.loads(res.read())
        finally:
            conn.close()
    def test_http_chain(self):
        code,result=self.post("Olá, responda em português.",context="Teste sintético público.")
        self.assertEqual(code,200)
        self.assertEqual(result["text"],"Resposta sintética da fixture")
        path,auth,body=self.requests[0]
        self.assertEqual(path,"/v1/chat/completions")
        self.assertEqual(auth,"Bearer "+TOKEN)
        self.assertEqual(body["model"],"mahoraga")
        self.assertFalse(body["stream"])
        self.assertIn("Teste sintético público.",body["messages"][1]["content"])
        self.assertNotIn(TOKEN,str(result))
    def test_no_transport_without_consent(self):
        self.assertEqual(self.post("Olá",approved=False)[0],400)
        self.assertEqual(self.post("Teste",context="Meu RH")[0],400)
        self.assertEqual(self.requests,[])
