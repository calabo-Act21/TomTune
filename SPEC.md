# TomTune — Spécification v0.7

Les parcours et la direction visuelle sont validés. Cette version fixe le périmètre de la V1 et la prochaine itération Android. Le produit continue en Kotlin Multiplatform et Compose sur la base du lot 0. Les paramètres d’analyse audio restent des hypothèses tant que les essais sur des batteries réelles ne les ont pas validés.

- [Maquette filaire cliquable](docs/maquettes/TomTune-maquettes.html) pour les interactions.
- [Parcours annoté](docs/maquettes/PARCOURS.md) pour les transitions et décisions postérieures au filaire.
- [Visuels validés et index des variantes](docs/visuels/INDEX.md) pour les images de kit et de tom.
- [Mission du lot 1 Android](docs/lot1/LOT-1.md) pour le périmètre, les valeurs initiales et la validation debug.
- [Mission du lot 0](docs/lot0/LOT-0.md) pour l’écran à construire et les essais.
- [Complément mesure modale du lot 2–3](docs/lot2-3/MESURE-MODALE.md) pour la prochaine comparaison Android près des vis et l’évolution des conseils après validation acoustique.

- [Lot 1.1 Android](docs/lot1.1/LOT-1.1.md) et [charte de départ](docs/lot1.1/CHARTE.md) pour l’accueil et la fiche fût.

## 1. Périmètre

Application mobile pour configurer une batterie, accorder ses toms, gérer ses références et contrôler l’ensemble du kit. La V1 propose l’accordage guidé des toms et la mesure globale de la caisse claire et de la grosse caisse. Les parcours visés fonctionnent hors connexion avec des kits enregistrés sur l’appareil.

Pour démarrer, je propose iOS et Android, une interface portrait et un traitement audio sur l’appareil. Le compte, la synchronisation et l’export sont hors périmètre de cette V1. L’app conserve les valeurs de mesure et la configuration. Les échantillons du microphone sont traités en mémoire puis libérés.

## 2. Parcours et critères d’acceptation

Le [prototype filaire](docs/maquettes/TomTune-maquettes.html) fixe l’enchaînement des écrans, la hiérarchie des actions et les états de référence. Les [visuels de référence](docs/visuels/INDEX.md) fixent le cadrage, le relief, les matériaux et l’ambiance. Pour chaque écran livré, vérifier le parcours sur un téléphone et signaler les écarts volontairement retenus. Les critères ci-dessous prévalent si un visuel de référence diffère, notamment pour le tabouret et les contrôles de vis.

| Parcours | Écrans de référence |
|---|---|
| Configurer un kit | Premier lancement → configuration → aperçu et nom → accueil avec le kit enregistré |
| Accorder un tom | Accueil → toucher le tom → fiche → choisir la cible → mesurer la peau de frappe → corriger et vérifier → mesurer la peau de résonance → vérifier le fût entier → revenir à la fiche |
| Gérer les références | Menu → notes de référence → choisir le fût → choisir, accepter une suggestion ou capter → confirmer |
| Contrôler le kit | Menu → mesure guidée par fût → bilan → éventuellement accorder un tom → revenir au même bilan |

### KIT — Configurer et retrouver ses kits

