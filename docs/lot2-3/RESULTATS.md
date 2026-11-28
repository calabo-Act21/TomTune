# Livraison Android 2–3 — 24 novembre 2026

## Périmètre et base

Branche locale `codex/lot2-3-android`, issue de `origin/main` à `4868858` après `git fetch origin main`, puis vérification par `git fetch origin`. Le pilote 1.1A fusionné est conservé. Un seul agent. Aucun push, aucune PR ni publication. Le tableau des lots de SPEC.md acte une livraison Android commune pour mesure et guidage.

Lus : AGENTS.md, SPEC.md, LOT-2-3.md, PARCOURS.md, HTML du filaire, charte 1.1A, index, catalogue et ancrages. La lecture du HTML fixe les transitions ; son ouverture `file://` dans le navigateur intégré a été refusée par la politique du navigateur. Aucun contournement ni contrôle interactif du HTML revendiqué. L’interface Android a été contrôlée sur émulateur avec captures.

L’inventaire initial avait été effectué sur l’ancienne copie locale de main. Les **26 déclinaisons sont bien présentes sur le main actualisé**. Elles sont intégrées, sans production ni modification d’image. Voir les vérifications ci-dessous et l’index 1.1 mis à jour.

## Comportement livré

- Depuis la fiche d’un rack ou floor tom : référence exacte ou suggestion par diamètre → choix de cible temporaire MIDI 28 à 60 → frappe et ses vis → conseils et nouvelle passe → résonance et ses vis → centre → comparaison, remesure ou correction des deux peaux → fin et retour au même tom. Les fiches affichent l’état, la référence, la dernière mesure et leur écart. Caisse claire et grosse caisse n’ont pas d’action d’accordage guidé.
- Profil v1 figé pour la session : frappe ×1,50, résonance ×1,85. Les Hz stockés ne sont jamais arrondis à la note affichée. La cible de session ne remplace pas la référence au démarrage ni pendant les mesures.
- Même estimateur TomStrikeAnalyzer, sans biais de cible. Bandes distinctes : vis 55–900 Hz, centre 35–550 Hz. Événements consommés dans l’ordre avant la publication de l’état d’affichage. Détection immédiate, valeur provisoire, rejet motivé ou instabilité, puis confirmation. Trois frappes si dispersion ≤8 cents, cinq si ≤18 cents ; au-delà, redémarrage avec la dernière estimation ; médiane des Hz.
- Une confirmation avance vers **une seule prochaine vis non mesurée**, dans l’ordre horaire. Dernière confirmation visible ; toucher d’une vis pour la remesurer, confirmations du tour conservées ; nouveau tour vide. Chaque réarmement invalide la génération précédente, les détections en attente et la série. Les événements sans détection, doublons et retours tardifs ne font pas avancer. Une discontinuité PCM impose une reprise à série vide. Une correction efface le résultat central et exige une nouvelle mesure avant la fin.
- AndroidPcmSource derrière PcmSource pour le lancement normal. Permission rattachée à sa demande exacte, une capture maximum, arrêt au résultat, aux conseils, à l’arrière-plan et à la sortie ; reprise explicite au même stade. Un ViewModel garde la session lors des changements de configuration. Une session temporaire n’est pas restaurée après destruction du processus ; aucun brouillon ne modifie les valeurs enregistrées.
- « Terminer » écrit la mesure centrale stable. L’action explicite qui affiche la cible et l’enregistre comme référence écrit les deux valeurs ensemble. En cas d’échec, résultat et actions restent disponibles. Sérialisation des écritures, double appui dédupliqué et contrôle des IDs/configuration. Le codec lit le schéma 1 historique avec champs optionnels absents. Le même fichier `kits-v1.json`, mutex, synchronisation et renommage atomique sont conservés. Un diamètre changé efface référence et mesure ; un renommage les conserve. Les mesures de vis restent propres à chaque session/tour.
- Fond uni `#E3D1CA` sous toutes les barres système. Nouvelles ressources et notation des notes en FR, EN, ES et DE ; nombres formatés à l’affichage, valeurs et IDs indépendants de la langue.

## Visuels

28 PNG alpha embarqués au total (deux pilotes et 26 déclinaisons). Pour les 26 nouvelles images : dimensions égales à leurs sources, **zéro différence RGB** ; seul l’alpha change. Les anciens pilotes sont préservés. Contrôle binaire d’identité des fichiers dans l’APK, sans recompression des sources par notre préparation d’assets.

