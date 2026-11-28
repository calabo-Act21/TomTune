"""Consistency checks on this physical metadata fixture; no PCM replay."""
from pathlib import Path
import json
import sys
root = Path(__file__).resolve().parents[4]
sys.path.insert(0, str(root / 'tools'))
from summarize_modal_session import summarize
from analyze_synchronized_preparation import analyze
p = Path(__file__).parent
t = (p / 'metadata.log').read_text()
op = json.loads((p / 'operator.json').read_text())
s = summarize(t, op)
r = analyze(t, op)
assert s == json.loads((p / 'summary.json').read_text())
assert r == json.loads((p / 'results.json').read_text())
blocks = list(r['blocks'].values())
assert [b['rendered_tops'] for b in blocks] == [5, 5, 5]
assert [b['native_detections_during_block'] for b in blocks] == [3, 3, 5]
assert [b['B_preparation_observations_during_block'] for b in blocks] == [3, 3, 5]
assert [b['B_capture_rejections_during_block'] for b in blocks] == [0, 0, 0]
assert [b['temporal_slots']['detected_in_temporal_slots'] for b in blocks] == [0, 0, 5]
assert not any(e['generation'] == '21' for e in s['events'])
assert r['other_native_detections_not_assigned_to_valid_blocks'] == 16
assert sum('MODAL FamilyCandidate ' in l and 'generation=27 ' in l for l in t.splitlines()) == 12
assert r['family_evidence'][-1]['decision'] == 'indeterminate'
assert 'MODAL Family decision=locked' not in t
assert not s['blocks']['light']['cue_ordinals'] and not s['blocks']['firm']['cue_ordinals']
assert r['acquisition']['gaps'] == r['acquisition']['queueOverflows'] == 0
assert s['blocks']['prep_center']['configurations']['A']['first_stable_declared_rank'] == 3
assert s['blocks']['prep_center']['configurations']['B']['preparation_observations'] == 5
assert s['blocks']['prep_center']['configurations']['B']['diagnostic_abstentions'] == 0
closing = json.loads((p / 'closing.json').read_text())
assert closing['kitsByteIdenticalBeforeAfter'] and not closing['recordAudioRunning']
print('PASS: reproducible summaries; 5/5/5 tops; 3/3/5 detections retained; 0/0/5 temporal matches; invalid centre excluded; 16 other events distinct; 12 candidates indeterminate; no light/firm; no gaps/overflow; closure recorded.')
