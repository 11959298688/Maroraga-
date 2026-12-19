import unittest
from lab import simulate
class LabTests(unittest.TestCase):
 def run_case(self, **kw):
  args=dict(shift='2026-12-16T23:30',punch='2026-12-17T01:10',direction='Saída',reason='Teste',justification='Dados fictícios',approved=True,biometric=True);args.update(kw);return simulate(**args)
 def test_midnight(self): self.assertEqual(self.run_case()['actual_date'],'2026-12-17')
 def test_group(self): self.assertEqual(self.run_case()['shift_date'],'2026-12-16')
 def test_year(self): self.assertEqual(self.run_case(shift='2026-12-31T23:30',punch='2027-01-01T01:10')['actual_date'],'2027-01-01')
 def test_duplicate(self): self.assertEqual(self.run_case(existing=[('2026-12-17T01:10','Saída')]),'duplicate')
 def test_approval(self): self.assertEqual(self.run_case(approved=False),'await_confirmation')
 def test_auth(self): self.assertEqual(self.run_case(biometric=False),'await_android_auth')
 def test_failure(self): self.assertEqual(self.run_case(success=False),'verify_before_retry')
 def test_fields(self): self.assertEqual(self.run_case(justification=''),'review_fields')
 def test_date(self): self.assertEqual(self.run_case(punch='2026-12-16T01:10'),'review_date')
if __name__=='__main__': unittest.main(verbosity=2)