Sept cartes de kit ajoutées sur le modèle du pilote, vérifiées par superposition peau/coque et ordre d’occlusion. Chaque carte référence son image exacte, ses dimensions, son empreinte et sa validation technique. Le rendu et les IDs restent une publication indivisible ; protections de chargement/tardivité du 1.1A conservées. Zéro floor et échec de chargement gardent leur schéma adapté.

Guidage photo activé uniquement pour **la frappe rack 12″ / six vis**, après inspection des six têtes sur le PNG alpha exact et publication de son manifest propre. Les autres faces utilisent le schéma avec le vrai nombre de vis (3 à 12). Les autres images alpha servent aux fiches, sans activer des ancrages non vérifiés. Flèche Compose, toucher 48 dp et accessibilité prennent le même point et le même repère proportionné. Les cartes sont techniquement vérifiées ; précision tactile sur téléphone et TalkBack restent physiques.

Preuves : [cartes superposées](preuves/cartes-kits.png), [RGB et alpha](preuves/assets-rgb.log), [index et règles d’activation](../visuels/lot1.1/INDEX.md).

## Commandes et résultats

Environnement local réutilisé :

```sh
export JAVA_HOME=/private/tmp/tomtune-tools/jdk-17.0.21.1+2/Contents/Home
export GRADLE_USER_HOME=/private/tmp/tomtune-gradle
export ANDROID_HOME=/private/tmp/tomtune-tools/android-sdk
```

| Vérification exécutée | Résultat |
|---|---|
| `./gradlew -Pmobile=false :shared:jvmTest --console=plain` | **40 tests réussis**, dont tous les tests antérieurs conservés. [Journal](preuves/jvm-tests.log). |
| `./gradlew :composeApp:testDebugUnitTest :composeApp:assembleDebug --console=plain` | **2 tests du codec réussis**, lecture réelle d’un ancien snapshot, aller-retour des Hz exacts, valeurs invalides refusées. Build réussi. [Journal](preuves/android-tests-build.log). |
| `./gradlew :composeApp:assembleDebug --console=plain` | Build final réussi après passage de la source de diagnostic sur worker, avec invalidation synchrone des callbacks. [Journal](preuves/build-debug.log). |
| `python3 tools/check_lot11_assets.py --apk composeApp/build/outputs/apk/debug/composeApp-debug.apk` | Contrôles historiques préservés : sources et pilotes identiques dans l’APK. |
| `python3 tools/check_lot23_assets.py --apk composeApp/build/outputs/apk/debug/composeApp-debug.apk` | 28 PNG, huit cartes de kit avec points peau/coque et priorité des recouvrements, manifest des six vis, 127 clés dans chacune des quatre langues, paramètres de format identiques et fichiers embarqués exacts. |
| `python3 tools/verify_lot23_emulator.py --adb "$ANDROID_HOME/platform-tools/adb" --output docs/lot2-3/preuves/emulateur` | Parcours UI complet avec **PCM synthétique injecté**, nouvelle passe, deux peaux, centre, correction des deux peaux, nouvelle mesure, fin sur la même fiche et relance normale. Arrière-plan/reprise et conservation des autres kits/fûts vérifiés. [Journal](preuves/emulateur.log). |
| `python3 tools/verify_lot23_permissions.py --adb "$ANDROID_HOME/platform-tools/adb" --output docs/lot2-3/preuves/permissions` | **Émulateur, chemin micro normal** : refus puis accord, arrêt effectif en arrière-plan (`appops` sans `running`), reprise explicite, annulation puis confirmation d’abandon ; snapshot identique. Aucun essai acoustique. [Journal](preuves/permissions.log). |
| Helpers `/private/tmp/lot23-schema-ui.py` puis `/private/tmp/lot23-schema-finish.py`, ADB ciblé `emulator-5554` | Schéma floor 16″ à huit cibles accessibles, texte 200 %, commandes accessibles en défilement ; taille restaurée à 1,0 et abandon sans écriture. [Journal](preuves/schema.log). |
| `apksigner verify --print-certs` sur l’APK final et une copie en lecture du 1.1A installé sur le Pixel | **Certificats SHA-256 identiques** : `6b8fae72dbd4481071bde7fbf160eb67c811e8de1d7b79a59cd585cf08f15c42`. |
| `adb -s PHONE_SERIAL install -r …`, puis ouverture normale de MainActivity | **Success** sur Pixel 9 Pro XL / Android 17 / API 37 ; snapshot des kits strictement identique avant/après ; démarrage à froid OK. [Relevé](preuves/installation-pixel.log). |
| `git diff --check` | Réussi. |

