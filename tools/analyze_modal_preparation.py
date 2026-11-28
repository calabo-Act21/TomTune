#!/usr/bin/env python3
"""Retrospective metadata only, not PCM replay or proof of an acoustic mode.
Observation-to-strike attribution is supplied explicitly in the operator manifest.
"""
import argparse
from collections import Counter, defaultdict
import json
import math
from pathlib import Path
from summarize_mode_comparison import fields


def analyze(text, operator):
    selections, a_results, windows = {}, {}, defaultdict(list)
    trajectories, confirms = defaultdict(list), defaultdict(list)
    native, streams = {}, []
    for line in text.splitlines():
        f = fields(line)
        generation = f.get('generation')
        if 'CMP NativeDetected config=current ' in line:
            native[(generation, f['nativeStrike'])] = f
        if 'MODAL Selection ' in line:
            selections[(generation, f['strike'])] = f
        if 'MODAL Trajectory ' in line:
            trajectories[(generation, f['strike'])].append(f)
        if 'phase=native config=current ' in line and ' Selection ' in line:
            a_results[(generation, f['nativeStrike'])] = f
        if 'phase=native config=current ' in line and ' Window ' in line:
            windows[(generation, f['nativeStrike'])].append(f)
        if ' Confirmed ' in line:
            confirms[(generation, f['strike'])].append(f)
        if 'ACQ Stream ' in line:
            streams.append(f)
    result = {'source': 'retrospective physical metadata; no PCM replay',
              'attribution': 'manually selected five prominent observations per declared preparation; no synchronized physical strike timestamps',
              'physical_mode_identity': 'undetermined; no independent comparator', 'preparation': {}}
    attributed = set()
    for position, declaration in operator['preparation'].items():
        rows = []
        for mapping in declaration['diagnosticKeys']:
            key = str(mapping['generation']), str(mapping['strike'])
            assert key not in attributed
            attributed.add(key)
            b = selections[key]
            assert b['position'].lower() == position
            tracks = trajectories[key]
            broad = [t for t in tracks if any(float(w) > 18 for w in t['widthsHz'].split(','))]
            clear = [t for t in tracks if all(float(w) <= 18 for w in t['widthsHz'].split(','))]
            dominant = max(tracks, key=lambda t: float(t['lateFraction'])) if tracks else None
            rows.append({'generation': key[0], 'nativeStrike': key[1], 'B': b, 'A': a_results[key],
                         'AConfirmations': confirms[key], 'windows': windows[key], 'trajectories': tracks,
                         'nativeDetection': native[key], 'broadTracks': broad,
                         'clearTrajectoryCountIgnoringOtherAmbiguity': len(clear),
                         'largestLateEnergyTrajectory': dominant,
                         'broadGuardSufficientForWholeImpactRejection': bool(broad)})
        values = [float(r['A']['hz']) for r in rows if 'hz' in r['A']]
        accepted = len(values)
        result['preparation'][position] = {'declaredPlayed': declaration['played'], 'observationCount': len(rows),
            'A_accepted': accepted, 'A_rejected': len(rows)-accepted, 'A_hz': values,
            'A_spread_cents_of_all_accepted': 1200*math.log2(max(values)/min(values)) if values else None,
            'B_reasons': dict(Counter(r['B']['reason'] for r in rows)),
            'broadGuardSufficientCount': sum(r['broadGuardSufficientForWholeImpactRejection'] for r in rows),
            'A_first_confirmation_observation': next((i for i,r in enumerate(rows,1) if r['AConfirmations']), None),
            'observations': rows}
    result['unattributedCurrentDetections'] = [{'generation': key[0], 'nativeStrike': key[1], 'detection': value,
        'B': selections.get(key)} for key,value in native.items() if key not in attributed]
    result['totalCurrentDetections'] = len(native)
    result['acquisition'] = {'gaps': text.count('ACQ Gap '), 'queueOverflows': text.count('QueueOverflow'),
        'maxQueueMs': max((float(s['maxQueueMs']) for s in streams),default=None),
        'maxProcessingMs': max((float(s['maxProcessingMs']) for s in streams),default=None)}
    result['identificationRequestedWithEmptyPreparation'] = 'MODAL Family decision=need_preparation counts=[0, 0, 0]' in text
    result['contrastEvaluationReached'] = 'MODAL Evidence ' in text
    result['familyLocked'] = 'MODAL Family decision=locked' in text
    result['nativeTopSequencesRun'] = 'command=cue ' in text or 'command=presented ' in text
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('metadata', type=Path)
    parser.add_argument('operator', type=Path)
    args = parser.parse_args()
    print(json.dumps(analyze(args.metadata.read_text(), json.loads(args.operator.read_text())), ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
