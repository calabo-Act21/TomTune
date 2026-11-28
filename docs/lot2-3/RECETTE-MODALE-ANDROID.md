# Recette locale modale — Pixel, à exécuter ultérieurement

**Dernière reprise physique :** voir la [collecte complète à six secondes](REPRISE-MODALE-2026-11-28.md) : quinze coups confirmés, détectés et attribuables, cinq captures exploitables par position ; aucune famille B identifiée. Elle remplace les séries incomplètes comme base du dernier verdict, sans effacer leurs preuves.

**Exécution du 28 novembre 2026 :** voir l’[essai physique](ESSAI-MODAL-FLOOR14-2026-11-28.md). La préparation a été testée aux deux bords et au centre ; aucune famille B n’a été identifiée. Les étapes comparatives suivantes n’ont pas été exécutées. La recette ci-dessous reste le protocole de référence pour un prochain candidat ; elle n’est pas une validation acquise.

**Préparée uniquement. Aucun essai physique exécuté dans l’intervention du 27 novembre 2026.** Le propriétaire a demandé l’APK et cette recette. Un seul APK pour toute la future session ; aucune modification de paramètres entre les blocs. [Rapport et hypothèses figées](DIAGNOSTIC-MODAL-2026-11-27.md), [identité de l’APK](preuves/mesure-modale/livraison.json).

## Installation et entrée debug

Sur la machine disposant du clone et du Pixel, remplacer `PIXEL` par le numéro ADB du téléphone. Installer en mise à jour, sans effacer les données :

```sh
adb -s PIXEL install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
adb -s PIXEL shell am force-stop com.tomtune.app
adb -s PIXEL shell am start -W -n com.tomtune.app/.MainActivity --ez tomtune.modalDiagnostic true
```

Vérifier le SHA-256 du `base.apk` installé, le `assets/build-info.properties` et la compatibilité du certificat indiqués dans la livraison. **Ne pas ajouter `tomtune.injectedPcm` pour cet essai.** Le journal doit indiquer `input=microphone`. Ouvrir le vrai floor tom 14″ / 8 vis, peau de frappe, même vis. Ne pas modifier un kit, une référence ou le réglage des tirants pendant les blocs. Relever le snapshot avant/après ; abandonner le parcours à la fin.

## Préparation séparée des blocs

Fixer et documenter téléphone sur pied, distance/orientation, baguette, point à environ 2,5 cm du cercle, étouffement fixe de la peau opposée et bruit ambiant. Garder ce montage pendant la préparation au centre : **ce centre avec peau opposée étouffée n’est pas la mesure globale du fût**.

Dans le panneau défilant « Diagnostic modal A/B » :

1. « Préparer · bord position 1 » : cinq petites frappes comparables près de la première vis, avec tops visuels et environ six secondes entre les coups pour ce floor tom. Le mode natif `sequence` de l’APK `4cffd6f` reste fixé à trois secondes : les six secondes de la reprise ont été commandées par tops individuels, sans changement du détecteur. Le compteur compte des impacts exploitables, pas les coups physiques ; noter séparément ceux réellement joués.
2. « Préparer · bord position 2 » : même série à une autre position près du bord. Garder la distance du geste au cercle et la géométrie micro documentées. Il est possible de sélectionner une autre vis sur le schéma ; le changement de vis garde la préparation de la peau et du tour.
3. « Préparer · centre, peau opposée étouffée » : au moins trois frappes au centre, dans le même montage.
4. Revenir sur la vis initiale, choisir « Comparer près d’une vis ». Exiger un `MODAL Family decision=locked` et noter la fréquence de famille, la couverture, le bruit, les contrastes et dispersions des positions. Si l’identification reste indéterminée, documenter l’abstention ; ne pas désigner arbitrairement 135 ou 184 Hz comme le bon mode.

Les positions de préparation conservent cinq répétitions maximum chacune. Une nouvelle préparation après une famille déjà identifiée efface cette famille ; « Recommencer la préparation » efface tout le contexte B. Un reset de bloc, au contraire, garde la famille et vide seulement les séries. Ne pas modifier les seuils ni refaire opportunément la préparation entre les deux blocs comparatifs.

### Recevabilité des prises et reprises demandées par le propriétaire

Attendre un « prêt » explicite **avant chaque série**, y compris au centre. Annoncer la position, le nombre de coups et la cadence ; mettre la capture en pause après chaque bloc et confirmer les coups réellement joués et les incidents. Un top rendu ne prouve pas un coup.

