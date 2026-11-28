# Diagnostic modal Android — 27 novembre 2026

**Suite du 28 novembre 2026 :** l’[essai physique du floor tom 14″ / 8 vis](ESSAI-MODAL-FLOOR14-2026-11-28.md) a été effectué avec cet APK précis. Il ne valide pas B : la préparation est bloquée par les rejets globaux de trajectoires larges. L’état « en attente » ci-dessous décrit la livraison préparatoire, conservée comme historique.

**Candidat B implémenté en diagnostic ; activation produit et validation physique en attente.** À la demande du propriétaire, cette intervention prépare uniquement l’APK et la recette. Aucun essai sur le Pixel, aucune installation sur le téléphone, aucun nouveau résultat acoustique réel. Les résultats ci-dessous proviennent de PCM synthétique en mémoire, de métadonnées simulées et de l’émulateur Android.

Base effective : `codex/lot2-3-android` à `b1ca4383ae24af467135280990d5577a9187ea5b`. Les modifications documentaires déjà présentes ont été conservées et le [complément fourni](MESURE-MODALE.md) reste une copie identique. Le prompt de sa section 6 a été exécuté après demande explicite du propriétaire. Le point de comparaison physique demeure l’[essai floor tom du 26 novembre](ESSAI-FLOOR14-2026-11-26.md), réalisé avec l’APK source `78ccc89`.

## Comportement livré

Lancement explicite d’un APK debuggable avec `tomtune.modalDiagnostic=true`. Le parcours habituel conserve son estimateur et « Suivant » manuel. Le panneau **Diagnostic modal A/B**, disponible sur les deux peaux, montre la préparation, la famille mesurée, la lecture B, son compte, sa stabilité et ses abstentions. Il est localisé en FR, EN, ES et DE. Sans cet extra, le panneau et le candidat B restent désactivés. Le centre produit ne reçoit pas la comparaison modale.

**A** est l’estimateur local actuel, sans modification des équations de détection ni de sélection : 55–900 Hz, RMS 0,010, bruit ×5, enveloppe ×2,2, réarmement 400 ms et retour sous RMS 0,010. Il reste responsable des événements produit et de « Suivant ». **B partage exactement les détections et les 320 ms analysées par A**, sans second détecteur ni seconde capture. Il reçoit directement les spectres du même impact A, y compris quand A rejette la sélection. Les comparaisons historiques `lot0` et `band80_700`, natives et appariées, sont conservées. Le contraste détecteur A/B n’est donc pas un changement de seuil : tout défaut de capture commun doit d’abord être caractérisé.

L’extraction FFT est isolée dans `SpectralPeakExtractor`. Le sélecteur A conserve ses six pics, son plancher de puissance 0,035 et ses calculs antérieurs. B utilise les pics observés à partir de 0,001 du maximum, limités à douze par fenêtre. Pour chaque pic, le diagnostic calcule le rapport au fond spectral médian, la part d’énergie dans la bande et la largeur à mi-puissance. Ce fond spectral n’est pas un SPL étalonné ni une référence acoustique indépendante. Les échantillons restent en mémoire, puis sont libérés sur leur worker à l’arrêt ; aucun export PCM n’a été ajouté.

## Règles B figées pour cette comparaison

| Élément | Hypothèse debug |
|---|---|
| Fenêtres | Hann 128 ms à +20, +84 et +148 ms ; FFT/interpolation existantes. Lecture à la troisième fenêtre, soit une phase centrée vers +212 ms. |
| Continuité | Au moins les deux dernières fenêtres, ±35 cents entre voisines et somme des déplacements absolus ≤70 cents. Entrée tardive autorisée ; aucune obligation d’éligibilité dans la première fenêtre A. |
| Niveau | Pic ≥8 fois le fond spectral médian en puissance ; concentration ≥0,45 dans les fenêtres utilisées. Le seuil absolu d’énergie de l’extracteur reste appliqué. |
| Identité des pistes | Refus des embranchements, pics partagés et paires séparées de moins de 15,625 Hz dans une fenêtre observée. Refus d’une piste dont un pic a une largeur à mi-puissance >18 Hz. Ce sont des garde-fous conservateurs, pas une résolution acoustique garantie. |
| Préparation | Au moins trois frappes exploitables à chacune des positions bord 1, bord 2 et centre, avec **l’autre peau étouffée dans le même montage**. Cinq répétitions maximum conservées par position. Les coups de préparation ne comptent pas dans les blocs de mesure B. |
| Récurrence | Une seule piste correspondante par frappe, présente au moins trois fois par position ; appariement à ±90 cents ; dispersion ≤18 cents séparément à chaque position. Les différences réelles entre les deux positions ne sont pas assimilées à de l’instabilité interfrappes. |
| Contraste | Médiane de la part d’énergie tardive à chaque position. Score = plus faible médiane des deux bords / médiane au centre. Score du gagnant ≥1,5 et avantage ≥1,5 sur le concurrent récurrent. Sinon famille indéterminée. |
| Ancrage | Médiane dans le domaine logarithmique des Hz mesurés aux bords ; ancre figée pour la peau et le tour. Une seule trajectoire dans ±180 cents de cette ancre est requise à chaque frappe de mesure. Aucun choix par cible, premier pic ou relation d’octave. |
| Série | `StrikeSeries` existant : 3 lectures dans 8 cents ou 5 dans 18 cents, fenêtre de cinq. Une abstention B invalide la décision et vide sa série ; la dernière stabilité reste informative. Une contradiction exploitable doit se reconfirmer. |
| Contexte | Série neuve à chaque changement de vis, reset de bloc, reprise ou capture ; famille conservée sur la même peau et le même tour. Nouvelle peau, nouvelle passe, nouveau cycle de correction ou nouvelle session : préparation effacée. Une frappe commencée avant un changement de position de préparation est ignorée par B. |