- **KIT-01.** Au premier lancement, proposer « Définir mon kit ». La configuration commence avec un rack tom et un floor tom. Accepter 0 à 3 rack toms et 0 à 2 floor toms. Afficher ces choix et leurs valeurs initiales selon le brief du lot 1. Demander les diamètres. Préremplir le nombre de tirants par tom et permettre de le corriger. La caisse claire et la grosse caisse font partie du kit et ont un diamètre configurable.
- **KIT-02.** Afficher un aperçu. Pour enregistrer, demander un nom non vide après retrait des espaces de bord. Si un nom est déjà utilisé, afficher une erreur près du champ. Le bouton et la validation clavier doivent fonctionner. Un enregistrement réussi ouvre le kit créé et le sélectionne. Créer un second kit, redémarrer hors ligne puis retrouver les deux et le kit actif.
- **KIT-03.** Faire de la scène interactive le contenu principal. Le sélecteur de kits est en haut, le bouton ☰ ouvre « Contrôle de l’accordage », « Notes de référence », « Modifier le kit » et « Créer un kit ». Modifier le kit actif met à jour son propre enregistrement. Annuler l’édition ne change ni ce kit ni les autres.
- **KIT-04.** Garder des identifiants stables pour les fûts conservés pendant l’édition. Je propose de conserver la référence et la dernière mesure lors d’un renommage ou changement de disposition, de les effacer si le diamètre change et d’invalider les mesures près des vis si leur nombre change. Ces transitions s’appliquent quand les mesures sont disponibles.

### VIS — Représenter le kit et repérer les vis

- **VIS-01.** Vue principale depuis la position du batteur, le tabouret hors champ. Grosse caisse centrale avec sa pédale, caisse claire au premier plan à gauche. Rack toms au-dessus de la grosse caisse du plus petit au plus grand, de gauche à droite. Les deux floor toms sont à droite, le plus petit près de la grosse caisse et le plus grand au premier plan. Les profondeurs progressent avec les diamètres dans chaque famille. Les floor toms ont des jambes chromées et des fixations adaptées à la profondeur. Utiliser les huit images du kit, choisies selon les nombres configurés. Pour zéro floor tom, afficher une vue schématique interactive au lot 1. L’image affiche des proportions typiques, les diamètres saisis restent la source de vérité des libellés et des fiches.
- **VIS-02.** Toucher un fût ouvre sa fiche. Utiliser l’éclairage, la perspective, la coque en bois bordeaux laqué à bords sombres, les cercles chromés et le relief des visuels validés. Pour l’accordage, angle presque vertical et profondeur visible sous la peau. Choisir une image complète selon le type de fût et son nombre de vis, avec tirants et coquilles intégrés. Distinguer un rack tom court à attache latérale, un floor tom profond sur pieds et une caisse claire peu profonde. La peau de frappe est affichée par défaut, puis la peau active pendant le guidage. Le lot 1 fournit une fiche de consultation. Le catalogue visuel couvre les rack toms 10″, 12″ et 13″, les floor toms 14″, 16″ et 18″, et une caisse claire 14″. L’index indique les combinaisons disponibles.
- **VIS-03.** Chaque variante d’image de fût destinée à l’accordage possède exactement le nombre de vis configuré et un repère à midi entre les deux vis du haut. Lire la position de chaque tête dans le catalogue visuel, dans le repère normalisé propre à l’image. Pour les combinaisons sans visuel exact, utiliser un schéma avec le nombre de tirants configuré ou différer le guidage si le schéma est indisponible. Afficher une flèche verticale indépendante au-dessus de la vis active. La pointe indique la tête de vis et la zone tactile utilise la même ancre. La flèche change de position avec l’avancement. Une variante avec un autre nombre de vis exige une image correspondante avant d’être utilisée pour le guidage.
- **VIS-04.** Vérifier sur téléphone le cadrage, les recouvrements, la précision des zones tactiles et le maintien de l’alignement au redimensionnement. Exposer les fûts et les vis aux services d’accessibilité. Sur l’écran principal, sélectionner les vis directement sur le fût. La rangée visible de boutons « Vis 1 », « Vis 2 », etc. appartient à l’écran de faisabilité. La scène doit rester fluide pendant la mesure micro.

### ACC — Accorder un tom