Une série incomplète, interrompue, non jouée, à détections multiples ou mal attribuée doit être documentée puis **recommencée jusqu’à obtenir des prises recevables**, en corrigeant d’abord la cause observable (départ manqué, retour au calme, cadence, bruit ou montage). Garder ses preuves et l’exclure explicitement du jeu retenu ; ne pas élargir les fenêtres d’attribution a posteriori. Pour cette préparation, rechercher cinq coups confirmés et cinq détections uniques attribuables avec captures exploitables à chaque position. Les seuils audio restent figés ; toute modification du protocole doit être déclarée. Si le même défaut persiste, diagnostiquer sa cause avant de demander davantage de frappes.

Cette règle concerne la qualité de la collecte. Des captures recevables peuvent laisser les trajectoires candidates ambiguës, la récurrence insuffisante ou le contraste indéterminé. Consigner alors l’abstention et ce qui manque ; ne pas répéter opportunément jusqu’au verrouillage d’une famille. La [reprise du 28 novembre](REPRISE-MODALE-2026-11-28.md) atteint la recevabilité des quinze prises, mais pas l’identification B.

## Deux blocs, mêmes tops sur le Pixel

Aucun appui sur « Suivant » durant les blocs. A pilote toujours ce bouton ; B reste un observateur. Les tops apparaissent sur **le téléphone** : cinq secondes de silence, dix tops environ toutes les trois secondes, puis cinq secondes après le dernier. Un coup par top. Les horodatages de frame du rendu et du PCM partagent l’horloge monotone Android ; ils ne mesurent pas optiquement l’apparition du top.

Commande interactive préparée, **non lancée sur le Pixel** :

```sh
python3 tools/capture_modal_session.py --adb CHEMIN_ADB --serial PIXEL --output DOSSIER_METADATA
```

Le script demande un départ explicite pour les dix coups légers, puis pour les dix un peu plus francs, avec reset vérifiable de la série entre les blocs. Il ne déclenche pas de capture sonore sur disque et ne change aucune référence. Déclarer les rangs réellement joués, les coups supplémentaires, omis, tardifs ou incertains et toute modification de montage. Des tops seuls ne prouvent pas dix coups.

```sh
python3 tools/summarize_modal_session.py DOSSIER_METADATA/metadata.log --operator DOSSIER_METADATA/operator.json > DOSSIER_METADATA/rapport-ab.json
```

Contrôler `input=microphone`, `CLOCK`, une capture active et les générations des resets. Le résumé utilise une fenêtre temporelle déclarée de −0,15 à +1,20 s autour du top rendu. Toute attribution reste à confronter aux observations ; les événements hors fenêtre, les multi-détections et les créneaux déclarés sans détection restent séparés. L’absence de `CLOCK` interdit l’attribution au rang physique. Une interruption invalide le bloc : la reprise exige un départ explicite.

## Critères et suite conditionnelle

Pour chaque bloc : nombre de coups établis/incertains, détections, lectures A/B, motifs de rejet, première stabilité au plus tard au cinquième coup réellement attribué, dispersion en cents, temps de réponse et éventuelles confirmations d’un concurrent. B utilise le même détecteur que A ; toute différence vient de la sélection et de la série, tandis que les métadonnées RMS/armement expliquent les non-détections communes. Vérifier aussi délais de file/traitement, `Gap` et `QueueOverflow` pour exclure une perturbation visible de l’acquisition par la comparaison.

Si les deux blocs passent avec la même famille, sans toucher à la clé, sélectionner manuellement **vis 1 → vis 2 → vis 1** dans cette session. Refaire une série par vis et comparer le retour de la vis 1 à sa dispersion initiale. Ne pas utiliser « Suivant » pour sélectionner les vis du diagnostic. Une petite correction repérée à la clé est facultative et demande l’accord explicite du propriétaire au moment de l’essai ; noter le geste et vérifier le même mode avant/après, puis revenir au réglage initial.

Avec un accordeur de batterie indépendant, documenter son geste, sa méthode et ses Hz, puis les écarts en cents. Sans comparateur, conclure uniquement sur répétabilité, réponse aux variations et abstentions : la justesse et l’identité `(1,1)` restent ouvertes. Si les indices ne suffisent pas, arrêter l’essai avec un bilan indéterminé et envisager une référence indépendante. L’activation produit de B et les conseils par passes attendent cette décision.
