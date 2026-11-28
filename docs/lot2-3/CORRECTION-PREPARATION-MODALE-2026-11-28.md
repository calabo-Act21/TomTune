# Préparation modale corrigée — rejeu de décision du 28 novembre 2026

**Le rejet global est corrigé, mais les données disponibles ne valident encore aucune famille.** Le moteur B conserve maintenant les trajectoires exploitables indépendamment des pics larges ailleurs dans le spectre. Sur les métadonnées du floor tom, le groupe 124,47–128,59 Hz possède cinq trajectoires retenues à chacun des deux bords. L’identification s’abstient toutefois : la dispersion à la vis 5 vaut **56,45 cents**, et la borne centrale ne garantit qu’un contraste de **1,147**, sous le seuil expérimental de 1,5. Aucune fréquence n’est imposée comme résultat attendu.

Départ effectif : **`14d6f03724d99ed1fd7b743c45beb44699d5c276`**, branche `codex/lot2-3-android`, arbre propre et branche distante synchronisée au départ. Lecture de `AGENTS.md`, `SPEC.md`, du brief du lot, de [MESURE-MODALE.md](MESURE-MODALE.md), de l’[essai physique de référence](ESSAI-MODAL-FLOOR14-2026-11-28.md) et du code modal. Les métadonnées originales restent inchangées.

**Pas de nouvel essai Pixel ni d’APK livré.** Le build debug sert à vérifier le code ; il n’est pas un candidat livré pour une recette physique. Les données ne justifient pas encore de demander une nouvelle série de frappes. Aucun accès au téléphone n’a été effectué dans cette intervention. Le dernier APK livré reste celui de source `a5eafb5` ; le fichier correspondant a été préservé avant le build de vérification puis restauré à l’identique.

## Qualité par trajectoire

`ModalTrajectoryExtractor` est séparé de l’état de session. Il construit les chemins entre fenêtres voisines, garde la limite de **35 cents par pas**, **70 cents de déplacement cumulé**, le rapport au fond spectral **≥8** et la largeur maximale **18 Hz**. La limite de largeur n’a pas été élargie.

Chaque chemin est évalué séparément. Ses pics trop larges, son manque d’indices, une mauvaise fenêtre, un embranchement ou un pic partagé rejettent **ce chemin**, avec un `MODAL CandidateRejected` donnant fréquence, première fenêtre et motif. Les autres chemins indépendants restent disponibles. Une capture saturée ou une phase tardive insuffisante reste un rejet de capture.

La compétition locale utilise le recouvrement des intervalles à mi-puissance et les liens du graphe temporel. Le test global « toute paire à moins de 15,625 Hz invalide toute la frappe » disparaît. Lors d’une entrée tardive, le voisinage de 15,625 Hz dans la fenêtre précédente protège contre une paire qui a fusionné dans un maximum unique. Le contrôle PCM de croisement reste rejeté près de ce maximum, tout en conservant un autre mode indépendant. Une largeur absente dans les métadonnées n’est pas une preuve de pic fin : les chemins sans les indices nécessaires s’abstiennent. Ces contrôles restent des hypothèses de résolution, pas une identification acoustique certifiée.

B reste derrière l’entrée debug existante. A produit les événements du parcours, et seul **« Suivant » manuel** valide une vis. Les paramètres de déclenchement, la bande **55–900 Hz**, les règles **3/8 ou 5/18 cents**, les références, la mesure centrale produit et les conseils sont préservés. Les tests d’identité des événements A et de comparaison avec le lot 0 figé sont conservés et passent.

## Prise centrale exploitable, mode faible et énergie inconnue

La préparation conserve les observations de bonne qualité même si aucune trajectoire n’est résolue dans le voisinage d’une famille. Une prise centrale inexploitable ne compte pas comme une mesure de faible énergie et ne remplace pas une bonne observation mémorisée. Le compteur de préparation indique les captures exploitables ; il ne garantit pas une famille identifiée.

`ModalFamilyEvaluator` examine toutes les familles récurrentes aux bords, sans cible musicale, premier pic ni classement par puissance pour fixer la fréquence. Les groupes fréquentiels sont construits sans scinder les répétitions pour obtenir artificiellement une série stable. Un groupe relié par une chaîne excessivement étendue est déclaré ambigu. Pour chaque position, toutes les observations exploitables correspondantes participent au contrôle de dispersion ; aucune sous-série favorable de trois n’est extraite d’un groupe de cinq contradictoire.