- **ACC-01.** Sur la fiche, afficher l’état d’accordage, la référence enregistrée si elle existe et la dernière mesure si disponible. Démarrer l’accordage avec la référence existante, ou une note suggérée selon le type et le diamètre du tom. Les suggestions doivent aussi respecter la progression grave/aigu du kit. Autoriser un changement de cible pour cette session.
- **ACC-02.** Guider d’abord la peau de frappe. Donner la fréquence cible près des vis en Hz, montrer le repère, faire ressortir la vis active sur le cercle et permettre de toucher une vis directement sur le fût. Demander de frapper doucement près de la vis et d’étouffer la peau opposée. Indiquer visuellement « Frappe captée », afficher la fréquence provisoire et signaler une série instable. Afficher une coche et « Mesure stable », puis rendre « Suivant » disponible sans changer de vis ni arrêter le micro. Les frappes compatibles peuvent affiner cette mesure. Une frappe exploitable contradictoire relance une série provisoire, garde la dernière confirmation en dessous et désactive « Suivant » jusqu’à reconfirmation. Un rejet ne compte pas. Seul « Suivant » valide la fréquence stable affichée et avance d’une seule vis.
- **ACC-03.** Quand le tour est terminé, afficher pour chaque vis « Serrer », « Desserrer » ou « Laisser », avec symbole, couleur et libellé accessible. Un ordre de réglage peut être proposé. « Vérifier cette peau » lance un nouveau tour, autant de fois que nécessaire. « Passer à la peau de résonance » reprend le même cycle avec la cible de cette peau.
- **ACC-04.** Après les deux peaux, demander de jouer au centre avec les deux peaux libres. Afficher note, Hz et écart à la cible en cents. Si l’écart reste significatif, proposer un passage de correction et permettre une nouvelle vérification. Terminer revient à la fiche et actualise la dernière mesure globale stable. Une action explicite permet d’enregistrer la cible de session comme référence. Un abandon, une série instable ou une frappe isolée ne modifie pas une mesure enregistrée.

### REF — Gérer les notes de référence

- **REF-01.** Depuis le menu ou la fiche, consulter les références par fût. Choisir une note, accepter une suggestion ou mesurer le fût au centre avec les deux peaux libres. Une capture stabilisée reste dans le brouillon jusqu’à confirmation. Pour un fût sans référence, afficher un état « À définir ».
- **REF-02.** Conserver la fréquence de la capture pour les comparaisons, même si la note est affichée avec un arrondi à la note la plus proche. Une saisie manuelle fixe la fréquence de la note choisie. Les changements de langue et l’affichage en Hz ne modifient pas cette valeur.

### CTR — Contrôler l’accordage du kit

- **CTR-01.** Mesurer la caisse claire, tous les toms par diamètre croissant, puis la grosse caisse. Pour les diamètres égaux, garder l’ordre du kit. Montrer le fût courant, le progrès et le retour visuel de mesure. Avancer seulement après une série stable ou après « Passer ». Signaler les fûts sans référence et ceux passés sans mesure.
- **CTR-02.** Afficher dans le bilan les références et les mesures du contrôle sur le visuel du kit, avec un détail lisible par fût. Proposer « Accorder ce tom » pour un tom dont l’écart stable dépasse le seuil configuré. Après le guidage, revenir au même bilan et remplacer la mesure du tom concerné. Sa référence est mise à jour uniquement si l’utilisateur a choisi de l’enregistrer. Une mesure historique ne remplit pas une case passée lors du contrôle en cours.

### Évolutions du lot 1.1 — Accueil et fiche fût

- **V11-01.** L’application dessine un fond continu sur tout l’écran. Les sujets pilotés sont détourés, gardent leurs ombres de contact et occupent la plus grande surface possible en restant entiers. L’image commence juste sous les commandes, avec de petites marges sur les côtés. Les images gardent leurs proportions et les commandes respectent les zones sûres. Le rendu final sur les autres variantes suit la validation des deux pilotes.
- **V11-02.** Sur le kit, toucher la peau ou la coque visible ouvre la bonne fiche. Dans les zones de recouvrement, la partie visible au premier plan reçoit le toucher. Le rendu, les régions tactiles et leurs libellés basculent ensemble lors d’un changement de kit. Un chargement, une erreur ou une ancienne image ne donne accès à aucune cible du nouveau kit.
- **V11-03.** La fiche associe le titre du fût à une liste déroulante des fûts du kit actif. Sélectionner un autre fût change la fiche sur place. Retour ramène au même kit avec un seul geste. Le titre affiche déjà le type et le diamètre. Les détails réellement utiles restent lisibles, comme le nombre de vis ou une mention d’illustration. Les variantes hors catalogue gardent une fiche de données.
- **V11-04.** Le lot 1.1 fixe une charte commune pour fond, titres, commandes et états, et laisse la finition des écrans de mesure aux lots qui les introduisent. Consulter le [brief Android](docs/lot1.1/LOT-1.1.md) pour périmètre et critères.

