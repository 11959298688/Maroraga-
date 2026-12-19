import unittest
import xml.etree.ElementTree as ET
from check_rh_manifest import validate
BASE='<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application android:allowBackup="false"><activity android:name=".ReviewActivity"/></application></manifest>'
class Test(unittest.TestCase):
    def test_clean(self): self.assertEqual(validate(ET.fromstring(BASE)),[])
    def test_permission(self): self.assertTrue(validate(ET.fromstring(BASE.replace('<application','<uses-permission android:name="android.permission.INTERNET"/><application'))))
    def test_permission23(self): self.assertTrue(validate(ET.fromstring(BASE.replace('<application','<uses-permission-sdk-23 android:name="android.permission.INTERNET"/><application'))))
    def test_provider(self): self.assertTrue(validate(ET.fromstring(BASE.replace('</application>','<provider android:name=".P"/></application>'))))
    def test_backup(self): self.assertTrue(validate(ET.fromstring(BASE.replace('false','true'))))
    def test_shared_uid(self): self.assertTrue(validate(ET.fromstring(BASE.replace('<manifest ','<manifest android:sharedUserId="x" '))))
    def test_deep_link(self): self.assertTrue(validate(ET.fromstring(BASE.replace('/></application>','><intent-filter><data android:scheme="https"/></intent-filter></activity></application>'))))
if __name__=='__main__': unittest.main()