Pour comparer au centre, une bande fixe est construite à partir de l’enveloppe fréquentielle mesurée aux bords, de la marge d’appariement existante de ±90 cents et du support de l’intégration des pics. L’énergie centrale est un **intervalle**, jamais un zéro déduit de l’absence de pic résolu :

- **Avec le résumé spectral complet du calcul actuel**, des cellules disjointes de quatre bins FFT fournissent une borne inférieure par les cellules entièrement dans la bande et une borne supérieure par toutes celles qui la rencontrent. Leur somme, leur continuité et leur couverture de la bande locale sont vérifiées. Un résumé incomplet ou incohérent donne `[0, 1]`, donc aucune preuve d’absence.
- **Avec les anciennes métadonnées du 28 novembre**, les masses déjà enregistrées dans les régions de ±4 bins autour de certains pics sont utilisables. La masse de régions disjointes hors de la bande minore l’énergie de son complément : l’énergie cherchée est au plus `1 − masse extérieure certifiée`. Un calcul par intervalles évite de soustraire deux fois des régions qui se recouvrent. Les masses entièrement à l’intérieur fournissent une borne inférieure. Les masses incohérentes ne certifient jamais une énergie faible.

Il s’agit de bornes sur **l’énergie spectrale observée dans un voisinage fréquentiel**, bruit et autres contributions compris. Ce n’est pas une décomposition de l’énergie intrinsèque de modes superposés, notamment en présence d’interférences. Le contraste reste un indice diagnostic de proéminence au bord, sans preuve à lui seul du mode `(1,1)`.

La borne basse du contraste utilise la plus faible médiane d’énergie des deux bords divisée par la borne haute centrale. La borne haute du contraste utilise la borne basse centrale ; si celle-ci vaut zéro, le contraste supérieur est indéterminé/non borné, pas égal à zéro. Le seuil de 1,5 et la marge de 1,5 sur un concurrent plausible doivent être établis avec ces intervalles ; un concurrent dont le contraste reste insuffisamment borné ne peut être éliminé par commodité.

Les futurs diagnostics enregistrent `PeakEvidence` pour les qualités de chaque pic et `EnergyCells` pour les masses spectrales. Cette journalisation supplémentaire est limitée à la capture native A/B du mode B actif, en lignes courtes, et non multipliée sur les six calculs historiques. Aucun échantillon PCM ni phase FFT n’est sérialisé.

## Rejeu des données versionnées : décision, pas PCM physique

Le test JVM `ModalPhysicalMetadataTest` lit le journal versionné et reconstruit les quinze groupes du manifeste du rapport de référence : génération 3 / strikes 22–26, génération 6 / strikes 1–5 et 6–10. Les fenêtres, concentrations et taux de saturation viennent du journal. Les rapports au bruit, fractions d’énergie et largeurs sont restaurés **uniquement pour les pics dont ces valeurs ont été journalisées** dans les anciennes trajectoires. Les autres indices restent manquants.

Le test appelle exactement les mêmes `ModalTrajectoryExtractor` et `ModalFamilyEvaluator` que l’application. Il ne réimplémente pas la décision en Python. **Le PCM physique n’existe pas sur disque et n’a pas été rejoué.** Les quinze observations sont celles rapprochées des déclarations opérateur dans le rapport précédent, sans horodatage indépendant de chaque coup ; les vingt et une autres détections ne deviennent pas des coups attribués. Aucun taux de détection ni délai au cinquième coup physique n’est déduit de ce rejeu.

[Rejeu détaillé : trajectoires conservées, abstentions et verdicts](preuves/correction-preparation-modale-2026-11-28/replay-metadata.json).

### Groupe bas, sans fréquence gagnante imposée

| Position | Fréquences tardives conservées, en Hz | Dispersion | Verdict |
|---|---|---:|---|
| Bord, vis 1 | 125,973 ; 126,361 ; 126,402 ; 126,109 ; 126,124 | 5,88 cents | Cinq observations cohérentes ; la masse tardive médiane vaut 0,7893 de la bande. |
| Bord, vis 5 | 124,593 ; 124,469 ; 128,262 ; 128,595 ; 128,109 | **56,45 cents** | Cinq observations conservées dans **un seul groupe** ; dispersion supérieure à 18 cents. |
| Centre, peau opposée étouffée | Aucune trajectoire qualifiée dans cette famille avec les indices enregistrés | Non calculable | **Cinq prises exploitables**, famille non résolue ; énergie bornée, sans assimilation à zéro. |

