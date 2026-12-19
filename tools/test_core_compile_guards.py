"""Static source regression guards; not Kotlin compiler or Android tests."""
import unittest
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
APP=ROOT/"app/src/main/java/com/mahoraga/ai"

class PreservedSourceGuards(unittest.TestCase):
    def test_known_kotlin_fixes_retained(self):
        guardian=(APP/"domain/GuardianAndroid.kt").read_text()
        sacred=(APP/"ui/SacredHome.kt").read_text()
        main=(APP/"MainActivity.kt").read_text()
        self.assertIn("android.content.pm.PackageInfo.REQUESTED_PERMISSION_GRANTED",guardian)
        self.assertIn("HomeScreen(state,onOpen = onOpen)",sacred)
        self.assertIn("HomeScreen(state, externalNavigation=true, onOpen=",main)
    def test_modules_and_ci_signature_contract(self):
        self.assertIn('include(":app", ":rh-isolated")',(ROOT/"settings.gradle.kts").read_text())
        ci=(ROOT/".github/workflows/android.yml").read_text()
        for s in ("ubuntu-24.04","java-version: '17'","gradle-version: '8.9'",
                  ":app:testDebugUnitTest",":rh-isolated:assembleDebug",
                  'check_rh_apk.py','verify --verbose --print-certs','sha256sum'):
            self.assertIn(s,ci)
    def test_chat_voice_uses_on_device_branch(self):
        voice=(APP/"service/VoiceService.kt").read_text()
        self.assertIn("if(chat && (Build.VERSION.SDK_INT<31 || !SpeechRecognizer.isOnDeviceRecognitionAvailable(this)))",voice)
        self.assertIn("if(chat) SpeechRecognizer.createOnDeviceSpeechRecognizer(this) else",voice)
        self.assertIn("if(chat){listen();return@launch}",voice)