## 3. Audio et accordage

### Complément du 27 novembre 2026 — mesure modale et ordre produit

Le [complément de mesure modale](docs/lot2-3/MESURE-MODALE.md) précise la prochaine itération du lot 2–3 après l’[essai du floor tom 14″](docs/lot2-3/ESSAI-FLOOR14-2026-11-26.md). Le prochain jalon prévu compare en debug l’estimateur actuel à un candidat sur le même PCM : diagnostic des coups, trajectoires spectrales à dérive bornée et identification d’une même famille de mode par peau et par tour. La répétabilité seule ne prouve pas l’identité du mode. La bande locale 55–900 Hz, les seuils de stabilité et l’avancement manuel par « Suivant » restent les points de comparaison. La mesure centrale et les références enregistrées sont préservées pendant ce diagnostic.

Le [rapport du diagnostic Android](docs/lot2-3/DIAGNOSTIC-MODAL-2026-11-27.md) décrit le candidat implémenté, les hypothèses figées et les vérifications injectées. La recette acoustique et l’activation produit restent en attente ; le parcours courant continue d’utiliser l’estimateur A.

L’[essai physique du 28 novembre 2026](docs/lot2-3/ESSAI-MODAL-FLOOR14-2026-11-28.md) ne valide pas B : sa préparation rejette les quinze observations retenues avant de comparer le contraste bord/centre. La règle d’ambiguïté appliquée à toute la frappe doit être revue à partir des trajectoires concernées ; aucune activation produit ni modification des seuils pendant cet essai.

L’[audit des quinze coups attribués](docs/lot2-3/AUDIT-CANDIDATS-MODAUX-2026-11-28.md) harmonise le voisinage des concurrents entre préparation et mesure, expose les candidats au bord indépendamment du contraste et rend les variantes historiques du debug optionnelles. Aucune famille commune n’est démontrée ; B reste en diagnostic, sans nouvelle recette physique sur ce seul recalcul de métadonnées.

Le [correctif et rejeu de décision](docs/lot2-3/CORRECTION-PREPARATION-MODALE-2026-11-28.md) appliquent ensuite les contrôles par trajectoire et un contraste central borné. Le rejet global est corrigé, mais le corpus reste indéterminé : dispersion à la vis 5 et borne centrale trop large. B reste en diagnostic ; aucun nouvel essai Pixel ni nouvel APK d’essai livré sur cette seule base.

Après validation acoustique de la mesure locale, l’ordre produit devient **égaliser chaque peau avec un repère temporaire mesuré sur cette peau, puis vérifier la hauteur du fût entier avec les deux peaux libres**. Les sections D et E du complément définissent cette évolution et le futur plan de correction par passes ; elles feront évoluer ACC-02, ACC-03 et les conseils décrits ci-dessous lors de leur mise en service. Les coefficients ×1,50 et ×1,85 restent des indications de réglage global et ne déterminent pas le mode acoustique. Distinguer stabilité d’une vis, tolérance d’égalisation entre vis et plage musicale du fût. Le plan par passes et les fractions de tour ne font pas partie du premier jalon de diagnostic. Ces évolutions sont spécifiées, pas encore implémentées ni validées sur le tom.

### Capture, choix de fréquence et stabilité

