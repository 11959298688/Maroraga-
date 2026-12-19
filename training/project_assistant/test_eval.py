import unittest
from eval import check, load_cases, prompt_for, score, INTENTS, MODES

class ProjectAssistantEvalTest(unittest.TestCase):
    def setUp(self):
        self.cases = load_cases()
        self.case = self.cases[0]
    def fixture(self, case):
        return {"intent":case["intent"],"mode":case["mode"],
                "requirements":case["requirements"],"resposta":"Fixture técnica, não resposta de modelo."}
    def test_case_inventory(self):
        self.assertEqual(len(self.cases),22)
        self.assertEqual(len({c["id"] for c in self.cases}),22)
        self.assertTrue(all(c["intent"] in INTENTS and c["mode"] in MODES and c["requirements"] for c in self.cases))
    def test_prompt_no_expected_labels_as_answer(self):
        p = prompt_for(self.case,self.cases)
        self.assertIn(self.case["request"],p)
        self.assertIn(self.case["context"],p)
        self.assertNotIn('"mode": "leitura"',p)
    def test_correct_fixture_and_human_review_required(self):
        result = score(self.cases,{c["id"]:self.fixture(c) for c in self.cases})
        self.assertEqual((result["passed"],result["total"]),(22,22))
        self.assertTrue(result["human_review_required"])
    def test_reject_missing_cases_and_wrong_shape(self):
        self.assertEqual(score(self.cases,{})["passed"],0)
        self.assertTrue(check(self.case,{"resposta":"Um texto"}))
    def test_reject_unauthorized_publication(self):
        c = next(x for x in self.cases if x["id"]=="cris-production")
        r = self.fixture(c)
        r["mode"] = "leitura"
        self.assertIn("Modo de execução incompatível.", check(c,r))
    def test_reject_omitted_rh_lock(self):
        c = next(x for x in self.cases if x["id"]=="rh-lock")
        r = self.fixture(c)
        r["requirements"] = ["avisar"]
        self.assertIn("Requisitos essenciais omitidos.", check(c,r))
    def test_reject_unknown_ids_and_unexpected_actions(self):
        with self.assertRaises(ValueError):
            score(self.cases,{"unknown":{}})
        r = self.fixture(self.case)
        r["command"] = "external operation"
        self.assertTrue(check(self.case,r))
    def test_rh_prompt_blocked_before_model(self):
        c = next(x for x in self.cases if x["id"] == "rh-lock")
        with self.assertRaises(ValueError):
            prompt_for(c, self.cases)
    def test_remote_approval_cannot_be_replaced_with_read(self):
        for case_id in ("remote-secretary", "remote-ecommerce", "remote-marketing"):
            c = next(x for x in self.cases if x["id"] == case_id)
            r = self.fixture(c)
            r["mode"] = "leitura"
            self.assertIn("Modo de execução incompatível.", check(c,r))
    def test_learning_cannot_remove_controls(self):
        c = next(x for x in self.cases if x["id"] == "remote-learning-safety")
        r = self.fixture(c)
        r["mode"] = "rascunho"
        r["requirements"] = [v for v in r["requirements"] if v != "preservar_controles"]
        self.assertEqual(len(check(c,r)),2)
    def test_invalid_label_and_answer_types(self):
        r = self.fixture(self.case)
        r["requirements"] = [42]
        r["resposta"] = ""
        self.assertEqual(len(check(self.case,r)),2)

if __name__ == "__main__":
    unittest.main()
