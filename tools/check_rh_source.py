"""Strict source inventory for the isolated lab; not a bytecode/network proof."""
from pathlib import Path
import sys
import re
EXPECTED={'src/main/java/com/mahoraga/rhreview/ReviewActivity.kt','src/main/java/com/mahoraga/rhreview/ReviewPolicy.kt','src/main/AndroidManifest.xml','build.gradle.kts'}
FORBIDDEN=re.compile(r'\b(?:java\.net|javax\.net|android\.webkit|okhttp3|retrofit2|startActivity|sendBroadcast|bindService|startService|ContentResolver|DexClassLoader|Runtime\.getRuntime|ProcessBuilder|System\.loadLibrary)\b')
def validate(root):
    files={p.relative_to(root).as_posix() for p in root.rglob('*') if p.is_file() and p.relative_to(root).parts[0] not in ('build','.gradle')}
    errors=['unexpected: '+p for p in sorted(files-EXPECTED)]+['missing: '+p for p in sorted(EXPECTED-files)]
    for name in sorted(files & EXPECTED):
        if name.endswith('.kt') and FORBIDDEN.search((root/name).read_text()): errors.append('external capability token: '+name)
    if 'build.gradle.kts' in files and re.search(r'\b(?:dependencies|implementation|api|runtimeOnly|fileTree)\b',(root/'build.gradle.kts').read_text()): errors.append('unexpected dependency declaration')
    return errors
if __name__=='__main__':
    errors=validate(Path(sys.argv[1])); print('\n'.join(errors) if errors else 'RH source inventory passed'); sys.exit(bool(errors))
