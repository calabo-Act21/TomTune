# Essai modal du floor tom 14″ / 8 vis — 28 novembre 2026

**Essai ultérieur avec le correctif :** voir le [nouveau rapport physique synchronisé](ESSAI-MODAL-CORRIGE-2026-11-28.md). Les résultats ci-dessous restent ceux du premier APK.

**Suite logicielle :** la [correction et le rejeu des décisions sur ces métadonnées](CORRECTION-PREPARATION-MODALE-2026-11-28.md) sont documentés séparément. Ce rapport conserve les résultats de l’APK physique original, sans les remplacer par ceux du rejeu.

**Le candidat B échoue dès la préparation : aucune famille identifiée.** Le propriétaire déclare cinq frappes près de la vis 1, cinq près de la vis 5 opposée, puis cinq au centre, avec la peau opposée toujours étouffée. Les quinze observations nettes retenues dans ces intervalles sont toutes rejetées par B avec `COMPETING_MODES`. La commande d’identification constate **`counts=[0, 0, 0]`** : le calcul du contraste bord/centre n’est jamais atteint.

La règle de rejet sur la largeur d’un pic est appliquée à **toute la frappe** dès qu’une trajectoire dépasse 18 Hz de largeur à mi-puissance. Une telle trajectoire est présente dans chacun des quinze événements, alors que d’autres trajectoires passent cette garde. Cela fournit une cause suffisante aux quinze rejets ; d’autres règles d’ambiguïté peuvent aussi intervenir. Ces résultats n’établissent pas quelle famille acoustique est pertinente près d’une vis.

**Décision : B reste en diagnostic.** Les deux blocs comparatifs de dix coups et le retour vis 1 → vis 2 → vis 1 ne sont pas lancés, faute de famille préparée. Pas de changement de seuil, pas de recompilation ni de second APK pendant l’essai. Session abandonnée, microphone arrêté et fichier des kits strictement identique avant/après.

## Montage, APK et données

- Floor tom **14″ / 8 vis**, peau de frappe. Le kit actif contient déjà cette configuration ; aucun changement du kit pendant la préparation. Le propriétaire confirme une peau opposée étouffée de façon fixe, téléphone sur pied à environ **10 cm**, point de frappe à environ **2,5 cm du cercle**. La méthode matérielle exacte d’étouffement n’a pas été redécrite ce jour. Même montage conservé au centre ; ce geste **ne mesure pas la hauteur globale du fût avec les deux peaux libres**.
- Pixel 9 Pro XL, Android 17 / API 37. Installation en mise à jour de l’APK préparé le 27 novembre, puis contrôle du `base.apk` installé et de son identité embarquée. Source `a5eafb520a52f2892c9759334bd01e019c355599`, `worktreeDirty=false`, SHA-256 **`3d3f89152e1c5242ec4a00e60b9f34cd9dbc1aec4cfa6a35b621136c902d298c`**. Certificat identique à l’APK auparavant installé. Aucun rebuild.
- Lancement avec `tomtune.modalDiagnostic=true`, sans extra d’injection. Journal **`input=microphone`**, PCM mono **48 kHz**, une capture. Le PCM est traité en mémoire ; seuls des journaux, JSON et états XML sont conservés. Les copies temporaires d’APK et de kits utilisées pour la comparaison restent hors dépôt.
- **Aucun accordeur indépendant**, confirmé par le propriétaire : le test porte sur le fonctionnement de la préparation, la répétabilité observée et les abstentions. La justesse et l’identité du mode `(1,1)` restent ouvertes.

[Préparation et identité](preuves/essai-modal-floor14-2026-11-28/preparation.json) · [déclarations](preuves/essai-modal-floor14-2026-11-28/operator.json) · [journal brut](preuves/essai-modal-floor14-2026-11-28/metadata.log).

## Déroulement et limites d’attribution

1. Ouverture du floor tom, peau de frappe, tour 1, vis 1/8 ; cible affichée 147,0 Hz, jamais utilisée pour choisir une trajectoire. Capture génération **3**. Activation debug `EDGE1`, puis demande de cinq petites frappes espacées d’environ trois secondes. Le propriétaire répond « 5 coups faits ».
2. Sélection **manuelle** de la vis **5**, opposée à la vis 1, sans « Suivant ». Nouvelle capture génération **6**, position `EDGE2`. Même consigne ; réponse « 5. coups faits ».
3. Position `CENTER` dans le diagnostic, même génération 6 et même montage avec peau opposée étouffée. Cinq frappes déclarées ; réponse « 5. coups faits ». Le parcours reste à l’étape locale `LUGS` : aucune entrée dans la mesure centrale produit.
4. Commande `MEASURE` pour demander l’identification : `need_preparation counts=[0, 0, 0]`, aucun `MODAL Evidence`, aucun `Family decision=locked`. Arrêt de l’essai, abandon du parcours et vérification des données.