Un tom peut produire plusieurs résonances, dont certaines ne sont pas des multiples entiers de la fréquence recherchée. Le pic le plus fort peut changer entre l’impact et la décroissance. TomTune recherche la fréquence pertinente pour le geste demandé, puis vérifie qu’elle est reproductible entre frappes. Une série de frappes cohérentes ne suffit pas si l’estimateur a choisi une mauvaise résonance.

| Mode de mesure | Geste | Fréquence recherchée et affichage |
|---|---|---|
| Près d’une vis | Frapper doucement près de la vis sur la peau active et étouffer la peau opposée | Résonance locale pertinente pour comparer les vis de cette peau. Afficher des Hz |
| Fût entier | Frapper au centre avec les deux peaux libres | Hauteur globale du fût. Afficher la note, les Hz et l’écart à la cible si elle existe |

1. **Ouvrir la capture.** Demander le micro à la première mesure et ouvrir une seule capture au premier plan. En cas de refus, d’interruption ou de changement de route audio, afficher la cause et offrir une reprise ou une sortie. Fermer la capture en quittant le parcours ou en passant en arrière-plan. Ignorer les événements tardifs d’une étape quittée.
2. **Détecter l’impact.** Utiliser le PCM mono et le taux d’échantillonnage fourni par le système. Afficher « Frappe captée » dès qu’un impact est détecté, même si sa hauteur est encore inconnue. Associer au plus une estimation à chaque frappe. Séparer les attaques rapprochées lorsqu’elles correspondent réellement à deux frappes et ignorer l’écho ou la décroissance qui ne représentent pas un nouvel impact.
3. **Estimer la hauteur d’une frappe.** Analyser plusieurs fenêtres de la décroissance après le transitoire initial, tant que le signal reste au-dessus du bruit. Comparer des candidats spectraux et, lorsque pertinent, des indices de périodicité. Évaluer la persistance de la fréquence, sa qualité et les modes concurrents. Détecter les erreurs d’octave plausibles. La bande de recherche dépend du mode de mesure et du fût. La cible peut aider à orienter la recherche, mais ni la proximité de la cible ni l’amplitude maximale d’un pic ne suffisent à valider une lecture.
4. **Afficher le résultat de la frappe.** Si une fréquence est suffisamment étayée, l’afficher comme provisoire. Si le signal est saturé, trop bruité ou comporte plusieurs résonances impossibles à départager avec assez de confiance, afficher une mesure non concluante et proposer de refrapper. Ne pas présenter un candidat incertain comme une note ni l’ajouter à une série de validation.
5. **Valider entre frappes.** Accumuler uniquement des estimations individuelles exploitables. Comparer leur dispersion en cents. Une incohérence redémarre la série. Une série très cohérente peut être validée plus vite qu’une série marginale. Agréger les fréquences stables avec une médiane, au centre émettre une seule validation par étape, près des vis conserver un brouillon stable affinable jusqu’à « Suivant », et réinitialiser la série au changement de vis, de peau ou de fût. La validation ne modifie jamais une référence enregistrée sans action explicite.

Le lot 0 s’arrête à l’estimation d’une frappe. La stabilité entre frappes vient ensuite. Pour cette étape ultérieure, on pourra tester une série courte et une série plus longue, la stabilité déterminant la validation. Calibrer la confiance, les bandes et les tolérances en cents séparément pour la vis, le tom entier, la caisse claire et la grosse caisse. Les seuils de qualité du signal et ceux des conseils d’accordage doivent rester indépendants.

### Vérification de la sélection de fréquence

Les tests couvrent une frappe simple, une résonance secondaire plus forte, un piège d’octave avec des indices suffisants pour déterminer la bonne fréquence, et deux modes réellement ambigus. Une lecture doit rester fiable quand la fréquence réelle s’éloigne de la cible. Le silence, le bruit et la saturation ne doivent pas produire une fréquence acceptée. Confirmer le résultat près d’une vis sur un vrai tom avant de calibrer la validation entre frappes. Les essais du lot 0 et leurs données sont décrits dans [la mission du lot 0](docs/lot0/LOT-0.md).

