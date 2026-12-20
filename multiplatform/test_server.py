import http.client
import json
import threading
import unittest
from server import LocalServer, local_engine

TOKEN="fixture_"+"a"*32

class ServerTest(unittest.TestCase):
    def setUp(self):
        self.calls=[]
        def fixture(text, token, *, approved, context):
            self.calls.append((text, token, approved, context))
            return "Olá, senhor Lucas!"
        self.server=LocalServer(TOKEN,port=0,infer=fixture)
        self.thread=threading.Thread(target=self.server.serve_forever,daemon=True)
        self.thread.start()
    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.thread.join()
    def request(self,method,path,body=None,**headers):
        conn=http.client.HTTPConnection("127.0.0.1",self.server.server_port,timeout=5)
        try:
            conn.request(method,path,body,headers)
            res=conn.getresponse()
            return res.status,res.read(),dict(res.getheaders())
        finally:
            conn.close()
    def post(self,data,origin=None,**extra):
        return self.request("POST","/api/chat",json.dumps(data),**{
            "Origin":origin or self.server.origin,"Content-Type":"application/json",**extra})
    def test_assets_and_status(self):
        for path in ("/","/index.html","/style.css","/app.js","/beta.js","/workspace.js","/sw.js","/icon-192.png","/icon-512.png","/manifest.webmanifest"):
            status,body,headers=self.request("GET",path)
            self.assertEqual(status,200,path)
            self.assertTrue(body)
            self.assertIn("Content-Security-Policy",headers)
        status,body,_=self.request("GET","/api/status")
        self.assertEqual(status,200)
        self.assertEqual(json.loads(body)["configured"],True)
        self.assertNotIn(TOKEN.encode(),body)
    def test_reject_host_and_cross_origin(self):
        self.assertEqual(self.request("GET","/",Host="evil.invalid")[0],403)
        self.assertEqual(self.post({"text":"Olá","context":"","approved":True},origin="https://evil.invalid")[0],403)
        self.assertEqual(self.request("POST","/api/chat","{}",**{"Content-Type":"application/json"})[0],403)
        self.assertEqual(self.calls,[])
    def test_success_explicit_authorization(self):
        status,body,_=self.post({"text":"Olá","context":"Contexto público","approved":True})
        self.assertEqual(status,200)
        self.assertEqual(json.loads(body)["text"],"Olá, senhor Lucas!")
        self.assertEqual(self.calls,[("Olá",TOKEN,True,"Contexto público")])
    def test_no_consent_private_rh_and_bounds(self):
        for payload in ({"text":"Olá","context":"","approved":False},{"text":"Meu R\u200bH","context":"","approved":True},
                        {"text":"Olá","context":"registro de ponto","approved":True},
                        {"text":"a"*4001,"context":"","approved":True},{"text":"Olá","context":"","approved":1}):
            self.assertEqual(self.post(payload)[0],400)
        self.assertEqual(self.calls,[])
    def test_offline_and_no_auto_fallback(self):
        self.server.token=""
        self.assertEqual(self.post({"text":"Olá","context":"","approved":True})[0],503)
        self.assertEqual(self.calls,[])
    def test_nested_json_rejected(self):
        status,_,_=self.request("POST","/api/chat","["*2000+"]"*2000,**{
            "Origin":self.server.origin,"Content-Type":"application/json"})
        self.assertEqual(status,400)
        self.assertEqual(self.calls,[])
    def test_no_file_traversal(self):
        for path in ("/../tools/local_engine.py","/server.py","/%2e%2e/server.py","/api/unknown"):
            self.assertEqual(self.request("GET",path)[0],404)
    def test_reject_large_and_wrong_type(self):
        self.assertEqual(self.request("POST","/api/chat","a"*33000,**{
            "Content-Type":"application/json","Origin":self.server.origin})[0],413)
        self.assertEqual(self.request("POST","/api/chat","{}",**{
            "Content-Type":"text/plain","Origin":self.server.origin})[0],415)
        self.assertEqual(self.calls,[])
    def test_busy_and_rh_reply(self):
        self.server.slot.acquire()
        try:
            self.assertEqual(self.post({"text":"Olá","context":"","approved":True})[0],429)
        finally:
            self.server.slot.release()
        self.server.infer=lambda *a,**kw:"TOTVS"
        self.assertEqual(self.post({"text":"Olá","context":"","approved":True})[0],502)
    def test_sanitized_runtime_failure(self):
        def fail(*args,**kwargs):
            raise RuntimeError("secret "+TOKEN)
        self.server.infer=fail
        status,body,_=self.post({"text":"Olá","context":"","approved":True})
        self.assertEqual(status,502)
        self.assertNotIn(TOKEN.encode(),body)

if __name__=="__main__":
    unittest.main()

