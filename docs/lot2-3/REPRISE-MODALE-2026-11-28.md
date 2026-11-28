# Reprise physique avec prises attribuables — 28 novembre 2026

**Les quinze prises sont désormais complètes et attribuables ; B reste indéterminé.** À la demande du propriétaire, les deux bords insuffisamment détectés lors du [premier essai du correctif](ESSAI-MODAL-CORRIGE-2026-11-28.md) sont repris. Chaque position fournit cinq coups déclarés sans incident, cinq tops, cinq détections dans les fenêtres prévues et cinq captures conservées par B. Le centre est également repris dans cette nouvelle session, après abandon de la précédente, pour disposer des trois positions dans le même contexte natif.

Le défaut d’attribution initial ne justifie plus de rejouer ces séries. Les trajectoires elles-mêmes restent parfois non résolues ou insuffisamment récurrentes, et le contraste ne suffit pas pour tous les groupes. Ce résultat acoustique indéterminé est conservé ; répéter jusqu’à obtenir un verrouillage de B sélectionnerait opportunément une réussite. Aucune famille n’est imposée et les blocs léger/franc restent non exécutés.

## Conditions et protocole de reprise

Départ effectif de cette reprise documentaire : `44e265cadfe72f602c46363cf5399bdcc552ee31`, sur `codex/lot2-3-android`, branche propre et synchronisée. Le correctif initial partait de `14d6f03724d99ed1fd7b743c45beb44699d5c276`.

**Même APK déjà installé**, source propre **`4cffd6f378806f649beb50a43fc33495a453fd1c`**, SHA-256 :

```text
69a9027b42771283e81f9327b80caba23feb5a1d097971d308d87d4172db90dc
```

Aucune recompilation, réinstallation ou modification du calcul audio. Le SHA-256 de l’artefact est revérifié ; l’identité du `base.apk` avait été contrôlée lors de l’installation de cette même session de tests. [Identité réutilisée](preuves/reprise-modale-2026-11-28/apk-identity.json). Le commit du rapport ne devient pas le commit source de l’APK.

Même Pixel 9 Pro XL / Android 17, même floor tom 14″ à huit vis, même montage de téléphone fixé et autre peau étouffée. Le propriétaire confirme séparément disponibilité et absence d’incident pour **chaque position**. Aucun changement à la clé, au kit, à une référence ou à la mesure globale. Aucun comparateur indépendant fourni. Capture microphone mono 48 kHz, PCM uniquement en mémoire.

Les tops sont cette fois commandés individuellement via l’interface debug **déjà dans l’APK**, avec environ **six secondes** entre eux, au lieu de la séquence native fixe de trois secondes. Cinq secondes de silence précèdent le premier ; après le cinquième, six secondes précèdent la fin et la mise en pause. Le réglage du détecteur, bande, largeur maximale et seuils de stabilité restent inchangés. Cette différence de cadence est explicitée ; l’amélioration d’attribution observée ne prouve pas à elle seule que la cadence était l’unique cause du problème précédent.

Le mode de top individuel conserve un compteur « /10 » dans cet APK. Le propriétaire est averti **avant le premier bloc** qu’il n’y aura que cinq tops ; les marqueurs rendent bien les ordinaux 1 à 5. Aucune prétention à une nouvelle interface cinq tops ou à un départ par bouton dans ce mode. La commande `sequence` native n’est pas utilisée pour cette reprise. L’horodatage de frame rendue n’est pas une mesure optique de l’écran.

## Réception des séries

| Position | Génération | Coups confirmés | Tops | Détections dans le bloc et dans les fenêtres | Captures B conservées |
|---|---:|---:|---:|---:|---:|
| Vis 1 | 6 | 5 | 5 | 5 | 5 |
| Vis 5 opposée | 15 | 5 | 5 | 5 | 5 |
| Centre | 21 | 5 | 5 | 5 | 5 |

Les quinze événements sont dans la fenêtre fixe **[−0,15 ; +1,20] s**, sans élargissement a posteriori. Offsets respectifs des tops :

- Vis 1 : **+0,669 ; +0,970 ; +0,582 ; +0,714 ; +0,890 s**.
- Vis 5 : **+1,029 ; +0,857 ; +0,587 ; +0,562 ; +0,691 s**.
- Centre : **+0,709 ; +0,901 ; +0,670 ; +0,574 ; +0,671 s**.

Cadence rendue mesurée : **5,963–6,036 s**. Aucun événement supplémentaire hors des blocs/fenêtres, aucun créneau manquant, aucune multi-détection ni rejet de capture B pendant ces séries. `PREPARATION` indique l’observation conservée sans lecture B, et non un rejet acoustique. Les déclarations, générations, tops, trajectoires acceptées, candidats rejetés avec fréquence/motif et états de réarmement sont dans les [résultats détaillés](preuves/reprise-modale-2026-11-28/results.json), le [résumé](preuves/reprise-modale-2026-11-28/summary.json) et le [journal](preuves/reprise-modale-2026-11-28/metadata.log). Ce sont des métadonnées physiques, **pas un rejeu du PCM physique**.

