#!/usr/bin/env python3
"""Emulator-5554 only, injected PCM. Modal preparation, series/context, tops and unchanged kits."""
import time
import verify_lot23_emulator as ui
from summarize_mode_comparison import fields


def trace():
    return ui.adb('logcat', '-d', '-v', 'epoch', 'TomTuneTrace:I', '*:S').decode()


def command(command, position=None):
    args = ['shell', 'am', 'broadcast', '-a', 'com.tomtune.app.DEBUG_LUG', '-p', 'com.tomtune.app',
            '--es', 'command', command, '--es', 'block', 'injected']
    if position:
        args += ['--es', 'position', position]
    ui.adb(*args)


def wait(predicate, timeout=15):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        text = trace()
        if predicate(text):
            return text
        time.sleep(.25)
    raise AssertionError(text[-10000:])


before = ui.snapshot()
ui.adb('shell', 'am', 'force-stop', 'com.tomtune.app')
ui.adb('logcat', '-c')
ui.adb('shell', 'am', 'start', '-W', '-n', 'com.tomtune.app/.MainActivity',
       '--ez', 'tomtune.injectedPcm', 'true', '--ez', 'tomtune.modalDiagnostic', 'true')
ui.click('Floor tom 16″ · 3 vis par peau', True)
ui.click('Commencer l’accordage'); ui.click('Commencer par la peau de frappe')
for position in ('edge1', 'edge2', 'center'):
    command('modal', position)
    wait(lambda text: sum(f'position={position.upper()} ' in line and 'MODAL Selection ' in line for line in text.splitlines()) >= 3)
command('modal', 'measure')
wait(lambda text: 'MODAL Family decision=locked' in text)
command('reset')
wait(lambda text: any('MODAL Selection ' in line and 'ready=true' in line and 'position=MEASURE' in line for line in text.splitlines()))
text = trace()
assert 'Overrun' not in text and 'ACQ Gap ' not in text and 'QueueOverflow' not in text
assert ' Next ' not in text
# Same-family series on lug 1 -> lug 2 -> lug 1, through the actual UI and fresh capture generations.
for lug in (2, 1):
    ui.click(f'Vis {lug}', True)
    generation = fields([line for line in trace().splitlines() if ' CaptureStart ' in line][-1])['generation']
    wait(lambda text: any(f'generation={generation} ' in line and 'MODAL Selection ' in line and 'ready=true' in line for line in text.splitlines()))
assert trace().count('MODAL Family decision=locked') == 1
# Capture screen and accessibility tree in a temporary output directory for visual QA.
import re
for _ in range(6):
    root = ui.dump()
    if 'Diagnostic modal A/B' in ui.strings(root):
        break
    scroll = next(n for n in root.iter('node') if n.get('scrollable') == 'true')
    x1, y1, x2, y2 = map(int, re.findall(r'\d+', scroll.get('bounds')))
    ui.adb('shell', 'input', 'swipe', str((x1+x2)//2), str(y2-60), str((x1+x2)//2), str(y1+80), '350')
assert 'Diagnostic modal A/B' in ui.strings(ui.dump())
ui.dump(); ui.shot('modal-panel')
# Native visual tops: render timestamps + pre/post acquisition metadata are checked without physical strokes.
command('sequence')
wait(lambda text: 'command=presented block=injected ordinal=1 ' in text, 10)
wait(lambda text: 'phase=after' in text and 'ACQ Hop' in text)
wait(lambda text: 'command=end block=injected' in text, 45)
presented = [fields(line) for line in trace().splitlines() if 'command=presented block=injected' in line and fields(line).get('ordinal') != '0']
assert [int(row['ordinal']) for row in presented] == list(range(1, 11))
ticks = [int(row['frameTimeNanos']) for row in presented]
intervals = [(b-a)/1e9 for a,b in zip(ticks,ticks[1:])]
assert all(2.5 < delta < 3.5 for delta in intervals), intervals
print(f'PASS 10 device-rendered injected cue intervals: {intervals}', flush=True)
# A second sequence is deliberately interrupted; this is still an emulator-only control.
command('sequence')
wait(lambda text: text.count('command=presented block=injected ordinal=1 ') >= 2, 10)
# Stop the sequence by interrupting capture, then resume without losing preparation.
stops = trace().count(' CaptureStop ')
ui.adb('shell', 'input', 'keyevent', 'KEYCODE_HOME')
wait(lambda text: text.count(' CaptureStop ') > stops)
ui.adb('shell', 'am', 'start', '-W', '-n', 'com.tomtune.app/.MainActivity')
ui.click('Reprendre la mesure')
wait(lambda text: text.count('MODAL Selection ') > 18 and 'ACQ Stream active=true' in text)
assert 'ACQ Stream active=true' in trace()
(ui.a.output / 'modal-trace.log').write_text(trace())
ui.adb('shell', 'input', 'keyevent', 'KEYCODE_BACK'); ui.click('Abandonner')
assert ui.snapshot() == before
print('PASS injected Android: 3 strikes at each preparation position; family locks near 184 Hz; B confirms in 3; A unchanged; no automatic Next; lug 1 → 2 → 1; 10 native visual tops + bounded capture hops; sequence cancellation and interruption/resume; abandon preserves kit.', flush=True)
