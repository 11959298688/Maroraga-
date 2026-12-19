import unittest,tempfile
from pathlib import Path
from check_rh_source import validate,EXPECTED
class SourceTests(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory(); self.addCleanup(self.tmp.cleanup); self.root=Path(self.tmp.name)
        for n in EXPECTED:
            p=self.root/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_text('')
    def test_clean(self): self.assertEqual(validate(self.root),[])
    def test_extra(self): (self.root/'extra.kt').write_text('');self.assertTrue(validate(self.root))
    def test_missing(self): (self.root/'build.gradle.kts').unlink();self.assertTrue(validate(self.root))
    def test_network(self): (self.root/'src/main/java/com/mahoraga/rhreview/ReviewPolicy.kt').write_text('import java.net.URL');self.assertTrue(validate(self.root))
    def test_ipc(self): (self.root/'src/main/java/com/mahoraga/rhreview/ReviewActivity.kt').write_text('startActivity(intent)');self.assertTrue(validate(self.root))
    def test_dependency(self): (self.root/'build.gradle.kts').write_text('dependencies { implementation("x") }');self.assertTrue(validate(self.root))