## Verdict par position et par groupe

**Vis 1 :** cinq captures exploitables. Le groupe bas 123,91–125,91 Hz donne seulement deux trajectoires résolues, avec trois observations ambiguës ; dispersion des deux trajectoires **9,26 cents**. À l’inverse, le groupe 364,68–367,62 Hz est résolu sur les cinq captures, dispersion **4,55 cents**. Aucun pic large indépendant ailleurs n’annule ces captures.

**Vis 5 :** cinq captures exploitables. Deux trajectoires résolues du groupe bas, dispersion **5,12 cents**, mais deux observations ambiguës et récurrence insuffisante. Deux trajectoires seulement du groupe 364,68–367,62 Hz, dispersion **11,06 cents** : ce groupe échoue au minimum de trois répétitions résolues à ce bord. Les groupes vers 171–176 et 189–191 Hz sont présents cinq fois à ce bord, mais dispersés respectivement de **41,42 et 20,20 cents** et non prédominants au bord selon le contraste. Les trajectoires concernées restent évaluées individuellement.

**Centre :** cinq captures exploitables. Pour le groupe bas, aucune trajectoire résolue ; état `unresolved_with_energy_enclosure`, sans assimiler l’absence de résolution à zéro énergie ou à une mauvaise capture. La bande **108,85–141,41 Hz** a une énergie relative bornée dans **[0,327819 ; 0,799841]** par les cellules FFT. Cette bande contient le mode voisin vers 114 Hz : ce n’est pas l’énergie isolée d’un mode à 125 Hz. Le contraste du groupe bas est **[1,0062 ; 2,4550]**, insuffisant pour garantir 1,5. Le groupe 364,68–367,62 Hz dispose de trois trajectoires centrales et d’une énergie bornée **[0,003035 ; 0,003373]** ; son contraste **[1,9862 ; 2,2077]** passe, mais cela ne compense pas la récurrence insuffisante à la vis 5.

Les **onze groupes** du dernier diagnostic sont tous conservés dans le bilan, sans arbitrage par la cible, le premier pic ni une fréquence 126 Hz attendue. Les nombres ci-dessous sont des trajectoires correspondantes, pas le nombre de captures exploitables (5 / 5 / 5). Les règles existantes exigent aussi l’absence d’ambiguïté dans le groupe et la dispersion acceptable.

| Groupe Hz | Trajectoires vis 1 / vis 5 / centre | Contraste borné | Raisons natives exactes |
|---|---:|---:|---|
| 123.91–125.91 | 2 / 2 / 0 | 1.0062–2.4550 | `EDGE1_recurrence_insufficient,EDGE1_candidate_unresolved,EDGE2_recurrence_insufficient,EDGE2_candidate_unresolved,contrast_evidence_insufficient` |
| 171.06–175.56 | 1 / 5 / 0 | 0.6196–0.8660 | `EDGE1_recurrence_insufficient,EDGE1_candidate_unresolved,EDGE2_interstrike_dispersion,contrast_not_edge_prominent` |
| 188.93–191.15 | 0 / 5 / 1 | 0.3054–0.5386 | `EDGE1_recurrence_insufficient,EDGE1_candidate_unresolved,EDGE2_interstrike_dispersion,contrast_not_edge_prominent` |
| 222.93–222.93 | 0 / 1 / 1 | 0.1756–0.2072 | `EDGE1_recurrence_insufficient,EDGE2_recurrence_insufficient,contrast_not_edge_prominent` |
| 240.20–243.77 | 1 / 1 / 3 | 1.0834–1.3348 | `EDGE1_recurrence_insufficient,EDGE1_candidate_unresolved,EDGE2_recurrence_insufficient,EDGE2_candidate_unresolved,contrast_not_edge_prominent` |
| 261.02–261.02 | 0 / 1 / 0 | 0.2027–0.6469 | `EDGE1_recurrence_insufficient,EDGE2_recurrence_insufficient,contrast_not_edge_prominent` |
| 290.76–292.97 | 0 / 3 / 0 | 0.3920–0.4190 | `EDGE1_recurrence_insufficient,EDGE2_candidate_unresolved,contrast_not_edge_prominent` |
| 311.59–313.66 | 2 / 2 / 0 | 0.0593–0.0694 | `EDGE1_recurrence_insufficient,EDGE1_candidate_unresolved,EDGE2_recurrence_insufficient,EDGE2_candidate_unresolved,contrast_not_edge_prominent` |
| 364.68–367.62 | 5 / 2 / 3 | 1.9862–2.2077 | `EDGE2_recurrence_insufficient` |
| 479.91–480.09 | 2 / 0 / 5 | 0.5415–0.5884 | `EDGE1_recurrence_insufficient,EDGE2_recurrence_insufficient,contrast_not_edge_prominent` |
| 548.22–564.71 | 3 / 2 / 0 | 0.2041–0.2127 | `EDGE2_recurrence_insufficient,contrast_not_edge_prominent` |

