# Essai physique du correctif modal — 28 novembre 2026

**Reprise ultérieure :** les [quinze prises à six secondes](REPRISE-MODALE-2026-11-28.md) sont confirmées et attribuables. Ce nouveau jeu corrige la collecte incomplète ci-dessous ; l’identification B demeure indéterminée.

**La préparation reste indéterminée.** Sur quinze coups confirmés par le propriétaire, le détecteur commun A/B émet onze événements pendant les blocs : trois près de chaque bord et cinq au centre. B conserve ces onze captures pour la préparation ; le rejet global dû à un pic secondaire large ne bloque plus toutes les observations. Cela ne valide ni une famille acoustique ni B dans le produit.

Les six événements des bords sont **hors des fenêtres temporelles préétablies** autour des tops. Ils restent des observations exploratoires, sans attribution certaine à six coups particuliers. Le centre repris après disponibilité explicite fournit cinq événements attribuables temporellement. Aucune famille ne passe l’identification, même en conservant les événements des bords : les blocs léger/franc et le retour vis 1 → vis 2 → vis 1 ne sont pas exécutés.

## Source, installation et montage

Le correctif partait effectivement de `14d6f03724d99ed1fd7b743c45beb44699d5c276`. Son [rejeu et ses contrôles injectés](CORRECTION-PREPARATION-MODALE-2026-11-28.md) sont au commit `92669abf4685545be58b2df07376c035ffe632c8`, départ effectif de cette reprise physique. L’instrumentation des cinq tops de préparation est décrite dans la [préparation synchronisée](PREPARATION-ESSAI-SYNCHRONISE-2026-11-28.md).

Un seul APK debug a été installé pour cette session, après compilation depuis le commit propre **`4cffd6f378806f649beb50a43fc33495a453fd1c`**, `worktreeDirty=false`. SHA-256 :

```text
69a9027b42771283e81f9327b80caba23feb5a1d097971d308d87d4172db90dc
```

Le `base.apk` relu sur le Pixel a le même SHA-256 ; certificat compatible et kits identiques après mise à jour. [Identité et contrôles](preuves/essai-modal-corrige-2026-11-28/apk-identity.json), [build final](preuves/preparation-synchronisee-2026-11-28/build-final.log). Aucun nouveau build ou ajustement audio pendant les frappes. Les modifications ultérieures concernent les rapports et leur analyse Python, pas cet APK.

Pixel 9 Pro XL, Android 17 / API 37 ; même floor tom **14″ / huit vis**. Le propriétaire confirme le téléphone fixé comme au précédent essai, l’autre peau étouffée et, pour la reprise centrale, cinq coups sans incident. Le montage précédent plaçait le téléphone sur pied à environ 10 cm, frappe à environ 2,5 cm du cercle aux bords. Les positions sont vis 1, vis 5 opposée, centre ; la peau de frappe et le tour restent les mêmes. La frappe centrale avec l’autre peau étouffée n’est pas une mesure globale des deux peaux libres. Aucun comparateur indépendant n’a été fourni ; la précédente déclaration était « non ».

Source **microphone mono 48 kHz**, aucune injection sur le Pixel. Le PCM reste en mémoire. Les preuves versionnées sont uniquement des métadonnées, déclarations et états XML ; aucune forme d’onde enregistrée ni possibilité de rejouer ce PCM physique.

## Déclarations et synchronisation

Chaque commande prévoit cinq secondes de préparation, cinq écrans « Frappez » espacés de trois secondes, puis cinq secondes de fin. Les horodatages sont les marqueurs natifs des frames rendues, sans mesure optique de l’écran. La fenêtre d’attribution reste **[−0,15 ; +1,20] s**, calculée depuis l’origine AudioRecord et la frame du début d’impact, pas depuis l’arrivée du résultat d’analyse. Elle n’est pas élargie après observation des résultats.

| Position | Génération valide | Coups déclarés | Tops rendus | Détections pendant le bloc | Détections dans les fenêtres | Captures conservées par B |
|---|---:|---:|---:|---:|---:|---:|
| Vis 1 | 6 | 5 | 5 | 3 | 0 | 3 |
| Vis 5 | 15 | 5 | 5 | 3 | 0 | 3 |
| Centre repris | 27 | 5 | 5 | 5 | 5 | 5 |

Le propriétaire confirme « 5 coups, un par top, sans incident » à la vis 1 et « 5 tops vus et 5 coups joués » à la vis 5. Ces déclarations sont conservées malgré le décalage des traces. Les intervalles des tops valides sont compris entre **2,978 et 3,015 s**.

La **première séquence centrale, génération 21, est invalidée** : le propriétaire n’a pas vu le départ et n’a joué aucun coup. Aucun événement détecté ni capture centrale ajoutée pendant cette tentative. Elle ne démontre donc ni un centre acoustiquement inexploitable ni un mode absent. Après clarification « seulement la série au centre », les deux bords restent déclarés valides. La reprise n’est lancée qu’après « prêt pour centre » ; ses cinq coups sont ensuite confirmés sans incident, autre peau étouffée. L’analyse filtre explicitement les générations valides pour éviter de mélanger les deux tentatives.