Le contraste donne une famille de bord **provisoire**. Il ne certifie pas à lui seul le mode `(1,1)`. Si une résonance est trop faible au centre pour être observée dans trois répétitions, cette première version s’abstient. Des concurrents proches peuvent aussi empêcher toute identification. Ces limites sont exposées pour orienter la recette, sans forcer une lecture.

B ne valide aucune vis et ne modifie aucune référence. Son état `ready` sert à évaluer le candidat. « Suivant » continue de dépendre de A pendant le diagnostic ; la recette demande de ne pas l’utiliser durant les deux blocs. Les états B distinguent niveau/bruit, saturation, trajectoire perdue, modes concurrents, préparation incomplète et famille absente. Le calcul de la mesure centrale, le stockage, les coefficients du profil et les conseils existants sont préservés.

## Acquisition et tops

Le broadcast debug `command=sequence` démarre, uniquement dans une mesure locale active, cinq secondes de silence, dix tops visuels sur le téléphone espacés d’environ trois secondes, puis cinq secondes après le dernier top. Le reset préalable vide les séries A/B et conserve la famille préparée. L’écran reste allumé pendant cette séquence. Un changement de contexte, l’arrière-plan ou une interruption l’arrête ; aucune reprise automatique des tops.

`MARK command=cue` et `MARK command=presented` portent l’horloge monotone Android. Le second inclut le timestamp de frame Compose. C’est un repère de rendu logiciel, pas une mesure optique de l’instant où l’écran émet le top. Le `CLOCK` AudioRecord existant relie les frames PCM à cette horloge pour le microphone réel. Le marqueur de rendu est privilégié par le résumé ; sans `CLOCK`, l’attribution est explicitement indisponible, notamment dans la fixture injectée Android.

Autour de chaque top : au plus 60 hops de 5 ms avant le traitement du top, puis 240 hops après. Même sans détection, `ACQ Hop` donne frames, RMS, crête, saturation, bruit, enveloppe, armement avant/après et condition bloquante. `ACQ CueReceipt` indique aussi si le parcours écoute réellement. `ACQ Stream`, `Command`, `Gap` et `QueueOverflow` exposent la progression reçue, les délais de file et de traitement et les discontinuités visibles. Ils ne prouvent pas l’absence de perte interne au matériel AudioRecord.

## Vérifications et résultats

- Tests JVM : **66 tests** ; shared Android : **56 tests** ; application Android : **2 tests**, sans échec final. Les suites existantes sont conservées. [Journal et comptes](preuves/mesure-modale/tests-counts.json).
- PCM injecté à 8 et 48 kHz : préparation distincte puis deux blocs de dix formes identiques à gains 0,4 et 0,9, sans équivalence à une force de frappe physique. Famille connue du générateur : 184 Hz au bord, plus proéminente que 135 Hz au bord et moins au centre. Dans les blocs de mesure, le générateur applique une dérive et la phase tardive vaut environ 184 Hz. **A : dix rejets par bloc ; B : première stabilité au troisième coup, environ 184,085 Hz**, dans les deux blocs et aux deux taux. Les événements A sont comparés exactement à A seul sur chaque bloc PCM. [Trace 8 kHz](preuves/mesure-modale/modal-injected-8000.log), [trace 48 kHz](preuves/mesure-modale/modal-injected-48000.log).
- Les contrôles couvrent une vraie FFT de chirp 139→135 Hz, concurrent faible, entrée tardive, disparition, croisement, partage de pic, silence, bruit, saturation et mode réel synthétique à 700 Hz. Préparation sans contraste, concurrents à scores égaux, différence réelle entre vis et perte de famille provoquent les états attendus. L’identité du mode synthétique ne qualifie pas celui du floor tom.
- Métadonnées simulées : top sans impact (60 hops avant / 240 après), changement de position pendant une frappe, horloges/générations distinctes, rangs déclarés uniquement par opérateur, doublons et créneaux sans détection séparés, pas de conclusion de justesse. [Contrôle du parseur](preuves/mesure-modale/check-metadata.log).
- Émulateur API 36, **PCM injecté et aucun micro physique** : préparation via les commandes debug, famille autour de 184 Hz, série B, absence d’avancement automatique, sélection manuelle vis 1 → 2 → 1, tops natifs et timestamps de rendu, interruption/reprise et abandon sans modification du snapshot des kits. [Recette locale](preuves/mesure-modale/emulator.log), [trace](preuves/mesure-modale/modal-trace.log).
- FR/EN/ES/DE : mêmes clés et placeholders pour les nouvelles chaînes ; panneau contrôlé visuellement en français. Aucun essai physique ni contrôle linguistique par des musiciens revendiqué.