Verdict natif final : **`decision=indeterminate familyHz=null candidates=11`**. La préparation conserve maintenant **[5, 5, 5] captures**, sans verrouiller de famille. La répétabilité des trajectoires présentes est documentée, mais ne prouve pas leur identité `(1,1)` ni la justesse acoustique.

A rejette les cinq événements près de la vis 1 (`Noise`) et les cinq près de la vis 5 (`AmbiguousModes`) : ces étiquettes de sélection ne signifient pas absence de coup ou capture micro invalide pour B. Au centre, A lit **114,209–114,583 Hz**, dispersion **5,66 cents**, première confirmation au troisième coup. Ces lectures ne choisissent pas la famille B. Aucun appui sur « Suivant », aucune mesure validée dans le produit.

## Clôture, vérifications et suite

Les tops et données des trois positions sont suffisants pour conclure sur **cette tentative de préparation**. Il manque encore une famille résolue et répétée aux deux bords avec contraste suffisamment établi. Les traces permettent maintenant de travailler sur cette limite du candidat ; une nouvelle série identique n’est pas demandée pour contourner l’abstention.

Les blocs de dix coups légers/francs et le retour vis 1 → vis 2 → vis 1 sont **non exécutés**. Le critère « confirmation au cinquième coup, même famille, sans concurrent » reste non évalué pour ces blocs. B demeure en diagnostic, A dans le parcours produit et « Suivant » manuel. Les conseils de serrage par passes attendent la validation acoustique.

Aucun `ACQ Gap` ni `ACQ QueueOverflow`. Maxima instrumentés **245,86 ms de file / 245,74 ms de traitement**, sans preuve d’absence de perte interne au matériel. Abandon depuis l’interface, retour à la fiche du tom, microphone sans état `running`. Les kits sont identiques octet pour octet avant/après cette reprise **et** au snapshot précédant le premier essai du correctif. Référence et mesure globale toujours non définies. [Clôture](preuves/reprise-modale-2026-11-28/closing.json), [appops](preuves/reprise-modale-2026-11-28/appops-after.txt), [état final](preuves/reprise-modale-2026-11-28/apres-abandon.xml).

Vérifications réellement exécutées : reproduction exacte des JSON par les helpers, assertions sur quinze tops/détections/captures et absence d’événements hors top, onze groupes finaux et abstention, contrôles synthétiques du parseur, compilation Python, liens locaux et `git diff --check`. [Journal](preuves/reprise-modale-2026-11-28/verification.log). Aucun nouveau build/test Gradle ou PCM injecté pendant cette reprise ; ces contrôles logiciels restent ceux du build source déjà documenté. Aucun nouveau PCM sur disque, aucun nouvel APK, aucun merge dans `main`.

Commandes utilisées (identifiant ADB gardé privé) :

```sh
adb -s PIXEL shell am force-stop com.tomtune.app
adb -s PIXEL shell am start -W -n com.tomtune.app/.MainActivity --ez tomtune.modalDiagnostic true
# Interface : même floor tom, nouvelle session, départ explicite avant chaque bloc.
# DEBUG_LUG reset ; modal edge1/edge2/center ; cue ordinal=0 ; silence 5 s
# DEBUG_LUG begin ; cinq cue ordinal=1..5 à 6 s ; cue ordinal=0 ; end ; modal measure
# KEYCODE_HOME entre blocs ; abandon dans l’interface en fin de session
# run-as : comparaison privée kits-v1.json ; cmd appops get RECORD_AUDIO
python3 tools/summarize_modal_session.py docs/lot2-3/preuves/reprise-modale-2026-11-28/metadata.log --operator docs/lot2-3/preuves/reprise-modale-2026-11-28/operator.json
python3 tools/analyze_synchronized_preparation.py docs/lot2-3/preuves/reprise-modale-2026-11-28/metadata.log docs/lot2-3/preuves/reprise-modale-2026-11-28/operator.json
python3 docs/lot2-3/preuves/reprise-modale-2026-11-28/verify-results.py
python3 tools/check_modal_metadata.py
```

À la demande explicite du propriétaire, la [recette](RECETTE-MODALE-ANDROID.md) impose désormais de reprendre une série incomplète, interrompue ou mal attribuée avant de conclure, après disponibilité explicite et correction du problème observé. Cette exigence de collecte est distincte du verdict acoustique : un jeu de captures recevable peut démontrer une abstention du candidat.
