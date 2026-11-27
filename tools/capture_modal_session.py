#!/usr/bin/env python3
"""Prepare-only until explicitly invoked: one Pixel session, native visual tops, metadata only.
The operator prepares the family in the debug panel before each block. Never installs an APK,
presses Next, changes a saved reference, records sound or infers played strokes from tops.
"""
import argparse
import json
import subprocess
import time
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--adb', required=True)
    parser.add_argument('--serial', required=True)
    parser.add_argument('--output', required=True, type=Path)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    adb = [args.adb, '-s', args.serial]
    setup = input('Montage fixe (tom, peau, vis, étouffement, baguette, point, micro, bruit) et comparateur disponible : ')
    observations = {'source': 'operator-declared', 'setup': setup, 'physical_trial': True, 'blocks': {}}
    with (args.output / 'metadata.log').open('w') as log:
        capture = subprocess.Popen(adb + ['logcat', '-v', 'epoch', '-T', '1', 'TomTuneTrace:I', '*:S'], stdout=log)
        try:
            for block in ('light', 'firm'):
                input(f'{block} : famille préparée, mode Comparer actif, même vis, prêt à jouer 10 coups ? Entrée démarre les tops SUR LE PIXEL : ')
                subprocess.run(adb + ['shell', 'am', 'broadcast', '-a', 'com.tomtune.app.DEBUG_LUG', '-p', 'com.tomtune.app',
                                     '--es', 'command', 'sequence', '--es', 'block', block], check=True, stdout=subprocess.DEVNULL)
                deadline = time.monotonic() + 50
                while time.monotonic() < deadline:
                    if f'command=end block={block}' in (args.output / 'metadata.log').read_text():
                        break
                    time.sleep(.3)
                else:
                    raise RuntimeError('Pas de fin de séquence : vérifier capture active, APK modal et éventuelle interruption. Aucun coup déduit.')
                played = input('Rangs réellement joués (ex. 1,2,3,4,5,6,7,8,9,10), ou unknown : ')
                notes = input('Coups supplémentaires/tardifs/incertains, montage modifié, mesures indépendantes : ')
                valid = [int(x.strip()) for x in played.split(',') if x.strip().isdigit() and 1 <= int(x.strip()) <= 10]
                observations['blocks'][block] = {'played_ordinals': valid if played != 'unknown' else None,
                                                  'declaration': played, 'notes': notes}
                (args.output / 'operator.json').write_text(json.dumps(observations, ensure_ascii=False, indent=2) + '\n')
            input('Si les deux blocs passent, relever vis 1 → vis 2 → vis 1 dans la même session ; sinon ne pas continuer. Entrée après observation ou arrêt : ')
            observations['lug_return'] = input('Observations, mêmes familles, répétabilité, Hz et comparateur (ou non réalisé) : ')
            (args.output / 'operator.json').write_text(json.dumps(observations, ensure_ascii=False, indent=2) + '\n')
        finally:
            capture.terminate()
            capture.wait(timeout=5)
    print('Métadonnées et déclarations sauvegardées. Aucun PCM. Abandonner la session sans enregistrer de référence.')


if __name__ == '__main__':
    main()
