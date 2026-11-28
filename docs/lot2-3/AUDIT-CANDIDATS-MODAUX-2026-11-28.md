# Candidats modaux sans famille verrouillée — 28 novembre 2026

**Décision : identité commune non démontrée ; B reste en diagnostic et A pilote le produit.** Les quinze coups attribués permettent de comparer des candidats aux vis 1 et 5, mais aucun ne satisfait les preuves aux deux bords, indépendamment du contraste central. Aucun choix à 125 ou 365 Hz, aucun nouvel APK d’essai et aucun accès au téléphone pendant cette passe. La séquence physique vis 1 → vis 2 → vis 1 reste non exécutée.

Départ effectif et comparaison : **`3d26d6eefcef4ef3c5d51f830076b83288f7917c`**, branche `codex/lot2-3-android` propre et synchronisée. Les captures, FFT, trajectoires, déclenchement, bande 55–900 Hz, stabilité, conseils et « Suivant » manuel sont conservés.

## Règle commune pour les concurrents

Préparation et mesure utilisent `ModalCompetition` : voisinage de **±180 cents ou recouvrement des supports spectraux**, tenant compte des largeurs et de la dérive. Le [choix détaillé et ses limites](MESURE-MODALE.md#8-audit-du-28-novembre-après-la-reprise-attribuée) sont documentés dans la spec. Le regroupement des trajectoires résolues reste inchangé.

Contrôle de revue : famille **124,9–125,2 Hz**, pic large identique à **125,00 puis 125,25 Hz**. Les deux placements imposent la même abstention en préparation et en mesure ; le contrôle net sans ce pic passe. Deux modes plausibles indiscernables restent une abstention.

## Ce que disent les quinze coups

Le [tableau par vis et candidat](preuves/audit-candidats-modaux-2026-11-28/TABLEAU.md) expose les **onze** candidats. Le [JSON](preuves/audit-candidats-modaux-2026-11-28/decisions.json) détaille aussi les concurrents par coup et les raisons avant/après. Calcul Kotlin partagé avec le runtime ; Python rend seulement le tableau.

| Candidat | Vis 1 : lectures / dispersion | Vis 5 : lectures / dispersion | Limite au bord |
|---|---|---|---|
| 123,91–125,91 Hz | 2/5 ; 9,26 cents | 2/5 ; 5,12 cents | Récurrence insuffisante et 3 observations ambiguës à chaque vis |
| 364,68–367,62 Hz | 5/5 ; 4,55 cents | 2/5 ; 11,06 cents | Vis 5 : récurrence insuffisante et 1 observation ambiguë |

Les écarts descriptifs entre vis valent **−20,45** et **+6,22 cents**. Cette exploration et les dispersions partielles ne prouvent aucune identité modale ; ce ne sont pas des mesures validées.

**Changement logiciel :** captures et trajectoires restent identiques. Des ambiguïtés auparavant hors min–max ajoutent des motifs vers **223, 261, 291, 365 et 548–565 Hz** ; vers 125 Hz, la vis 5 passe de **2 à 3** observations ambiguës. Aucun ancien motif ne disparaît. **Verdict inchangé : `indeterminate`, `familyHz=null`.** Ce recalcul de métadonnées n’est **pas un rejeu du PCM physique**.

**Contraste distinct :** il ne bloque ni l’examen au bord ni les écarts exploratoires, exposés séparément même sans famille. La bande centrale **108,85–141,41 Hz contient aussi la résonance vers 114 Hz** ; ce n’est pas l’énergie isolée d’un mode à 125 Hz. Son contraste reste `[1,0062 ; 2,4550]`. Celui vers 365 Hz est favorable `[1,9862 ; 2,2077]`, sans compenser la récurrence insuffisante au second bord.

## Debug allégé et vérifications

Debug normal : A seul. **`tomtune.modalDiagnostic=true`** ajoute B sur le même impact A. Lot 0, 80–700 Hz et les réanalyses appariées demandent désormais **`tomtune.historicalComparison=true`**. Les variantes et leur script de recette restent disponibles.

**45 tests JVM ciblés réussis**, dont règle de borne, métadonnées, identité des événements A avec B à 8/48 kHz et option historique activée/désactivée sur PCM injecté. [Comptes](preuves/audit-candidats-modaux-2026-11-28/tests-counts.json), [tests](preuves/audit-candidats-modaux-2026-11-28/tests-jvm.log).

**Compilation Android debug réussie**, sans assemblage d’APK. Attribution originale, parseurs, reproduction du tableau, compilation Python et `git diff --check` vérifiés. [Commandes et résultats](preuves/audit-candidats-modaux-2026-11-28/verification.log), [compilation Android](preuves/audit-candidats-modaux-2026-11-28/compile-android.log). Aucun essai physique, PCM enregistré ou référence modifiée.

## Observation manquante avant la prochaine recette

**Il manque une trajectoire tardive isolée, répétée au moins trois fois à un second bord, dispersion ≤18 cents et sans concurrent indiscernable**, ou une observation indépendante annotée séparant les contributions confondues. Le groupe bas échoue aux deux bords ; celui vers 365 Hz passe uniquement à la vis 1. Les captures de vis 5 sont complètes.

Ce recalcul n’apporte aucun indice nouveau de séparation : **pas de nouvel APK ni de recette sur cette seule base**. Une observation spectrale indépendante du même geste/montage est prioritaire. Ensuite, une seule séquence vis 1 → vis 2 → vis 1, tops à **six secondes**, réglage inchangé et un seul APK pourra tester observabilité commune et retour dans la dispersion habituelle, si possible avec accordeur indépendant. Le contraste central ne sera pas un préalable à cette exploration.

Livraison sur la branche du lot, sans merge dans `main`. Aucun APK produit : aucun nouveau SHA-256 ou commit source d’APK.