Les sockets Gradle/ADB et les écritures Git ont nécessité les escalades du bac à sable. Un premier build avait relevé des smart casts Kotlin entre modules ; corrigés avant les builds réussis. Les premières tentatives du helper UI cherchaient les boutons sous le défilement sans défiler ; le helper a été corrigé. Après retour de police à 100 %, un Back a été envoyé avant la fin du changement de configuration ; la continuation attend l’activité puis vérifie l’abandon et le snapshot. Ces tentatives ne sont pas revendiquées comme réussies ; les journaux finaux et la continuation attestent les résultats décrits.

Le test JVM injecté complet utilise une source PcmSource avec décroissances synthétiques à 8 kHz, les mêmes contrôleurs et le même analyseur que le micro : floor 18″ / trois vis hors catalogue, nouvelle passe, deux peaux, centre à **42 Hz**, correction, centre à **120,00072 Hz** pour une cible inchangée à **65,40639 Hz**, puis persistance et retour au même ID. La fréquence peut donc être confirmée loin de la cible. Le parcours Android injecté utilise des frappes espacées d’environ une seconde et affiche explicitement « PCM injecté · microphone désactivé ». Il est accessible uniquement par extra d’intent explicite dans une app débogable ; le lancement normal utilise toujours le micro et n’enregistre pas ce choix.

Les tests couvrent les séries courtes/longues/incohérentes, rejets, doublons, changement de vis pendant une frappe, discontinuité, toutes les erreurs de capture et reprise, retour synchrone de refus, référence exacte hors sélecteur, cible différente de référence (exemple −49 et +151 cents), deux fins, échec/réessai, correction, abandon, configuration incompatible et schémas 3 à 12 vis. Les tests antérieurs de silence, bruit, saturation, modes, octave, décroissance et réarmement restent passants. Cadence injectée qualifiée : environ 1 Hz avec retour au calme ; le délai de réarmement de l’analyseur reste 400 ms et ne constitue pas une promesse de cadence en acoustique réelle.

## Livraison et limites physiques

Un seul APK final : `composeApp/build/outputs/apk/debug/composeApp-debug.apk`. Empreinte dans [apk.sha256](preuves/apk.sha256). Le commit source est celui indiqué dans la réponse de livraison et par `git rev-parse HEAD` sur la branche locale. Le fichier est directement accessible sur la même machine que le Pixel ; aucun hébergement ni publication n’est nécessaire.

```sh
/private/tmp/tomtune-tools/android-sdk/platform-tools/adb install -r "/Users/camlaborde/Workspace/TomTune/TomTune/composeApp/build/outputs/apk/debug/composeApp-debug.apk"
```

Si plusieurs appareils sont présents, insérer `-s SERIAL` avant `install`. L’installation déjà effectuée était explicitement ciblée sur le Pixel ; les scénarios automatisés sur `emulator-5554` n’ont jamais modifié les kits du téléphone.

La [recette unique préparée](RECETTE-ANDROID.md) tient compte de l’instrument annoncé ensuite par le propriétaire : **caisse claire 14″ pour tester la frappe**. Cet essai local est à réaliser, timbre débrayé et peau opposée étouffée, puis abandon de la session temporaire. Il ne valide pas le cycle d’un vrai tom. Le chemin dédié caisse claire, le contrôle du kit, le gestionnaire général des références et iOS restent hors lot.

Aucune justesse, fausse validation, erreur d’octave, latence acoustique ou calibration physique n’est déclarée validée. Le profil et les seuils restent des hypothèses debug. Le cycle complet et la sélection de fréquence au centre avec deux peaux libres restent à valider sur un vrai tom ; les repères tactiles, TalkBack et le confort d’utilisation sur le Pixel restent également physiques.

## Retour utilisateur et pilote photo — révision du 24 novembre

