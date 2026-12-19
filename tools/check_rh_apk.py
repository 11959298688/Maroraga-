"""Offline ZIP inventory gate; complements manifest checks, not a runtime proof."""
import sys, zipfile, re
from pathlib import PurePosixPath

def validate(path):
    errors=[]
    with zipfile.ZipFile(path) as z:
        names=z.namelist()
        if len(names)!=len(set(names)): errors.append('duplicate ZIP entries')
        if z.testzip() is not None: errors.append('corrupt ZIP entry')
        for required in ('AndroidManifest.xml','classes.dex'):
            if required not in names: errors.append('missing '+required)
        for n in names:
            p=PurePosixPath(n)
            if p.is_absolute() or '..' in p.parts or '\\' in n: errors.append('unsafe path')
            if n.startswith(('lib/','assets/')) or n.endswith(('.so','.jar','.apk','.zip')): errors.append('unexpected payload: '+n)
            if n.endswith('.dex') and n!='classes.dex': errors.append('unexpected dex: '+n)
        if 'classes.dex' in names:
            dex=z.read('classes.dex')
            if not dex.startswith(b'dex\n'): errors.append('invalid dex header')
            for token in (b'Ljava/net/',b'Ljavax/net/',b'Landroid/webkit/',b'Lokhttp3/',b'Ldalvik/system/DexClassLoader;',b'Landroid/content/ContentResolver;'):
                if token in dex: errors.append('capability marker: '+token.decode())
    return errors
if __name__=='__main__':
    errors=validate(sys.argv[1]); print('\n'.join(errors) if errors else 'RH APK inventory passed'); sys.exit(bool(errors))
