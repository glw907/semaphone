"""Print the phone's labeled controls, or tap each LABEL in turn and then print them.

Usage: SERIAL=... python3 screen.py [LABEL ...]. The output can hold private text and passwords.
"""
import os,subprocess,sys,re,xml.etree.ElementTree as ET
S=os.environ['SERIAL']
def sh(c): return subprocess.run(['adb','-s',S,'shell',c],stdin=subprocess.DEVNULL,capture_output=True,text=True).stdout
def dump():
    import time
    for _ in range(6):
        x=sh('uiautomator dump /sdcard/u.xml >/dev/null 2>&1; cat /sdcard/u.xml 2>/dev/null; rm -f /sdcard/u.xml')
        if '<?xml' in x: return ET.fromstring(x[x.index('<?xml'):])
        time.sleep(1)
    sys.exit('screen could not be read')
def show():
    for n in dump().iter('node'):
        t=n.get('text') or n.get('content-desc')
        if t or n.get('checkable')=='true': print(n.get('bounds'),repr(t),n.get('resource-id').split('/')[-1],'CHECKED' if n.get('checked')=='true' else ('unchecked' if n.get('checkable')=='true' else ''))
def tap(label):
    h=[n for n in dump().iter('node') if label in (n.get('text'),n.get('content-desc'))]
    if not h: print('tap',label,'matches',len(h)); sys.exit(1)
    b=list(map(int,re.findall(r'\d+',h[-1].get('bounds')))); sh(f'input tap {(b[0]+b[2])//2} {(b[1]+b[3])//2}')
if __name__=='__main__':
    import time
    for l in sys.argv[1:]: tap(l); time.sleep(2)
    show()