Un contrôle PCM de croisement a d’abord exposé une fausse continuité lorsque deux modes fusionnaient dans un maximum. La garde sur les paires non résolues et la largeur spectrale a été ajoutée avant la validation finale. Un premier retour d’arrière-plan du helper UI était envoyé avant l’arrêt effectif Android ; le helper attend maintenant le `CaptureStop` avant de relancer. Ces tentatives ne sont pas comptées comme des validations réussies. Gradle et ADB requièrent ici une exécution hors sandbox pour leurs sockets locales.

Commandes principales réellement exécutées :

```sh
./gradlew :shared:jvmTest :shared:testDebugUnitTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --console=plain
python3 tools/verify_modal_android.py --adb /private/tmp/tomtune-tools/android-sdk/platform-tools/adb --output /private/tmp/tomtune-modal-emulator-proof
python3 tools/check_modal_metadata.py
python3 tools/check_mode_metadata.py
git diff --check
```

Environnement de build : JDK 17 et SDK sous `/private/tmp/tomtune-tools`, `GRADLE_USER_HOME=/private/tmp/tomtune-tools/gradle`. Les commandes Python ont été compilées avec `py_compile`. La copie du complément a été contrôlée avec `cmp` et les liens documentaires locaux vérifiés.

## Livraison et décision suivante

Un seul APK debug final au chemin `composeApp/build/outputs/apk/debug/composeApp-debug.apk`. Le commit source exact, le SHA-256, l’identité embarquée et le certificat sont consignés dans [livraison.json](preuves/mesure-modale/livraison.json). Le build final part d’un commit source propre ; les preuves finales sont ajoutées ensuite par un commit documentaire. Aucun merge dans `main`, aucun push ni publication.

Identité finale : source `a5eafb520a52f2892c9759334bd01e019c355599`, `worktreeDirty=false` dans le binaire ; SHA-256 **`3d3f89152e1c5242ec4a00e60b9f34cd9dbc1aec4cfa6a35b621136c902d298c`**. Certificat SHA-256 `6b8fae72dbd4481071bde7fbf160eb67c811e8de1d7b79a59cd585cf08f15c42`, identique à celui documenté pour l’APK précédent du Pixel. Le SHA-256 du `base.apk` installé sur l’émulateur est strictement identique au final livré. La recette locale a été rejouée avec cet APK précis. [Build final](preuves/mesure-modale/build-tests-final.log), [vérification installée](preuves/mesure-modale/installed-emulator.json), [signature](preuves/mesure-modale/signature.log).

La trace finale couvre sept générations de capture, 3 274 hops autour des tops, dix tops de la première séquence espacés de 3,000 à 3,017 s, puis une seconde séquence volontairement interrompue. Aucun `Gap`, `QueueOverflow` ou avancement automatique. La reprise reçoit bien de nouvelles frames. Maximum observé de file : **117,3 ms** ; de traitement d’un bloc : **127,7 ms**, pendant les rafales de diagnostic. Ces durées sont propres à l’émulateur ; leur mesure sur le Pixel reste à faire. [Métriques finales](preuves/mesure-modale/emulator-metrics.json), [résumé sans attribution physique](preuves/mesure-modale/emulator-summary.json). Le panneau français a été inspecté visuellement ; l’[arbre accessible](preuves/mesure-modale/modal-panel.xml) conserve les libellés. Les PNG de contrôle restent temporaires, hors dépôt.

La [recette préparée pour le Pixel](RECETTE-MODALE-ANDROID.md) fixe la préparation séparée, les deux blocs et leurs annotations. Le script de résumé compare A/B sur les mêmes détections, sépare les événements hors créneau et donne la première stabilité conditionnelle au rang de coup déclaré. Les confirmations d’un faux mode restent **non évaluées sans référence indépendante** ; le script ne transforme pas une concordance temporelle en preuve d’un coup joué.

L’ordre produit visé reste : **égaliser chaque peau sur une famille comparable, puis vérifier la hauteur du fût entier avec les deux peaux libres**. Les sections D/E du complément constituent la spec du travail suivant. Ni plan de correction par passes, ni fractions de tour, ni activation de B dans le parcours principal dans cette livraison. La décision attend la recette acoustique ; si la famille reste indéterminée, chercher une référence acoustique indépendante plutôt que multiplier les seuils.
