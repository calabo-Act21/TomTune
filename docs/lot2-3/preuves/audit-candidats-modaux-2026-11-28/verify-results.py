"""Check published audit evidence and rendering, without PCM or a device."""
import json
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parents[4]
sys.path.insert(0, str(root / 'tools'))
from report_modal_audit import render

p = Path(__file__).parent
r = json.loads((p / 'decisions.json').read_text())
assert r['familyHz'] is None and r['decision'] == 'indeterminate'
assert len(r['candidates']) == 11
assert [len(o['strikes']) for o in r['observations']] == [5, 5, 5]
assert all(s['captureUsable'] for o in r['observations'] for s in o['strikes'])
assert all(c['edgeReasons'] for c in r['candidates'])
assert all(not c['removedReasons'] for c in r['candidates'])
assert (p / 'TABLEAU.md').read_text() == render(r)
counts = json.loads((p / 'tests-counts.json').read_text())
assert counts['tests'] == 45 and counts['errors'] == counts['failures'] == counts['skipped'] == 0
assert len(counts['suites']) == 8
for document in [p / 'TABLEAU.md', root / 'docs/lot2-3/AUDIT-CANDIDATS-MODAUX-2026-11-28.md']:
    for target in re.findall(r'\]\(([^)]+)\)', document.read_text()):
        if not target.startswith('https://'):
            assert (document.parent / target.split('#')[0]).exists(), target
print('PASS: 15 usable attributed observations; 11 candidates; edge evidence insufficient independently of contrast; no removed baseline reason; 45 passing targeted tests; exact table reproduction; local links.')
