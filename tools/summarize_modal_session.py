#!/usr/bin/env python3
"""A/B metadata report. A owns detection; B uses the identical current-A capture.
Cue windows are temporal matches, not physical truth. Played ranks require operator declarations.
"""
import argparse
import json
import math
from pathlib import Path
from collections import Counter
from summarize_mode_comparison import fields


def summarize(text, operator=None):
    operator = operator or {}
    clocks, events, cues = {}, {}, {}
    streams, hops, family = [], [], []
    for line in text.splitlines():
        f = fields(line)
        capture = (f.get('run', 'injected'), f.get('generation', '0'))
        if 'CLOCK ' in line:
            clocks[capture] = f
        if 'MARK ' in line and f.get('command') in ('cue', 'presented') and int(f.get('ordinal', 0)) > 0:
            key = capture + (f.get('block'), int(f['ordinal']))
            if key not in cues or f['command'] == 'presented':
                cues[key] = f
        if 'CMP NativeDetected config=current ' in line:
            events[capture + (f['nativeStrike'],)] = {'detected': f}
        if 'phase=native config=current ' in line and ' Selection ' in line:
            events.setdefault(capture + (f['nativeStrike'],), {})['A'] = f
        if ' Confirmed ' in line and 'strike' in f:
            events.setdefault(capture + (f['strike'],), {})['A_confirmed'] = f
        if 'MODAL Selection ' in line:
            events.setdefault(capture + (f['strike'],), {})['B'] = f
        if 'ACQ Stream ' in line or 'ACQ Gap ' in line or 'ACQ QueueOverflow ' in line:
            streams.append(f)
        if 'ACQ Hop ' in line:
            hops.append(f)
        if any(tag in line for tag in ('MODAL Family ', 'MODAL FamilyCandidate ', 'MODAL PositionEvidence ', 'MODAL Evidence ')):
            family.append(f)
    rows = []
    for (run, generation, strike), event in events.items():
        row = {'run': run, 'generation': generation, 'strike': strike, **event}
        onset = event.get('detected')
        clock = clocks.get((run, generation))
        row['attribution'] = 'unavailable_without_audio_clock'
        if onset and clock:
            nanos = int(clock['originMonotonicNanos']) + int(onset['frame']) * 1e9 / int(onset['rate'])
            matches = []
            for key, cue in cues.items():
                if key[:2] != (run, generation):
                    continue
                cue_nanos = int(cue.get('frameTimeNanos', cue['monotonicNanos']))
                delta = (nanos - cue_nanos) / 1e9
                if -.15 <= delta <= 1.2:
                    matches.append((abs(delta), key, delta))
            row['attribution'] = 'outside_cue_windows'
            if matches:
                _, (_, _, block, ordinal), delta = min(matches)
                row.update(block=block, ordinal=ordinal, offset_seconds=delta, attribution='temporal_match_requires_operator')
            for config in ('A', 'B'):
                if event.get(config, {}).get('monotonicNanos'):
                    row[f'{config}_response_seconds'] = (int(event[config]['monotonicNanos']) - nanos) / 1e9
        rows.append(row)
    blocks = {}
    for block in ('prep_edge1', 'prep_edge2', 'prep_center', 'light', 'firm'):
        declaration = operator.get('blocks', {}).get(block, {})
        valid_generations = declaration.get('validGenerations')
        def valid(generation):
            return valid_generations is None or generation in valid_generations
        declared = declaration.get('played_ordinals')
        declared = sorted(set(declared)) if isinstance(declared, list) else None
        observed = [r for r in rows if r.get('block') == block and valid(r['generation'])]
        block_cues = {key[-1] for key in cues if key[-2] == block and valid(key[1])}
        configs = {}
        for config in ('A', 'B'):
            accepted = [r for r in observed if r.get(config, {}).get('hz') not in (None, 'null')]
            stable = [r for r in observed if r.get(config, {}).get('ready') == 'true']
            if config == 'A':
                stable = [r for r in observed if 'A_confirmed' in r]
            stable_ranks = [declared.index(r['ordinal']) + 1 for r in stable if declared and r['ordinal'] in declared]
            hz_values = [float(r[config]['hz']) for r in accepted]
            preparation = [r for r in observed if config == 'B' and r.get('B', {}).get('reason') == 'PREPARATION']
            rejected = [r for r in observed if r not in accepted and r not in preparation]
            configs[config] = {
                'accepted_in_temporal_slots': len(accepted),
                'diagnostic_abstentions' if config == 'B' else 'terminal_rejections': len(rejected),
                'preparation_observations': len(preparation),
                'reasons': dict(Counter(r.get(config, {}).get('reason', 'no_terminal_result') for r in rejected)),
                'rejected_in_temporal_slots': len(rejected),
                'first_stable_declared_rank': min(stable_ranks, default=None),
                'stable_rank_caveat': 'conditional_on_operator_attribution; multiple/late events need review',
                'spread_cents': 1200 * math.log2(max(hz_values) / min(hz_values)) if hz_values else None,
                'false_mode_confirmations': 'unassessed_without_independent_mode_reference',
                'readings': [{'ordinal': r['ordinal'], 'hz': r[config]['hz']} for r in accepted],
            }
        blocks[block] = {
            'played_ordinals_operator': declared, 'cue_ordinals': sorted(block_cues),
            'valid_generations_operator': valid_generations,
            'detected_in_temporal_slots': len(observed),
            'declared_slots_without_detection': [i for i in declared if not any(r['ordinal'] == i for r in observed)] if declared is not None else None,
            'multiple_detection_slots': [i for i in block_cues if sum(r['ordinal'] == i for r in observed) > 1],
            'configurations': configs,
        }
    return {'source': 'metadata; no PCM', 'detector_B': 'shared with current A, unchanged',
            'cue_window_seconds': [-.15, 1.2], 'blocks': blocks, 'events': rows,
            'out_of_slot_or_unattributable': [r for r in rows if 'block' not in r],
            'acquisition_streams': streams, 'capture_hops_count': len(hops), 'family_evidence': family,
            'justesse': 'requires independent acoustic reference; repeatability alone does not identify (1,1)'}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('trace', type=Path)
    parser.add_argument('--operator', type=Path)
    args = parser.parse_args()
    result = summarize(args.trace.read_text(), json.loads(args.operator.read_text()) if args.operator else None)
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
