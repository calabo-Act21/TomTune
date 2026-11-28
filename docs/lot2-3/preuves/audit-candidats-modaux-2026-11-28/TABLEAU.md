# Tableau des candidats — métadonnées des quinze coups attribués

**Exploration uniquement, aucune mesure validée.** Calcul Kotlin partagé avec le runtime, sans rejeu du PCM physique.

Les Hz sont les trajectoires résolues, même quand un autre chemin rend le candidat ambigu. La récurrence compte les captures avec une unique trajectoire du groupe. Une dispersion à 0 sur une seule lecture ne démontre pas la répétabilité. Les observations ambiguës et les causes d’exclusion restent séparées.

| Candidat Hz | Vis | Lectures résolues Hz | Récurrence | Dispersion cents | Observations ambiguës | Exclusion au bord |
|---|---|---|---:|---:|---:|---|
| 123.91–125.91 | 1 | 125.907, 125.235 | 2/5 | 9.26 | 3 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, WIDE_PEAK) |
| 123.91–125.91 | 5 | 123.913, 124.280 | 2/5 | 5.12 | 3 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE) |
| 171.06–175.56 | 1 | 175.560 | 1/5 | 0.00 | 5 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, WIDE_PEAK) |
| 171.06–175.56 | 5 | 171.060, 172.208, 175.202, 173.967, 173.671 | 5/5 | 41.42 | 0 | dispersion >18 cents |
| 188.93–191.15 | 1 | — | 0/5 | — | 5 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, WIDE_PEAK) |
| 188.93–191.15 | 5 | 188.934, 189.612, 191.151, 191.114, 190.858 | 5/5 | 20.20 | 0 | dispersion >18 cents |
| 222.93–222.93 | 1 | — | 0/5 | — | 5 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, UNRESOLVED_ENTRY, WIDE_PEAK) |
| 222.93–222.93 | 5 | 222.926 | 1/5 | 0.00 | 4 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, WIDE_PEAK) |
| 240.20–243.77 | 1 | 243.772 | 1/5 | 0.00 | 5 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, UNRESOLVED_ENTRY, WIDE_PEAK) |
| 240.20–243.77 | 5 | 240.200 | 1/5 | 0.00 | 4 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, WIDE_PEAK) |
| 261.02–261.02 | 1 | — | 0/5 | — | 5 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, UNRESOLVED_ENTRY, WIDE_PEAK) |
| 261.02–261.02 | 5 | 261.022 | 1/5 | 0.00 | 4 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, WIDE_PEAK) |
| 290.76–292.97 | 1 | — | 0/5 | — | 5 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, UNRESOLVED_ENTRY, WIDE_PEAK) |
| 290.76–292.97 | 5 | 290.765, 292.968, 291.124 | 3/5 | 13.07 | 5 | concurrent non résolu (NEARBY_RESONANCE, WIDE_PEAK) |
| 311.59–313.66 | 1 | 311.783, 311.593 | 2/5 | 1.05 | 2 | moins de 3 lectures, concurrent non résolu (UNRESOLVED_ENTRY) |
| 311.59–313.66 | 5 | 313.660, 313.142 | 2/5 | 2.86 | 2 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, UNRESOLVED_ENTRY, WIDE_PEAK) |
| 364.68–367.62 | 1 | 365.219, 365.638, 364.680, 364.678, 365.139 | 5/5 | 4.55 | 0 | aucune à cette vis |
| 364.68–367.62 | 5 | 365.282, 367.622 | 2/5 | 11.06 | 1 | moins de 3 lectures, concurrent non résolu (NEARBY_RESONANCE, UNRESOLVED_ENTRY, WIDE_PEAK) |
| 479.91–480.09 | 1 | 480.094, 479.906 | 2/5 | 0.68 | 0 | moins de 3 lectures |
| 479.91–480.09 | 5 | — | 0/5 | — | 0 | moins de 3 lectures |
| 548.22–564.71 | 1 | 548.216, 550.650, 548.224 | 3/5 | 7.67 | 0 | aucune à cette vis |
| 548.22–564.71 | 5 | 564.706, 561.191 | 2/5 | 10.81 | 1 | moins de 3 lectures, concurrent non résolu (WIDE_PEAK) |

Le centre est un indice distinct. Il ne retire aucune ligne du tableau au bord. L’écart exploratoire vaut médiane(vis 5) − médiane(vis 1) en cents ; il est descriptif, sans identité modale démontrée.

| Candidat Hz | Écart exploratoire cents | Centre : lectures résolues / captures | Contraste borné | Motifs du contraste | Nouveaux motifs depuis 3d26d6e |
|---|---:|---:|---|---|---|
| 123.91–125.91 | -20.45 | 0/5 | 1.0062–2.4550 | contrast_evidence_insufficient | aucun |
| 171.06–175.56 | -18.73 | 0/5 | 0.6196–0.8660 | contrast_not_edge_prominent | aucun |
| 188.93–191.15 | — | 1/5 | 0.3054–0.5386 | contrast_not_edge_prominent | aucun |
| 222.93–222.93 | — | 1/5 | 0.1756–0.2072 | contrast_not_edge_prominent | EDGE1_candidate_unresolved, EDGE2_candidate_unresolved |
| 240.20–243.77 | -25.56 | 3/5 | 1.0834–1.3348 | contrast_not_edge_prominent | aucun |
| 261.02–261.02 | — | 0/5 | 0.2027–0.6469 | contrast_not_edge_prominent | EDGE1_candidate_unresolved, EDGE2_candidate_unresolved |
| 290.76–292.97 | — | 0/5 | 0.3920–0.4190 | contrast_not_edge_prominent | EDGE1_candidate_unresolved |
| 311.59–313.66 | 9.49 | 0/5 | 0.0593–0.0694 | contrast_not_edge_prominent | aucun |
| 364.68–367.62 | 6.22 | 3/5 | 1.9862–2.2077 | indice favorable | EDGE2_candidate_unresolved |
| 479.91–480.09 | — | 5/5 | 0.5415–0.5884 | contrast_not_edge_prominent | aucun |
| 548.22–564.71 | 45.88 | 0/5 | 0.2041–0.2127 | contrast_not_edge_prominent | EDGE2_candidate_unresolved |

La bande centrale du candidat bas est **108.85–141.41 Hz**. Elle contient aussi la résonance centrale vers **114 Hz** : son énergie ne représente pas un mode à 125 Hz isolé.

Aucun candidat ne satisfait les preuves aux deux bords, même en examinant séparément le contraste. Aucun motif ancien ne disparaît ; les trajectoires et les énergies sont inchangées. Verdict : `indeterminate`, `familyHz=null`.