Les lectures vers 124,5 Hz et celles vers 128,3 Hz à la vis 5 ne sont ni deux familles créées arbitrairement, ni remplacées par une moyenne. Elles constituent une famille candidate provisoire avec deux amas d’observations et une dispersion excessive. Les métadonnées ne permettent pas d’en attribuer la cause à une force de frappe, une position différente ou une paire de modes réels.

Pour ce groupe, la bande centrale évaluée est environ **109,37–144,25 Hz**. Elle recouvre une partie du voisinage de la résonance centrale plus basse vers 113–114 Hz. Les anciens résumés ne permettent pas d’en isoler la contribution autour du groupe de bord. La médiane de l’encadrement central est **`[0 ; 0,68807]`** de l’énergie de bande. D’où un contraste seulement garanti **≥1,14717** ; sa borne supérieure n’est pas déterminée. Le contraste pourrait être suffisant, mais les métadonnées ne le prouvent pas. Cette insuffisance et la dispersion de la vis 5 sont deux motifs distincts d’abstention.

### Autres familles examinées

Le tableau ci-dessous présente tous les groupes issus des trajectoires conservées aux bords. Les comptes indiquent les observations ayant une seule trajectoire correspondante ; les captures ou chemins ambigus ne sont pas remplacés par une valeur moyenne. Les raisons détaillées par observation et par position sont dans le JSON.

| Groupe de fréquences aux bords (Hz) | Observations bord 1 / bord 5 / centre | Motifs empêchant la validation |
|---|---:|---|
| 124.47–128.59 | 5 / 5 / 0 | bord 5 : dispersion excessive ; contraste insuffisamment borné |
| 177.08–178.36 | 0 / 3 / 0 | bord 1 : récurrence insuffisante ; contraste observé non favorable au bord |
| 190.58–194.18 | 1 / 2 / 5 | bord 1 : récurrence insuffisante ; bord 1 : candidats non distingués ; bord 5 : récurrence insuffisante ; contraste observé non favorable au bord |
| 221.90–224.64 | 1 / 2 / 0 | bord 1 : récurrence insuffisante ; bord 1 : candidats non distingués ; bord 5 : récurrence insuffisante ; contraste observé non favorable au bord |
| 239.92–245.93 | 3 / 2 / 1 | bord 1 : candidats non distingués ; bord 5 : récurrence insuffisante ; bord 5 : candidats non distingués ; bord 5 : dispersion excessive ; contraste observé non favorable au bord |
| 265.04–268.31 | 2 / 1 / 3 | bord 1 : récurrence insuffisante ; bord 1 : candidats non distingués ; bord 5 : récurrence insuffisante ; contraste insuffisamment borné |
| 293.12–296.03 | 1 / 1 / 2 | bord 1 : récurrence insuffisante ; bord 1 : candidats non distingués ; bord 5 : récurrence insuffisante ; contraste observé non favorable au bord |
| 313.60–318.99 | 0 / 3 / 0 | bord 1 : récurrence insuffisante ; bord 5 : candidats non distingués ; bord 5 : dispersion excessive ; contraste insuffisamment borné |
| 339.91–339.91 | 0 / 1 / 0 | bord 1 : récurrence insuffisante ; bord 5 : récurrence insuffisante ; contraste insuffisamment borné |
| 365.44–384.34 | 4 / 5 / 5 | bord 1 : candidats non distingués ; bord 5 : dispersion excessive ; contraste observé non favorable au bord |
| 428.92–439.93 | 0 / 3 / 1 | bord 1 : récurrence insuffisante ; bord 1 : candidats non distingués ; bord 5 : dispersion excessive ; contraste insuffisamment borné |
| 553.74–572.59 | 1 / 3 / 3 | bord 1 : récurrence insuffisante ; bord 1 : candidats non distingués ; bord 5 : candidats non distingués ; bord 5 : dispersion excessive ; contraste observé non favorable au bord |

**Verdict global : `indeterminate`, `familyHz=null`.** Le nouveau code permet d’examiner les familles au lieu de rejeter toute la préparation, mais il ne transforme pas ces données en une fréquence certaine.

## Vérifications réalisées