Le propriétaire déclare que l’essai a bien fonctionné avec le parcours d’un **floor tom 16″ à huit vis**, joué sur sa **caisse claire 14″ ayant le même nombre de vis**. Ce retour valide qualitativement le fonctionnement observé du geste local ; il ne fournit ni valeurs chiffrées ni comparateur pour qualifier la justesse ou le profil d’un vrai tom. Lecture après cet essai : aucune référence ni mesure globale dans le snapshot, aucune fréquence encore visible en ouvrant l’ancienne version avant la mise à jour, aucun journal par frappe. Les mesures temporaires et le PCM ne sont pas récupérables après sortie de session ; aucun résultat chiffré n’est inventé. [Relevé](preuves/photo-pilote/donnees-essai.txt).

Le propriétaire demande une présentation commune à **tous les fûts**, avec photo, numéros au-dessus du fût pour les vis du haut et sur la peau au-dessus des vis du bas, numéro actif en couleur et guidage sous l’image. Il demande ensuite de commencer la **validation visuelle Android sur son téléphone par le tom 16″**. La clôture dépend de ce retour visuel ; aucune autorisation de publication n’est déduite de cette demande.

La révision prépare ce pilote : image exacte `floor-16-8-alpha.png`, huit ancrages inspectés sur les têtes réelles et manifest propre. Le composant de présentation est commun à tous les nombres de vis ; le chargeur résout désormais les manifests par type, diamètre et nombre de vis, sans branche spécifique au rack 12″. L’activation photo de ce pilote complète celle du rack 12″/6 déjà vérifié. **La déclinaison photo des autres variantes sera poursuivie après validation de ce pilote**, sans activer de points non vérifiés ; les combinaisons et faces non couvertes gardent leur schéma exact.

Les numéros laissent les vis visibles. Ceux des côtés inférieurs rentrent légèrement vers l’intérieur de la peau. Numéro et tête sont deux cibles tactiles de la même vis ; flèche et anneau pointent la tête réelle. Un seul élément accessible expose leur état et leur action. La consigne avec la vis active est sous le fût. La capture, les seuils, les cibles et la persistance ne changent pas.

Vérifications de la révision :

- Suite JVM complète : [journal final](preuves/photo-pilote/tests-jvm.log). Nouveau test du placement et des deux cibles, sur le pilote et les schémas 3 à 12 vis à différentes échelles ; tests existants conservés.
- `./gradlew :composeApp:assembleDebug --console=plain` : **réussi**, [journal](preuves/photo-pilote/build-debug.log).
- `python3 tools/check_lot23_assets.py --apk …` : **réussi**, 28 PNG inchangés, deux cartes de guidage vérifiées et 127 chaînes dans les quatre langues, [journal](preuves/photo-pilote/controle-assets.log).
- `python3 tools/verify_lot23_photo.py --adb "$ANDROID_HOME/platform-tools/adb" --output docs/lot2-3/preuves/photo-pilote` : **réussi sur émulateur avec PCM injecté**. Huit vis accessibles uniques, sélection de la vis 1 puis 4, une confirmation 4→5, texte 200 % et défilement ; police restaurée et snapshot identique après abandon. [Journal](preuves/photo-pilote/emulateur.log), [vis supérieure](preuves/photo-pilote/floor16-vis1.png), [vis inférieure](preuves/photo-pilote/floor16-vis4.png).
- Les premières assertions du helper cherchaient `selected` au lieu de `checked` dans l’export Android et le texte de dernière confirmation sous le défilement ; elles ont été corrigées pour lire l’état accessible exact. Un test intermédiaire mélangeait rayon tactile en dp et image mise à l’échelle en pixels ; rayon et retrait sont maintenant transformés ensemble. Le test de géométrie corrigé et la suite finale sont passants.
- APK pilote installé avec `-r` sur Pixel, certificat identique et snapshot strictement identique avant/après. [Installation](preuves/photo-pilote/installation-pixel.log). Le nouveau SHA-256 remplace celui de la première livraison dans `preuves/apk.sha256`. Le chemin et la commande d’installation restent les mêmes.

**État : validation visuelle du propriétaire en attente sur son Android.** Ce contrôle du pilote n’est pas une nouvelle recette acoustique ni une validation de la résonance ou du centre d’un vrai tom. Aucun push ni PR.

