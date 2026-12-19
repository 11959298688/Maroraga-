"""Fail closed on unexpected permissions/components in the isolated RH manifest."""
import sys
import xml.etree.ElementTree as ET
A='{http://schemas.android.com/apk/res/android}'
def validate(root):
    errors=[]
    if root.tag!='manifest': errors.append('not a manifest')
    if root.get(A+'sharedUserId') is not None: errors.append('shared UID')
    for node in root:
        if node.tag.startswith('uses-permission'): errors.append('permission: '+str(node.get(A+'name')))
        if node.tag in ('queries','instrumentation'): errors.append(node.tag)
    apps=root.findall('application')
    if len(apps)!=1: return errors+['expected one application']
    app=apps[0]
    if app.get(A+'allowBackup')!='false': errors.append('backup not disabled')
    if app.get(A+'name') is not None: errors.append('custom application')
    activities=app.findall('activity')
    if len(activities)!=1: errors.append('expected one activity')
    for node in app:
        if node.tag in ('service','receiver','provider','activity-alias'): errors.append(node.tag)
        if node.tag=='activity':
            if node.get(A+'name') not in ('.ReviewActivity','com.mahoraga.rhreview.ReviewActivity'): errors.append('unexpected activity')
            for f in node.findall('intent-filter'):
                if {x.get(A+'name') for x in f.findall('action')}!={'android.intent.action.MAIN'} or {x.get(A+'name') for x in f.findall('category')}!={'android.intent.category.LAUNCHER'} or f.findall('data'): errors.append('unexpected intent filter')
    return errors
if __name__=='__main__':
    errors=validate(ET.parse(sys.argv[1]).getroot())
    if errors: sys.exit('RH LOCK FAILED: '+ '; '.join(errors))
    print('RH LOCK manifest policy passed: '+sys.argv[1])
