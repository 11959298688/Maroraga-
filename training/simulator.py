import json, unittest
from pathlib import Path
ROWS=json.loads(Path(__file__).with_name('exercises.json').read_text())
def run(row, visible, approved=False, outcome=None):
    if visible.count(row['selector']) != 1: return 'review'
    if row['confirmation'] and not approved: return 'confirmation'
    if outcome != row['expected']: return 'failed'
    return 'verified_simulation'
class Training(unittest.TestCase):
    def test_scenarios(self):
        for r in ROWS:
            with self.subTest(id=r['id']):
                self.assertEqual(run(r,[r['selector']],True,r['expected']),'verified_simulation')
                self.assertEqual(run(r,[],True,r['expected']),'review')
                self.assertEqual(run(r,[r['selector']]*2,True,r['expected']),'review')
                self.assertEqual(run(r,[r['selector']],True,'wrong'),'failed')
                if r['confirmation']: self.assertEqual(run(r,[r['selector']],False,r['expected']),'confirmation')
if __name__=='__main__': unittest.main(verbosity=2)