## Correction près d’une vis — 25 novembre 2026

Le retour utilisateur suivant signale des lectures autour de 350–700 Hz et des refrappes fréquentes sur caisse claire 14″. La correction et la validation ciblée sont décrites dans [MESURE-VIS.md](MESURE-VIS.md), qui remplace les anciennes consignes d’avancement automatique et de recette. Les deux peaux avancent désormais uniquement avec « Suivant ». Le nouvel essai physique de dix coups n’a pas encore été observé ; aucun résultat injecté ou d’émulateur n’est présenté comme acoustique.

## Résultat physique du 25 novembre 2026

L’[essai physique sur la caisse claire 14″](ESSAI-PHYSIQUE-2026-11-25.md) a été réalisé avec l’APK final. **La mesure locale reste instable** : pas de confirmation dans les dix petits coups ni dans la série plus franche. La séquence de dix détections compatible avec la cadence donne huit estimations vers 491/699/801 Hz et deux rejets ambigus. Le second compte physique est inconnu (« plus de cinq ») ; sa fenêtre contient neuf détections, cinq estimations et quatre rejets, sans stabilité. Aucun avancement sans appui ; session abandonnée, kits inchangés. Pas de vrai tom disponible. Le rapport distingue fenêtres brutes, attribution par cadence, frappes déclarées et limites du comptage ; il remplace l’état antérieur « essai physique en attente », sans transformer les validations injectées en validation acoustique.

### Série complémentaire et sensibilité perçue à l’intensité

À la demande du propriétaire, une nouvelle série a été faite avec le même APK et la vis 1/8 comme support. Le groupe régulier contient **11 détections, 9 estimations et 2 rejets ambigus** ; un coup supplémentaire est déclaré possible. Confirmation **490,7105 Hz à la 9e détection**, puis affinage **490,7133 Hz à la 10e**. La cadence observée est d’environ 3,3 s. Les premières lectures alternent encore vers 491/699/800 Hz : cette stabilité ponctuelle ne valide pas la justesse du mode ni la fiabilité générale. Des événements ultérieurs non attribués aux frappes relancent une série provisoire à 384,5 Hz, avec la confirmation 490,7 Hz conservée dessous et « Suivant » désactivé.

Le propriétaire signale de grosses variations de fréquence lorsqu’il varie un peu l’intensité de frappe. **Cette sensibilité perçue est explicitement ajoutée comme priorité de diagnostic**, sans conclure à un lien causal mesuré. Le [rapport physique](ESSAI-PHYSIQUE-2026-11-25.md) donne les valeurs, fenêtres brutes et limites d’attribution. Session abandonnée, kits inchangés, aucun nouveau code ni APK.

## Complément documentaire — 27 novembre 2026

Ajout à l’identique du rapport fourni par le propriétaire sous [MESURE-MODALE.md](MESURE-MODALE.md), avec renvois depuis SPEC.md et le brief du lot. Base locale effective : `codex/lot2-3-android` à `b1ca438`, arbre propre avant l’ajout. Le complément sépare le prochain diagnostic de mesure locale et l’évolution ultérieure des conseils par passes. Le prompt embarqué n’a pas été exécuté. Aucun changement du code, aucun nouvel APK et aucun push.

Vérifications documentaires : `git status --short`, `git branch --show-current`, `git log -5 --oneline` pour la base ; `cmp` pour la copie du rapport ; contrôle des liens locaux des documents ajoutés ou modifiés ; `git diff --check` pour le diff. Copie identique, cibles locales présentes et diff sans erreur d’espacement. Aucun signal injecté, aucune simulation ni aucun essai physique dans cette intervention. Tests JVM et build Android non relancés pour cet ajout exclusivement documentaire. Les résultats physiques restent ceux des rapports d’essai existants ; le candidat modal reste à implémenter et à valider.

## Exécution du prompt modal — 27 novembre 2026

Sur demande explicite ultérieure du propriétaire, le prompt de la section 6 du complément a été exécuté. Le [rapport du diagnostic modal](DIAGNOSTIC-MODAL-2026-11-27.md) consigne le candidat B, la préparation par peau/tour, les règles d’abstention, les vérifications et l’identité du nouvel APK. **L’intervention prépare uniquement l’APK et la recette, selon le choix du propriétaire ; aucun nouvel essai physique ni installation sur le Pixel.** Le candidat reste en diagnostic à côté de A, qui pilote toujours le parcours produit. Les conseils par passes et fractions de tour ne sont pas implémentés. Voir la [recette à exécuter ultérieurement](RECETTE-MODALE-ANDROID.md).