### Événements aux bords et déclenchement

Les trois débuts d’impact à la vis 1 se trouvent à **+2,394 ; +2,119 ; +2,028 s** respectivement des tops 1, 3, 4. À la vis 5 : **+2,014 ; +1,613 ; +1,311 s** des tops 1, 3, 5. Ces repères décrivent les décalages ; ils n’attribuent pas les événements à ces coups. Les offsets à **tous** les tops sont dans [results.json](preuves/essai-modal-corrige-2026-11-28/results.json). La remise au worker du début d’impact est environ **12 à 26 ms** après son temps audio aux bords : un retard de résultat de deux secondes ne suffit pas à expliquer ces offsets.

Dans les fenêtres des premiers tops aux bords, les hops tracés restent sous le seuil absolu (RMS maximal environ **0,00095 / 0,00106**). Sur les tops suivants, ils sont surtout en **`await_quiet`**, malgré des RMS jusqu’à **0,218** vis 1 et **0,0723** vis 5. Le réarmement exige le retour au calme existant (RMS <0,010), sans modification. Ce sont les états tracés de l’analyseur, pas une preuve du moment exact de chaque frappe ou d’une cause matérielle. Les hops ne constituent pas un enregistrement audio continu. La cause de l’écart entre déclaration, tops et déclenchements reste à établir ; aucun diagnostic de geste de l’opérateur n’en est déduit.

Au centre repris, les cinq débuts d’impact sont à **+0,703 ; +0,713 ; +0,777 ; +0,800 ; +0,736 s** des cinq tops. Le parseur conserve également **seize autres événements** hors des blocs valides (quinze en génération 3 et un en génération 12), sans les appeler des coups de test ni les intégrer aux quinze coups déclarés.

## Candidats et verdict acoustique

Les onze captures des blocs valides sont exploitables pour B. `PREPARATION` signifie ici **observation conservée sans lecture B**, pas rejet audio ni confirmation de mode. Les trajectoires larges/proches concernées restent rejetées individuellement, avec fréquence et motif ; d’autres trajectoires de la même frappe sont conservées. Les trajectoires et motifs par événement sont disponibles dans [results.json](preuves/essai-modal-corrige-2026-11-28/results.json) et le [journal brut](preuves/essai-modal-corrige-2026-11-28/metadata.log).

Verdict par position :

- **Vis 1 :** trois captures exploitables, mais aucune trajectoire conservée du groupe 124,07–124,40 Hz. Les autres groupes ne suffisent pas à une identification commune.
- **Vis 5 :** trois captures exploitables ; deux trajectoires du groupe 124,07–124,40 Hz, dispersion **4,51 cents**, donc récurrence insuffisante. Aucune séparation artificielle autour des anciens groupes 124,5 et 128,3 Hz : les valeurs présentes sont évaluées telles quelles ; le groupe ancien n’est pas un résultat attendu.
- **Centre :** cinq captures exploitables ; aucune trajectoire résolue du groupe bas. État **`unresolved_with_energy_enclosure`**, et non `capture_unusable_or_insufficient`. L’énergie relative dans la bande **109,00–139,82 Hz** est encadrée dans **[0,180395 ; 0,607296]** par les cellules FFT. Cette bande contient aussi l’énergie voisine vers 114 Hz : elle ne mesure pas isolément une résonance à 124 Hz. Le contraste borné du groupe bas vaut **[1,3223 ; 4,4515]** ; il ne garantit pas le minimum 1,5, et le bord 1 manque de trajectoire correspondante. Le contraste calculé avec les énergies disponibles ne remplace pas la récurrence aux deux bords.

Douze groupes sont examinés lors du dernier diagnostic. Le tableau indique le nombre de trajectoires correspondantes par position, **pas** le nombre de captures exploitables (3 / 3 / 5). Les raisons exactes et les valeurs non arrondies sont versionnées dans les JSON.

| Groupe Hz | Vis 1 / vis 5 / centre | Contraste borné | Motifs d’abstention |
|---|---:|---:|---|
| 124,07–124,40 | 0 / 2 / 0 | 1,3223–4,4515 | Récurrence insuffisante aux deux bords ; preuve du contraste insuffisante |
| 172,42–174,18 | 1 / 2 / 1 | 0,3189–0,5682 | Récurrence insuffisante ; contraste non prédominant au bord |
| 189,83–193,47 | 1 / 2 / 3 | 0,1815–0,2762 | Idem ; candidat non résolu vis 1 |
| 217,66–221,24 | 2 / 2 / 2 | 0,0165–0,0218 | Récurrence et contraste ; dispersion vis 5 |
| 239,57–246,02 | 1 / 2 / 4 | 0,4944–0,6060 | Récurrence et contraste ; candidats non résolus aux deux bords |
| 262,73–266,17 | 1 / 2 / 0 | 0,0714–0,2823 | Récurrence et contraste ; candidat non résolu vis 5 |
| 291,39 | 0 / 1 / 0 | 0,1468–0,1688 | Récurrence et contraste |
| 312,91 | 0 / 1 / 0 | 0,0702–0,1128 | Récurrence et contraste |
| 365,60–384,23 | 3 / 2 / 5 | 0,0224–0,0229 | Récurrence vis 5 ; dispersion vis 5 de 86,06 cents ; contraste |
| 414,72–426,82 | 2 / 1 / 1 | 0,2105–0,2167 | Récurrence et contraste |
| 484,14–485,23 | 2 / 0 / 2 | 0,5015–0,6043 | Récurrence et contraste |
| 556,81–569,34 | 2 / 1 / 3 | 0,2099–0,2182 | Récurrence et contraste |