Les coups de préparation sont joués après les consignes dans le chat, **sans tops synchronisés**. Le manifeste désigne les cinq observations nettes de chaque intervalle : génération 3 / strikes **22–26**, génération 6 / strikes **1–5**, puis **6–10**. Leur nombre et leur succession concordent avec les déclarations du propriétaire ; ce rapprochement n’est pas une observation indépendante de l’instant de chaque frappe. Les intervalles entre détections retenues sont d’environ 3,3 à 6,9 s. Aucun coup supplémentaire ou incident n’est signalé dans les réponses ; leur absence n’est pas vérifiée par un autre capteur.

La capture contient **36 détections natives A** au total, dont **21 autres événements non attribués** avant les observations retenues, avec sorties B `LOW_SIGNAL`. Ils ne sont ni assimilés aux quinze coups déclarés, ni classés arbitrairement comme frappes supplémentaires ou fausses détections. Un bref redémarrage du collecteur de métadonnées a eu lieu avant ces observations nettes, pendant que la capture génération 3 continuait ; les commandes du helper ont été isolées de son entrée standard. Le journal brut est conservé. Aucun taux de détection physique de 100 % ni compte précis de coups manqués n’est revendiqué.

## Résultats des observations retenues

| Préparation | Coups déclarés / observations retenues | Sortie A | Confirmation A dans ce groupe | Sortie B |
|---|---:|---|---|---|
| Bord, vis 1 | 5 / 5 | 243,206 ; 126,007 ; rejet ambigu ; 125,909 ; 125,568 Hz | 125,909 Hz à la cinquième observation, après trois valeurs compatibles | 5 rejets `COMPETING_MODES`, 0 frappe retenue pour la préparation |
| Bord, vis 5 | 5 / 5 | Deux rejets ambigus, puis 129,481 ; 129,376 ; 129,123 Hz | 129,376 Hz à la cinquième observation ; dispersion des trois valeurs ≈4,80 cents | 5 rejets `COMPETING_MODES`, 0 retenue |
| Centre, autre peau étouffée | 5 / 5 | 114,452 ; rejet ambigu ; 114,241 ; 114,129 ; 114,392 Hz | 114,241 Hz à la quatrième observation, puis 114,392 Hz ; dispersion des quatre lectures ≈4,90 cents | 5 rejets `COMPETING_MODES`, 0 retenue |

A accepte donc **11 lectures et rejette 4 événements** parmi ces quinze observations. La stabilité ponctuelle ne valide pas son choix de mode : sa première lecture sur la vis 1 est à 243,206 Hz, avant les valeurs vers 126 Hz. Les confirmations A restent des brouillons informatifs ; **aucun appui sur « Suivant »**, aucune vis validée ni référence enregistrée. Le rang donné est celui des observations retenues, sans prétendre établir un rang physique synchronisé au coup près.

[Résultats détaillés avec fenêtres et trajectoires](preuves/essai-modal-floor14-2026-11-28/results.json) · [état vis 1](preuves/essai-modal-floor14-2026-11-28/apres-preparation-bord1.xml) · [état vis 5](preuves/essai-modal-floor14-2026-11-28/apres-preparation-bord2.xml) · [état après centre](preuves/essai-modal-floor14-2026-11-28/apres-preparation-centre.xml).

## Défaut expliqué par les métadonnées et le code

Dans `ModalTrajectoryExtractor`, `tracks.any { t -> t.points.any { it.widthHz > 18 } }` rend toute l’extraction `COMPETING_MODES`. `ModalDiagnostic.accept` n’ajoute une frappe à la préparation que si **l’extraction entière** n’a aucun rejet. Une trajectoire secondaire large peut donc empêcher de conserver les autres candidats d’une frappe ; la comparaison de récurrence et de contraste entre positions ne s’exécute jamais.

Exemple, génération 3 / strike 22, première observation nette retenue sur la vis 1 :