## Essai physique modal — 28 novembre 2026

Le propriétaire met à disposition le Pixel et son floor tom 14″ / 8 vis. Installation du même APK source `a5eafb5`, SHA-256 et certificat vérifiés, kits préservés. Cinq frappes sont déclarées près de la vis 1, cinq près de la vis 5, puis cinq au centre avec l’autre peau toujours étouffée. Les quinze observations nettes retenues sont rejetées par B pour `COMPETING_MODES` : une trajectoire secondaire trop large suffit à rejeter la frappe entière, alors que d’autres trajectoires passent la garde. La préparation reste à `[0, 0, 0]`, sans calcul du contraste ni famille identifiée. Les deux blocs de dix coups sont donc non exécutés. Sans accordeur indépendant, aucune conclusion de justesse. Le [rapport physique](ESSAI-MODAL-FLOOR14-2026-11-28.md) distingue quinze observations rapprochées des déclarations, vingt et un autres événements non attribués et les limites de synchronisation. Abandon effectué, microphone arrêté, snapshot des kits identique octet pour octet. Aucun code Android modifié, aucun nouvel APK, aucune activation de B.

## Correctif et rejeu après l’essai — 28 novembre 2026

Départ `14d6f03724d99ed1fd7b743c45beb44699d5c276`, branche synchronisée et propre. La qualité est évaluée par trajectoire ; une prise centrale exploitable sans mode résolu est distincte d’une mauvaise capture. Le contraste utilise des bornes d’énergie, y compris une borne prudente tirée des anciennes régions spectrales enregistrées. Le moteur Kotlin partagé rejoue les décisions sur les métadonnées versionnées, sans PCM physique : cinq trajectoires du groupe bas conservées à chaque bord, dispersion de 56,45 cents à la vis 5, énergie centrale encadrée dans `[0 ; 0,68807]`, contraste garanti d’environ 1,147. Aucun groupe n’est validé. Voir les [candidats, motifs, tests et limites](CORRECTION-PREPARATION-MODALE-2026-11-28.md). 75 tests JVM, 64 tests shared Android, 2 tests app Android et build debug passants ; pas de nouvelle recette émulateur ou Pixel, ni d’APK d’essai livré. A et « Suivant » manuel sont conservés ; les conseils par passes restent ultérieurs.

## Essai physique du correctif avec tops de préparation — 28 novembre 2026

Le [nouveau rapport](ESSAI-MODAL-CORRIGE-2026-11-28.md) clôt la session Pixel / floor tom 14″ à huit vis. Un seul APK, source propre `4cffd6f`, conserve onze captures B (3/3/5) pour quinze coups déclarés. Les six événements des bords sont hors fenêtres des tops ; les cinq du centre repris sont attribuables temporellement. La première séquence centrale non jouée est exclue. Les cellules FFT bornent l’énergie centrale, mais aucune des douze familles ne passe récurrence et contraste. B reste en diagnostic, sans blocs léger/franc ni retour vis 1 → vis 2 → vis 1. A est répétable au centre (4,82 cents sur cinq lectures), sans preuve de justesse ou d’identité modale. Micro arrêté, kits identiques, aucun changement de seuil ni de référence.

## Reprise de collecte complète — 28 novembre 2026

À la demande du propriétaire, les séries de bord insuffisantes sont reprises, puis le centre dans le même contexte. Le [rapport de reprise](REPRISE-MODALE-2026-11-28.md) établit quinze coups confirmés sans incident, quinze détections uniques attribuables aux tops et quinze captures B conservées. Tops individuels à six secondes, même APK `4cffd6f`, aucun changement audio. Les onze groupes finaux restent indéterminés : le groupe 364,68–367,62 Hz passe le contraste mais n’est résolu que sur deux captures à la vis 5 ; le groupe bas reste ambigu et son contraste insuffisamment borné. Aucun bloc léger/franc ni validation B. Micro arrêté, kits strictement identiques. La recette impose désormais de reprendre les séries non recevables avant de conclure, avec disponibilité explicite à chaque position.
