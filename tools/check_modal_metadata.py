#!/usr/bin/env python3
"""Synthetic metadata controls; no microphone and no physical stroke claims."""
from summarize_modal_session import summarize

prefix = 'LUG run=control generation=2 input=microphone '
lines = [prefix + 'MARK CLOCK rate=8000 originMonotonicNanos=1000000000',
         prefix + 'MARK command=cue block=light ordinal=1 monotonicNanos=999000000',
         prefix + 'MARK command=presented block=light ordinal=1 monotonicNanos=1001000000 frameTimeNanos=1000000000',
         prefix + 'MARK command=presented block=light ordinal=2 monotonicNanos=4001000000 frameTimeNanos=4000000000']
for strike, frame in [(1, 800), (2, 1600), (3, 72000)]:
    lines += [prefix + f'CMP NativeDetected config=current nativeStrike={strike} frame={frame} rate=8000',
              prefix + f'CMP phase=native config=current nativeStrike={strike} Selection hz=184 monotonicNanos=1500000000',
              prefix + f'MODAL Selection strike={strike} hz=184 ready=true stableHz=184 reason=null monotonicNanos=1500000000']
lines += [prefix + 'Confirmed strike=1 hz=184',
          'LUG run=control generation=3 CMP NativeDetected config=current nativeStrike=1 frame=800 rate=8000']
text = '\n'.join(lines)
unknown = summarize(text)
assert unknown['blocks']['light']['configurations']['B']['first_stable_declared_rank'] is None
result = summarize(text, {'blocks': {'light': {'played_ordinals': [1, 2]}}})
block = result['blocks']['light']
assert block['detected_in_temporal_slots'] == 2
assert block['multiple_detection_slots'] == [1]
assert block['declared_slots_without_detection'] == [2]
assert block['configurations']['A']['first_stable_declared_rank'] == 1
assert block['configurations']['B']['first_stable_declared_rank'] == 1
assert result['events'][0]['offset_seconds'] == .1
assert len(result['out_of_slot_or_unattributable']) == 2
assert result['events'][-1]['attribution'] == 'unavailable_without_audio_clock'
assert block['configurations']['B']['false_mode_confirmations'] == 'unassessed_without_independent_mode_reference'
print('PASS simulated metadata: render-frame cue preferred; no generation mixing; actual A confirmations; operator-only played ranks; duplicates, unmatched declared slots and outside events remain distinct; no acoustic accuracy inferred.')

prep = summarize(text.replace('block=light', 'block=prep_edge1'), {'blocks': {'prep_edge1': {'played_ordinals': [1, 2]}}})
assert prep['blocks']['prep_edge1']['detected_in_temporal_slots'] == 2
assert prep['blocks']['light']['detected_in_temporal_slots'] == 0
print('PASS preparation cue tags stay separate from light/firm comparison blocks.')

# A repeated central sequence with the same ordinals must not inherit confirmations
# from an attempt the operator excluded. PREPARATION keeps data, without a B reading.
repeat = text.replace('block=light', 'block=prep_center')
repeat += '\n' + repeat.replace('generation=2 ', 'generation=4 ').replace('hz=184 ready=true', 'hz=null ready=false').replace('reason=null', 'reason=PREPARATION')
filtered = summarize(repeat, {'blocks': {'prep_center': {'played_ordinals': [1, 2], 'validGenerations': ['4']}}})['blocks']['prep_center']
assert filtered['detected_in_temporal_slots'] == 2
assert filtered['configurations']['B']['first_stable_declared_rank'] is None
assert filtered['configurations']['B']['preparation_observations'] == 2
assert filtered['configurations']['B']['diagnostic_abstentions'] == 0
assert filtered['configurations']['B']['rejected_in_temporal_slots'] == 0
assert filtered['configurations']['B']['accepted_in_temporal_slots'] == 0
print('PASS excluded retry generations cannot supply results; preparation retention is distinct from a B reading or rejection.')