- **75 tests JVM, 64 tests shared Android, 2 tests de l’application Android**, zéro échec final. [Comptes](preuves/correction-preparation-modale-2026-11-28/tests-counts.json), [journal du build et des tests](preuves/correction-preparation-modale-2026-11-28/build-tests.log).
- PCM injecté : candidat net à 184 Hz avec une résonance large indépendante vers 500 Hz ; conservation du candidat. Croisement/fusion près d’un candidat ; abstention locale, avec conservation d’un mode indépendant à 700 Hz.
- PCM injecté : composante à 184 Hz trop faible au centre pour entrer dans les pics observés, avec prise centrale exploitable dominée par 135 Hz. L’encadrement spectral reste **strictement positif**, suffisamment faible pour établir le contraste dans ce contrôle à vérité connue. Il ne s’agit pas d’un résultat sur le floor tom.
- PCM injecté : prise centrale bruitée de qualité insuffisante ; aucune identité de famille validée et aucune énergie centrale nulle inventée.
- Contrôle de marge bornée : une famille peut être choisie sur un contraste démontré malgré un pic de bord moins puissant ; deux contrastes non séparés imposent l’abstention.
- Contrôles de métadonnées : régions énergétiques qui se recouvrent, masses incohérentes et cellules spectrales incomplètes. Aucun de ces cas ne crée artificiellement un contraste favorable. Le rejeu physique conserve les cinq valeurs de chaque bord du groupe bas, constate l’absence de trajectoire centrale qualifiée et s’abstient.
- Tests existants conservés : glissade 139→135 Hz, entrée tardive, silence, saturation, modes concurrents, réarmement, générations de capture, source PCM injectée, stabilité, références et avancement manuel. Les événements de A restent exactement comparés à A seul et à la version figée du lot 0 là où prévu.
- **Build Android debug réussi**. Aucun émulateur ni Pixel utilisé pour une nouvelle recette dans cette intervention. Le binaire de vérification, construit sur l’arbre de travail avant commit, reste temporaire hors livraison. Le dernier APK livré a été préservé puis restauré à son chemin habituel, SHA-256 inchangé.

```sh
TOMTUNE_MODAL_REPLAY_OUTPUT=/private/tmp/tomtune-quality-replay.json ./gradlew -Pmobile=false :shared:jvmTest --console=plain
TOMTUNE_MODAL_REPLAY_OUTPUT=/private/tmp/tomtune-quality-replay.json ./gradlew :shared:jvmTest :shared:testDebugUnitTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --console=plain
git diff --check
```

JDK 17, SDK et cache Gradle sous `/private/tmp/tomtune-tools` ; exécution hors sandbox nécessaire aux sockets locales de Gradle. Les assertions de traces anciennes ont été adaptées aux nouveaux noms des champs de contraste borné ; les autres tests sont conservés. [Vérification finale des preuves](preuves/correction-preparation-modale-2026-11-28/verification.log).

## Ce qui manque avant un nouvel essai

1. **Une preuve centrale plus précise dans la bande de la famille**, ou une méthode indépendante permettant de distinguer la famille de bord d’une résonance centrale voisine. Les anciennes métadonnées n’enregistrent pas la distribution des bins dans les zones qui se recouvrent. Les nouvelles cellules pourront resserrer un encadrement observé ; elles ne sépareront pas magiquement des modes non résolus dans 128 ms.
2. **Des répétitions attribuées dès la préparation**, pour examiner le groupe de la vis 5 sans sélectionner seulement ses trois dernières valeurs. Les tops synchronisés rendront le comptage et les événements hors top observables ; ils ne suffisent pas à expliquer l’origine acoustique des deux amas. Un geste et un montage mieux documentés, et si possible un comparateur indépendant, restent nécessaires pour interpréter cette variation.

Aucun nouvel essai n’est demandé sur la seule base de ce rejeu. Si une future vérification justifie une session, elle devra utiliser les tops visuels **dès chacune des positions de préparation**, avec annotations des coups réellement joués. Seulement après identification d’une famille : un bloc de dix coups légers et un de dix plus francs, même montage/cadence, reset vérifié, A/B sur le même PCM, première confirmation au plus tard au cinquième coup attribuable et aucune confirmation concurrente. Le retour vis 1 → vis 2 → vis 1 reste conditionné à la réussite des deux blocs. Sans comparateur, la justesse acoustique restera ouverte.

B demeure en diagnostic, A dans le parcours produit, « Suivant » manuel. Les conseils de serrage par passes restent un travail ultérieur après validation acoustique. Code, preuves et rapport sont destinés à la branche du lot 2–3, sans fusion dans `main`.
