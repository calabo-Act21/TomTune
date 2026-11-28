#!/usr/bin/env python3
"""Render runtime Kotlin decision metadata as tables. No DSP or decisions reimplemented here."""
import argparse
import json
from pathlib import Path


def render(result):
    def number(value, digits=2):
        return '—' if value is None else f'{value:.{digits}f}'

    reasons = {'recurrence_insufficient': 'moins de 3 lectures', 'candidate_unresolved': 'concurrent non résolu',
               'capture_insufficient': 'moins de 3 captures', 'interstrike_dispersion': 'dispersion >18 cents'}
    lines = ['# Tableau des candidats — métadonnées des quinze coups attribués', '',
             '**Exploration uniquement, aucune mesure validée.** Calcul Kotlin partagé avec le runtime, sans rejeu du PCM physique.', '',
             'Les Hz sont les trajectoires résolues, même quand un autre chemin rend le candidat ambigu. '
             'La récurrence compte les captures avec une unique trajectoire du groupe. '
             'Une dispersion à 0 sur une seule lecture ne démontre pas la répétabilité. '
             'Les observations ambiguës et les causes d’exclusion restent séparées.', '',
             '| Candidat Hz | Vis | Lectures résolues Hz | Récurrence | Dispersion cents | Observations ambiguës | Exclusion au bord |',
             '|---|---|---|---:|---:|---:|---|']
    for candidate in result['candidates']:
        group = f"{candidate['lowHz']:.2f}–{candidate['highHz']:.2f}"
        for position, lug in zip(candidate['positions'][:2], (1, 5)):
            hz = ', '.join(number(f, 3) for f in position['frequencies']) or '—'
            excluded = ', '.join(reasons[r] for r in position['reasons']) or 'aucune à cette vis'
            issues = ', '.join(sorted({i['reason'] for i in position['unresolvedEvidence']}))
            if issues:
                excluded += f' ({issues})'
            lines.append(f"| {group} | {lug} | {hz} | {position['recurrence']}/{position['usableCaptures']} | "
                         f"{number(position['spreadCents'])} | {position['ambiguousObservations']} | {excluded} |")
    lines += ['', 'Le centre est un indice distinct. Il ne retire aucune ligne du tableau au bord. '
              'L’écart exploratoire vaut médiane(vis 5) − médiane(vis 1) en cents ; il est descriptif, sans identité modale démontrée.', '',
              '| Candidat Hz | Écart exploratoire cents | Centre : lectures résolues / captures | Contraste borné | Motifs du contraste | Nouveaux motifs depuis 3d26d6e |',
              '|---|---:|---:|---|---|---|']
    for c in result['candidates']:
        center = c['positions'][2]
        lines.append(f"| {c['lowHz']:.2f}–{c['highHz']:.2f} | {number(c['edgeDifferenceCents'])} | "
                     f"{center['recurrence']}/{center['usableCaptures']} | {number(c['contrastLower'], 4)}–{number(c['contrastUpper'], 4)} | "
                     f"{', '.join(c['contrastReasons']) or 'indice favorable'} | {', '.join(c['addedReasons']) or 'aucun'} |")
    low = next(c for c in result['candidates'] if c['lowHz'] < 126)
    lines += ['', f"La bande centrale du candidat bas est **{low['centerBandLowHz']:.2f}–{low['centerBandHighHz']:.2f} Hz**. "
              'Elle contient aussi la résonance centrale vers **114 Hz** : son énergie ne représente pas un mode à 125 Hz isolé.', '',
              'Aucun candidat ne satisfait les preuves aux deux bords, même en examinant séparément le contraste. '
              'Aucun motif ancien ne disparaît ; les trajectoires et les énergies sont inchangées. '
              f"Verdict : `{result['decision']}`, `familyHz=null`.", '']
    return '\n'.join(lines)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('decisions', type=Path)
    args = parser.parse_args()
    print(render(json.loads(args.decisions.read_text())), end='')