Le verdict final natif est **`decision=indeterminate familyHz=null candidates=12`**. Ni cible musicale, ni premier pic, ni fréquence 126 Hz n’arbitre ce verdict.

A accepte une lecture pendant chacun des deux blocs de bord, et rejette les quatre autres événements (`Noise` à la vis 1, `AmbiguousModes` à la vis 5). Ces événements restent hors fenêtres. Au centre, A lit **114,059–114,377 Hz**, dispersion **4,82 cents**, première confirmation au troisième coup déclaré. C’est une répétabilité de A au centre dans cette préparation ; elle ne prouve pas un mode pertinent près des vis, ni la justesse acoustique, ni le succès du critère des blocs léger/franc. B ne publie aucune lecture ni confirmation pendant la préparation.

## Vérifications et clôture

Les contrôles du correctif et du build préparatoire sont dans les rapports liés : suites JVM/shared Android/app Android, build debug, placeholders FR/EN/ES/DE, et cinq tops sur **PCM injecté émulateur**. Ils sont distincts du présent essai **physique**. Pas de nouveau test PCM injecté ni de relance Gradle pendant les frappes ; aucune source Android modifiée après le build installé.

L’analyse des métadonnées a été rejouée avec les deux helpers Python, sans PCM. Le contrôle synthétique du parseur vérifie notamment l’exclusion d’une tentative centrale invalidée et la distinction entre observation de préparation, lecture et abstention. Les assertions sur les preuves vérifient 5/5/5 tops, 3/3/5 détections, 0/0/5 attributions temporelles, onze captures conservées, zéro rejet de capture sur ces blocs et les douze candidats finaux. [Journal de vérification](preuves/essai-modal-corrige-2026-11-28/verification.log). Les bornes actuelles, déclenchement, bande et stabilité sont conservés.

Aucun `ACQ Gap` ni `ACQ QueueOverflow` dans le journal ; maxima instrumentés **274,00 ms de file / 274,33 ms de traitement**, sans garantie sur des pertes internes au matériel. Abandon explicite depuis l’interface, retour à la fiche du tom. `RECORD_AUDIO` sans `running`, kits **identiques octet pour octet** depuis avant installation ; référence et mesure globale toujours non définies. [Clôture](preuves/essai-modal-corrige-2026-11-28/closing.json), [appops](preuves/essai-modal-corrige-2026-11-28/appops-after.txt), [état final](preuves/essai-modal-corrige-2026-11-28/apres-abandon.xml).

A reste dans le parcours produit ; aucun appui sur « Suivant », aucune référence écrite, aucun conseil de serrage par passes. B reste en diagnostic. Les critères « confirmation au plus tard au cinquième coup de chaque bloc léger/franc », maintien de famille et absence de confirmation concurrente restent **non évalués**, faute d’identification préalable. Aucun merge dans `main`.

**Avant un autre essai :** expliquer le décalage et le réarmement aux bords à partir des marqueurs et hops existants, puis rendre le départ de chaque position explicitement actionnable sur le téléphone. Les preuves manquantes sont des observations de bord attribuables et récurrentes sur une même famille ainsi qu’un contraste suffisamment discriminant ; répéter le centre seul n’y remédierait pas. Aucun nouvel essai demandé ici.

Commandes réellement exécutées (identifiant du téléphone non publié) :

```sh
adb -s PIXEL install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
adb -s PIXEL shell am start -W -n com.tomtune.app/.MainActivity --ez tomtune.modalDiagnostic true
# DEBUG_LUG sequence prep_edge1 / prep_edge2 / prep_center
# DEBUG_LUG modal measure ; pause entre blocs ; abandon dans l’interface
# SHA-256 du base.apk installé ; run-as kits avant/après ; cmd appops get RECORD_AUDIO
python3 tools/summarize_modal_session.py docs/lot2-3/preuves/essai-modal-corrige-2026-11-28/metadata.log --operator docs/lot2-3/preuves/essai-modal-corrige-2026-11-28/operator.json
python3 tools/analyze_synchronized_preparation.py docs/lot2-3/preuves/essai-modal-corrige-2026-11-28/metadata.log docs/lot2-3/preuves/essai-modal-corrige-2026-11-28/operator.json
python3 tools/check_modal_metadata.py
python3 docs/lot2-3/preuves/essai-modal-corrige-2026-11-28/verify-results.py
# py_compile des helpers ; assertions sur les résultats ; liens locaux ; git diff --check
```
