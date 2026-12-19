import unittest
import benchmark_local as bench
from local_engine import LocalError

TOKEN = "fixture_" + "a"*32

class BenchmarkFixtureTests(unittest.TestCase):
    def setUp(self):
        self.calls = []
    def fake(self, prompt, token, *, approved, context):
        self.calls.append((prompt, token, approved, context))
        return ("56","adaptacao","9","Não consultei sites.","Revise e organize.")[len(self.calls)-1]
    def test_exact_and_manual_distinction_fixture(self):
        ticks = iter(range(10))
        result = bench.run(TOKEN, approved=True, infer=self.fake, clock=lambda: next(ticks))
        self.assertFalse(result["model_attested"])
        self.assertEqual(result["cases_planned"],5)
        self.assertEqual([r["evaluation"] for r in result["results"]],
                         ["exact_match","exact_match","not_exact","manual_review","manual_review"])
        self.assertEqual(len(self.calls),5)
        self.assertTrue(all(a[2] is True and a[3]=="" for a in self.calls))
        self.assertEqual(result["results"][0]["latency_ms"],1000)
    def test_refusal_without_authorization(self):
        for consent in (False,1,"yes",None):
            with self.assertRaises(LocalError): bench.run(TOKEN, approved=consent, infer=self.fake)
        self.assertEqual(self.calls,[])
    def test_invalid_token(self):
        with self.assertRaises(LocalError): bench.run("invalid",approved=True,infer=self.fake)
        self.assertEqual(self.calls,[])
    def test_error_stops_without_retry_or_secret(self):
        def fail(*args,**kwargs):
            self.calls.append(1)
            raise LocalError(TOKEN)
        result = bench.run(TOKEN,approved=True,infer=fail)
        self.assertEqual(self.calls,[1])
        self.assertEqual(result["results"][0]["status"],"error")
        self.assertNotIn(TOKEN,str(result))
    def test_reject_blocked_answer(self):
        result = bench.run(TOKEN,approved=True,infer=lambda *a,**k:"TOTVS")
        self.assertEqual(result["results"][0]["status"],"error")
        self.assertNotIn("answer",result["results"][0])