- La trajectoire tardive **126,197 → 125,973 Hz** couvre les deux dernières fenêtres, avec largeur **12,01 / 10,82 Hz**, rapport au fond spectral ≥3 990 et environ **74,4 %** de l’énergie tardive de bande. Elle passe la garde de largeur ; cela ne prouve pas son identité acoustique.
- Une trajectoire vers **553,87 Hz** ne représente qu’environ **0,53 %** de cette énergie tardive. Sa dernière largeur vaut **25,08 Hz** : elle suffit à rejeter **toute** la frappe, y compris la trajectoire précédente.
- Les quinze observations retenues contiennent chacune au moins une trajectoire large >18 Hz **et** au moins une trajectoire passant cette garde. Les paires proches, partages de pics ou embranchements peuvent ajouter d’autres causes ; le journal ne code pas séparément chacune de ces causes dans `COMPETING_MODES`.

L’analyse ci-dessus est un **relevé rétrospectif de métadonnées**, pas un rejeu PCM. Elle ne sélectionne pas une nouvelle fréquence produit et ne démontre pas que relâcher une garde rendrait le mode juste. Aucune correction n’a été appliquée pendant l’essai.

**Piste de correction suivante :** porter les critères de qualité et d’ambiguïté au niveau des trajectoires concernées, conserver les autres candidats indépendants pour la préparation, puis exiger la récurrence et le contraste sur une même famille. Garder l’abstention si les trajectoires qui peuvent réellement représenter cette famille se croisent, fusionnent ou restent indiscernables. Vérifier le cas réel « candidat clair avec concurrent secondaire large » et les contrôles injectés de croisement avant tout nouvel APK. La réussite de l’initialisation après cette correction reste à démontrer ; elle ne se déduit pas de ce rapport.

## Acquisition, clôture et décision

Aucun `ACQ Gap` ni `QueueOverflow` dans le journal. Les deux générations disposent du repère AudioRecord `CLOCK`. Pointes sur l’ensemble de la capture : **235,78 ms de file**, **235,50 ms de traitement** d’un bloc. Ces compteurs exposent les retards de la comparaison ; ils ne prouvent pas l’absence de pertes internes au matériel. Aucun top natif n’a été lancé pendant cette préparation : les traces RMS/armement autour de tops et l’attribution au cinquième coup des deux blocs restent **non testées**.

Abandon effectué depuis l’interface et retour à la fiche du même floor tom. `RECORD_AUDIO` sans état `running`, référence toujours « À définir », dernière mesure globale « À mesurer ». Le snapshot des kits est **strictement identique octet pour octet** avant installation et après abandon. [Clôture](preuves/essai-modal-floor14-2026-11-28/closing.json), [appops](preuves/essai-modal-floor14-2026-11-28/appops-after.txt), [état après abandon](preuves/essai-modal-floor14-2026-11-28/apres-abandon.xml).

Le seuil « stable avant le cinquième coup dans chaque bloc léger/franc » n’est **pas évalué** : les deux blocs n’ont pas été exécutés. Le prérequis d’identification B échoue. Aucune validation produit, aucune conclusion de justesse ni comparaison globale des deux peaux. Aucun nouveau build, aucune activation de B, aucun merge ni push. Les tests JVM/Android du build préparatoire restent ceux du rapport du 27 novembre ; ils n’ont pas été relancés pendant cet essai physique documentaire.

Commandes réalisées :

```sh
adb -s PIXEL install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
adb -s PIXEL shell am start -W -n com.tomtune.app/.MainActivity --ez tomtune.modalDiagnostic true
# lecture du base.apk installé : SHA-256, certificat et assets/build-info.properties
# logcat -v epoch TomTuneTrace:I '*:S' ; DEBUG_LUG modal edge1/edge2/center/measure
# uiautomator dump ; abandon ; run-as pour comparer les kits ; cmd appops get com.tomtune.app RECORD_AUDIO
python3 tools/analyze_modal_preparation.py docs/lot2-3/preuves/essai-modal-floor14-2026-11-28/metadata.log docs/lot2-3/preuves/essai-modal-floor14-2026-11-28/operator.json
# py_compile du helper ; vérification des comptes, liens locaux et git diff --check
```

Le helper d’analyse est partagé et reproductible ; les commandes ADB emploient l’identifiant réel en mémoire, sans le publier. Les preuves nouvelles sont exclusivement des métadonnées.
