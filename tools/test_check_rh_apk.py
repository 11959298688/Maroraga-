import unittest,tempfile,zipfile
from pathlib import Path
from check_rh_apk import validate
class Test(unittest.TestCase):
 def check_zip(self, extra=None, dex=b'dex\n035\0fixture', manifest=True):
  with tempfile.TemporaryDirectory() as d:
   p=Path(d)/'fixture.apk'
   with zipfile.ZipFile(p,'w') as z:
    if manifest: z.writestr('AndroidManifest.xml',b'fixture')
    z.writestr('classes.dex',dex)
    for k,v in (extra or {}).items(): z.writestr(k,v)
   return validate(p)
 def test_clean(self): self.assertEqual(self.check_zip(),[])
 def test_network(self): self.assertTrue(self.check_zip(dex=b'dex\nLjava/net/Socket;'))
 def test_native(self): self.assertTrue(self.check_zip({'lib/a.so':b'x'}))
 def test_assets(self): self.assertTrue(self.check_zip({'assets/payload':b'x'}))
 def test_multidex(self): self.assertTrue(self.check_zip({'classes2.dex':b'x'}))
 def test_traversal(self): self.assertTrue(self.check_zip({'../x':b'x'}))
 def test_missing(self): self.assertTrue(self.check_zip(manifest=False))
 def test_header(self): self.assertTrue(self.check_zip(dex=b'bad'))