### Cibles et conseils

La fréquence fondamentale cible, les fréquences cibles près des vis et la fréquence globale mesurée sont distinctes. Appliquer un seul profil au départ, avec la peau de résonance plus aiguë. Les cibles par peau sont des estimations et doivent être revues à partir de la mesure du fût entier. Pour le prototype uniquement, comparer un départ vers 1,50 × la fondamentale côté frappe et 1,85 × côté résonance avec les mesures réelles. Isoler ces coefficients dans un profil versionné. La cible globale choisie reste l’objectif même si les coefficients sont corrigés.

Pour une mesure f et une cible t, l’écart vaut 1200 × log₂(f/t). Appliquer des seuils distincts pour les conseils près des vis et pour le contrôle global. Au-delà de la tolérance locale, une mesure basse donne « Serrer », une mesure haute « Desserrer ». Si les vis sont proches de leurs cibles mais que la fondamentale reste éloignée, prendre une nouvelle mesure globale puis proposer une correction prudente du profil ou un nouveau tour. Éviter de présenter un réglage automatique comme garanti.

## 4. Choix technique

Kotlin Multiplatform et Compose Multiplatform pour le lot 0. Réévaluer ce choix si les résultats sur appareils révèlent un blocage réel. Partager l’interface Compose et la logique de mesure Kotlin. Le lot 0 utilise Filament sous Android et RealityKit sous iOS. Pour le rendu produit, utiliser les images réalistes avec zones tactiles Compose et, à terme, une flèche mobile au-dessus de la vis active. Traiter en priorité Android en debug. Conserver les cibles iOS et préparer le partage du domaine et des ressources. Les builds et essais iPhone viennent au jalon de portage. La capture PCM utilise les API de chaque plateforme derrière un contrat commun. Les lots suivants détailleront les choix de persistance. Préparer les ressources de texte en FR, EN, ES et DE dès le premier écran.

Stocker une fréquence en Hz et une hauteur canonique indépendante de la langue. L’affichage proposé utilise Do/Ré/Mi en FR et ES, C/D/E en EN, H pour le si naturel et B pour le si bémol en DE. La notation des altérations et des octaves reste à relire avec des musiciens des langues cibles. Utiliser le format numérique local et conserver les unités Hz et cents.

## 5. Données et séparation des responsabilités

| Donnée | Contenu minimal |
|---|---|
| Kit | Identifiant stable, nom, configuration ordonnée, révision. Identifiant du kit actif dans les préférences |
| Fût | Identifiants du kit et du fût, type, ordre, diamètre, nombre de vis si applicable |
| Référence du fût | Hz cible, provenance manuelle/suggérée/capturée et date |
| Mesure globale | Hz stable, date, identifiant du fût et provenance du parcours |
| Session de guidage | Kit, fût, cible figée, profil, peau, index de vis, résultats stables du tour. État temporaire |
| Contrôle courant | Ordre figé, état par fût et mesure associée au contrôle. État temporaire jusqu’au bilan |

Le domaine Kotlin ne dépend pas du microphone, de la 3D ni de la persistance. Injecter une source audio simulée pour les tests et la démonstration. Les coordonnées de la scène dépendent du kit, le résultat d’une mesure dépend du contexte de capture, et l’écriture dépend de l’action métier. Conserver la mesure existante si une nouvelle action échoue. Rendre l’avancement idempotent lorsqu’un événement est reçu deux fois.

## 6. Lots à confier à Codex

