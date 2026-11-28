import sys,time,json
from pathlib import Path
sys.path.insert(0,str(Path.cwd()/'tools'))
import verify_lot23_emulator as ui
from summarize_mode_comparison import fields
before=ui.snapshot()
ui.adb('shell','am','force-stop','com.tomtune.app')
ui.adb('logcat','-c')
ui.adb('shell','am','start','-W','-n','com.tomtune.app/.MainActivity','--ez','tomtune.injectedPcm','true','--ez','tomtune.modalDiagnostic','true')
ui.click('Floor tom 16″ · 3 vis par peau',True)
ui.click('Commencer l’accordage');ui.click('Commencer par la peau de frappe')
ui.adb('shell','am','broadcast','-a','com.tomtune.app.DEBUG_LUG','-p','com.tomtune.app','--es','command','sequence','--es','block','prep_edge1')
deadline=time.monotonic()+40
while time.monotonic()<deadline:
 text=ui.adb('logcat','-d','-v','epoch','TomTuneTrace:I','*:S').decode()
 if 'command=end block=prep_edge1' in text:break
 time.sleep(.25)
else:raise AssertionError('Preparation sequence did not finish')
rows=[fields(l) for l in text.splitlines() if 'command=presented block=prep_edge1' in l and fields(l).get('ordinal')!='0']
assert [int(r['ordinal']) for r in rows]==list(range(1,6)),rows
assert all(r['total']=='5' for r in rows)
assert 'MODAL Position position=EDGE1' in text
assert ' Next ' not in text and 'Overrun' not in text
intervals=[(int(b['frameTimeNanos'])-int(a['frameTimeNanos']))/1e9 for a,b in zip(rows,rows[1:])]
assert all(2.5<x<3.5 for x in intervals),intervals
(ui.a.output/'five-top-trace.log').write_text(text)
(ui.a.output/'metrics.json').write_text(json.dumps({'source':'emulator injected PCM','renderedTops':5,'total':5,'intervalSeconds':intervals,'preparationPosition':'EDGE1','automaticNext':False},indent=2)+'\n')
ui.adb('shell','input','keyevent','KEYCODE_BACK');ui.click('Abandonner')
assert ui.snapshot()==before
print('PASS five synchronized preparation tops, correct total=5 and EDGE1 mode, no automatic Next, unchanged emulator kits.',flush=True)
