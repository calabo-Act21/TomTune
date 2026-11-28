#!/usr/bin/env python3
"""Describe synchronized preparation metadata; no PCM replay or inferred played strikes."""
import argparse
from collections import Counter
import json
from pathlib import Path
from summarize_modal_session import summarize
from summarize_mode_comparison import fields


def analyze(text, operator):
    summary = summarize(text, operator)
    records = [(line, fields(line)) for line in text.splitlines()]
    clocks = {(f.get('run'), f.get('generation')): f for line, f in records if 'CLOCK ' in line}
    blocks = {}
    used = set()
    for block, declaration in operator['blocks'].items():
        generations = declaration['validGenerations']
        cues = [f for line, f in records if 'MARK ' in line and f.get('command') == 'presented'
                and int(f.get('ordinal', 0)) > 0 and f.get('block') == block and f.get('generation') in generations]
        marks = [f for line, f in records if 'MARK ' in line and f.get('block') == block
                 and f.get('generation') in generations and f.get('command') in ('begin', 'end')]
        events = []
        for row in summary['events']:
            if row['generation'] not in generations or 'detected' not in row:
                continue
            clock = clocks[(row['run'], row['generation'])]
            detected = row['detected']
            onset = int(clock['originMonotonicNanos']) + int(detected['frame']) * 1e9 / int(detected['rate'])
            bounds = {m['command']: int(m['monotonicNanos']) for m in marks
                      if m.get('run') == row['run'] and m.get('generation') == row['generation']}
            if not bounds.get('begin', float('inf')) <= onset <= bounds.get('end', -float('inf')):
                continue
            key = row['run'], row['generation'], row['strike']
            used.add(key)
            events.append({**row, 'offsets_to_rendered_tops_seconds': [
                (onset - int(c['frameTimeNanos'])) / 1e9 for c in cues
                if c.get('run') == row['run'] and c.get('generation') == row['generation']],
                'native_delivery_after_audio_onset_ms': (int(detected['monotonicNanos']) - onset) / 1e6,
                'retained_trajectories': [f for line, f in records if 'MODAL Trajectory ' in line
                    and (f.get('run'), f.get('generation'), f.get('strike')) == key],
                'candidate_issues': [f for line, f in records if 'MODAL CandidateRejected ' in line
                    and (f.get('run'), f.get('generation'), f.get('strike')) == key]})
        times = [int(c['frameTimeNanos']) for c in cues]
        top_hops = []
        for cue in cues:
            clock = clocks[(cue['run'], cue['generation'])]
            selected = []
            for line, hop in records:
                if 'ACQ Hop ' not in line or (hop.get('run'), hop.get('generation')) != (cue['run'], cue['generation']):
                    continue
                nanos = int(clock['originMonotonicNanos']) + int(hop['endFrame']) * 1e9 / int(hop['rate'])
                if -.15 <= (nanos - int(cue['frameTimeNanos'])) / 1e9 <= 1.2:
                    selected.append(hop)
            top_hops.append({'ordinal': int(cue['ordinal']), 'hop_count': len(selected),
                'trace_phases': dict(Counter(h.get('phase') for h in selected)),
                'blockers': dict(Counter(h.get('blocker') for h in selected)),
                'max_rms': max((float(h['rms']) for h in selected), default=None)})
        blocks[block] = {'operator': declaration, 'rendered_tops': len(cues),
            'rendered_top_intervals_seconds': [(b-a)/1e9 for a, b in zip(times, times[1:])],
            'native_detections_during_block': len(events),
            'B_preparation_observations_during_block': sum(e.get('B', {}).get('reason') == 'PREPARATION' for e in events),
            'B_capture_rejections_during_block': sum(1 for line, f in records if 'MODAL PreparationCaptureRejected ' in line
                and f.get('generation') in generations),
            'temporal_slots': summary['blocks'][block], 'top_window_traced_hops': top_hops, 'events': events}
    family_generations = {g for d in operator['blocks'].values() for g in d['validGenerations']}
    family = [f for f in summary['family_evidence'] if f.get('generation') in family_generations]
    streams = summary['acquisition_streams']
    other = [e for e in summary['events'] if 'detected' in e
             and (e['run'], e['generation'], e['strike']) not in used]
    return {'source': 'physical microphone metadata only; not PCM replay',
        'attribution': 'operator declarations and fixed [-0.15,+1.20] s audio-onset/render-frame windows remain distinct',
        'blocks': blocks, 'other_native_detections_not_assigned_to_valid_blocks': len(other),
        'other_detection_generations': dict(Counter(e['generation'] for e in other)),
        'family_evidence': family,
        'acquisition': {'gaps': text.count('ACQ Gap '), 'queueOverflows': text.count('ACQ QueueOverflow '),
            'maxQueueMs': max((float(s['maxQueueMs']) for s in streams if 'maxQueueMs' in s), default=None),
            'maxProcessingMs': max((float(s['maxProcessingMs']) for s in streams if 'maxProcessingMs' in s), default=None)},
        'justesse': summary['justesse']}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('metadata', type=Path)
    parser.add_argument('operator', type=Path)
    args = parser.parse_args()
    print(json.dumps(analyze(args.metadata.read_text(), json.loads(args.operator.read_text())), ensure_ascii=False, indent=2))