| Lot | Travail | Condition de sortie |
|---|---|---|
| **0. Faisabilité** | Projet Kotlin Multiplatform et Compose. Un tom 3D tactile, capture PCM et fréquence visible. Voir la mission du lot 0 | Trace des essais sur iPhone et Android. Mesures de latence indicative et fluidité, échecs recensés et décision sur la stack |
| **1. Kits Android** | Configuration, aperçu, sauvegarde, sélection, édition et vue de kit interactive avec fiches de consultation. Voir le brief du lot 1 | KIT-01 à KIT-04, VIS-01 et parcours A1 à A9 sur Android debug |
| **1.1 Présentation Android** | Fond continu, visuels agrandis, sélection peau/coque et navigation entre fûts. Validation de deux images pilotes puis déploiement sur le catalogue | V11-01 à V11-04. Deux rapports d’écran Android et comparaison visuelle des pilotes avant déclinaison |
| **2–3. Mesure et guidage Android** | Une livraison : fiche du tom → cible → deux peaux → centre → correction et retour à la fiche. Voir [le brief 2–3](docs/lot2-3/LOT-2-3.md) | Tests JVM, parcours PCM injecté complet, APK debug unique compatible 1.1A, puis recette sur un vrai tom Android. Le 1.1B est intégré pour les ressources validées disponibles ; iOS, références générales et contrôle du kit restent hors lot |
| **4. Références et contrôle** | Référence au choix, suggérée ou capturée. Contrôle, bilan et reprise de l’accordage | REF-01, REF-02, CTR-01 et CTR-02. Contrôle de kit complet au micro et reprise d’un tom |
| **5. Finition** | Matériaux et éclairage de référence, calibration, relecture des langues, tests sur différents kits et téléphones | Matrice appareils/instruments, contrôles graphiques sur téléphone et compte rendu d’étalonnage |

Au lot 0, documenter les commandes Gradle et Xcode de build et de test qui s’appliquent au projet. Les commandes de vérification sont exécutées à chaque lot selon le périmètre. Pour les tests micro réels, noter l’appareil, le type et le diamètre du fût, le placement du téléphone, le contexte acoustique et l’instrument ou la méthode de comparaison. Sur des enregistrements annotés et des frappes au micro, relever l’erreur en cents, le délai et le nombre de frappes avant validation, les fausses confirmations, les octaves erronées et les échecs de mesure. Consigner les mesures avant de figer les seuils V1.

## 7. Organisation des itérations

| Sous-agent | Périmètre |
|---|---|
| Audio | Acquisition, estimation, stabilité, cas limites et mesures sur appareil |
| 3D | Modèles paramétriques, caméra, placement, rendu et sélection tactile |
| Produit et données | Configuration, navigation, stockage, références et localisation |
| Validation | Scénarios d’acceptation, données de test et vérification d’intégration |

Au lot 1, un agent par défaut. Suivre la validation légère décrite dans le brief. Réserver les sous-agents aux travaux indépendants clairement délimités. Leur donner des fichiers distincts ou des branches séparées. L’agent principal rassemble le diff, les commandes et les résultats dans un compte rendu court. Déclencher la validation complète de la CI au jalon décidé.

## Sources techniques

- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/kmp-overview.html)
- [Compose et UIKit](https://kotlinlang.org/docs/multiplatform/compose-uikit-integration.html)
- [Filament](https://github.com/google/filament)
- [RealityKit](https://developer.apple.com/documentation/realitykit)
- [Tune-Bot — guide d’accordage](https://tune-bot.com/tuning-guide/)

Le [nouvel essai physique du correctif](docs/lot2-3/ESSAI-MODAL-CORRIGE-2026-11-28.md) conserve onze captures et évalue les bornes centrales, mais ne prépare aucune famille. Les événements des bords restent hors fenêtres des tops malgré cinq coups déclarés à chaque position ; les cinq coups du centre repris sont attribuables. B reste en diagnostic et les conseils de serrage restent différés.

La [reprise à six secondes](docs/lot2-3/REPRISE-MODALE-2026-11-28.md) fournit désormais quinze coups confirmés, détectés et attribuables, cinq captures exploitables par position. L’identification B reste indéterminée malgré cette collecte complète. Les séries incomplètes ou mal attribuées seront reprises avant conclusion selon la recette ; une collecte recevable ne force pas un verdict acoustique positif.
