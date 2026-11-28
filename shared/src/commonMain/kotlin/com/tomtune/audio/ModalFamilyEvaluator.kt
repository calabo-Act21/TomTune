package com.tomtune.audio

import com.tomtune.tuning.cents
import kotlin.math.*

data class ModalObservation(val impact: ImpactDiagnostic, val extraction: ModalExtraction)
data class ModalEnergyBound(val lower: Double, val upper: Double, val source: String)

/** Bound energy in an observed frequency neighbourhood. An unresolved mode is never assigned zero. */
object ModalEnergyBounds {
    private fun disjointMass(regions: List<DiagnosticEnergyCell>): Double {
        val sorted = regions.sortedBy { it.highHz }
        val best = DoubleArray(sorted.size + 1)
        sorted.forEachIndexed { index, r ->
            val previous = (0 until index).lastOrNull { sorted[it].highHz <= r.lowHz }?.plus(1) ?: 0
            best[index + 1] = maxOf(best[index], best[previous] + r.fraction)
        }
        return best.last()
    }
    fun bound(window: DiagnosticWindow, lowHz: Double, highHz: Double): ModalEnergyBound {
        require(lowHz < highHz)
        val cells = window.energyCells
        if (cells.isNotEmpty()) {
            val sorted = cells.sortedBy { it.lowHz }
            val valid = cells.all { it.lowHz < it.highHz && it.fraction.isFinite() && it.fraction >= 0 } &&
                abs(cells.sumOf { it.fraction } - 1.0) <= 1e-6 &&
                sorted.zipWithNext().all { (a, b) -> abs(a.highHz - b.lowHz) < 1e-6 } &&
                sorted.first().lowHz <= 55 && sorted.last().highHz >= 899
            if (valid) {
                val inside = cells.filter { it.lowHz >= lowHz && it.highHz <= highHz }.sumOf { it.fraction }
                val overlap = cells.filter { it.lowHz < highHz && it.highHz > lowHz }.sumOf { it.fraction }
                return ModalEnergyBound(inside.coerceIn(0.0, 1.0), overlap.coerceIn(0.0, 1.0), "fft_cell_enclosure")
            }
            // Corrupt/incomplete summaries cannot certify low energy.
            return ModalEnergyBound(0.0, 1.0, "invalid_energy_cells")
        }
        // Legacy metadata records integrated +/-4-bin masses only for some peaks. Disjoint regions
        // outside the query lower-bound its complement; never subtract overlapping masses twice.
        val df = 8000.0 / 4096
        val regions = window.peaks.filter { it.bandFraction > 0 && it.bandFraction <= 1 && it.bandFraction.isFinite() }.map {
            val bin = (it.hz / df).roundToInt()
            DiagnosticEnergyCell((maxOf(28, bin - 4) - .5) * df, (minOf(460, bin + 4) + .5) * df, it.bandFraction)
        }
        val outside = regions.filter { it.highHz <= lowHz || it.lowHz >= highHz }
        val inside = regions.filter { it.lowHz >= lowHz && it.highHz <= highHz }
        val outsideMass = disjointMass(outside)
        val lower = disjointMass(inside)
        if (outsideMass > 1 + 1e-8 || lower > 1 + 1e-8 || lower + outsideMass > 1 + 1e-8)
            return ModalEnergyBound(0.0, 1.0, "inconsistent_legacy_masses")
        val upper = (1.0 - outsideMass).coerceIn(0.0, 1.0)
        if (lower > upper + 1e-8) return ModalEnergyBound(0.0, 1.0, "inconsistent_legacy_masses")
        return ModalEnergyBound(lower.coerceAtMost(upper), upper, if (regions.isEmpty()) "missing_energy_summary" else "legacy_complement_enclosure")
    }
}

data class ModalPositionEvidence(val position: ModalPosition, val usableCaptures: Int,
    val frequencies: List<Double>, val spreadCents: Double?, val ambiguousObservations: Int,
    val energy: ModalEnergyBound?, val centreState: String? = null, val reasons: List<String> = emptyList())
data class ModalFamilyEvidence(val lowHz: Double, val highHz: Double,
    val positions: List<ModalPositionEvidence>, val contrastLower: Double?, val contrastUpper: Double?,
    val reasons: List<String>, val centerBandLowHz: Double, val centerBandHighHz: Double,
    val edgeReasons: List<String>, val contrastReasons: List<String>, val edgeDifferenceCents: Double?) {
    // An exploratory comparison is available even when contrast cannot establish a family identity.
    val edgeStatus get() = if (edgeReasons.isEmpty()) "repeatable_edges_exploratory" else "insufficient_edge_evidence"
}
data class ModalFamilyDecision(val frequencyHz: Double?, val candidates: List<ModalFamilyEvidence>, val reason: String)

/** Evaluate all repeated frequency groups, with no target, strongest-peak seed, or cherry-picked subset. */
class ModalFamilyEvaluator(private val rules: ModalRules = ModalRules()) {
    private val competition = ModalCompetition(rules)
    private fun median(values: List<Double>): Double {
        val sorted = values.sorted()
        return (sorted[(sorted.size - 1) / 2] + sorted[sorted.size / 2]) / 2
    }
    fun evaluate(preparation: Map<ModalPosition, List<ModalObservation>>): ModalFamilyDecision {
        val edges = listOf(ModalPosition.EDGE1, ModalPosition.EDGE2)
        val all = edges.flatMap { preparation[it].orEmpty() }.flatMap { it.extraction.trajectories }.map { it.hz }.sorted()
        val groups = mutableListOf<MutableList<Double>>()
        all.forEach { hz ->
            if (groups.isEmpty() || abs(cents(hz, groups.last().last())) > rules.calibrationMatchCents) groups.add(mutableListOf(hz))
            else groups.last().add(hz)
        }
        val candidates = groups.map { group ->
            val low = group.first(); val high = group.last()
            val reasons = mutableListOf<String>()
            if (cents(high, low) > rules.calibrationMatchCents * 2) reasons.add("chained_frequency_group")
            // Fixed, measured envelope. Includes frequency matching slack and the peak-integration kernel.
            val queryLow = low / 2.0.pow(rules.calibrationMatchCents / 1200) - 4.5 * 8000 / 4096
            val queryHigh = high * 2.0.pow(rules.calibrationMatchCents / 1200) + 4.5 * 8000 / 4096
            val positions = edges.map { position ->
                val observations = preparation[position].orEmpty().filter { it.extraction.captureUsable }
                val matches = observations.map { o -> o.extraction.trajectories.filter { it.hz >= low && it.hz <= high } }
                val values = matches.filter { it.size == 1 }.map { it.single().hz }
                val ambiguous = observations.indices.count { index -> matches[index].size > 1 ||
                    observations[index].extraction.issues.any { competition.concerns(it, low, high) } }
                val spread = if (values.isEmpty()) null else cents(values.max(), values.min())
                val exclusions = buildList {
                    if (observations.size < 3) add("capture_insufficient")
                    if (values.size < 3) add("recurrence_insufficient")
                    if (ambiguous > 0) add("candidate_unresolved")
                    if (spread != null && spread > rules.calibrationSpreadCents) add("interstrike_dispersion")
                }
                reasons.addAll(exclusions.map { "${position}_$it" })
                val energies = matches.filter { it.size == 1 }.map { it.single().lateFraction }
                ModalPositionEvidence(position, observations.size, values, spread, ambiguous,
                    if (energies.isEmpty()) null else median(energies).let { ModalEnergyBound(it, it, "resolved_edge_peak_regions") },
                    reasons = exclusions)
            }.toMutableList()
            val edgeReasons = reasons.toList()
            val edgeDifference = if (positions.all { it.frequencies.isNotEmpty() })
                cents(median(positions[1].frequencies), median(positions[0].frequencies)) else null
            val center = preparation[ModalPosition.CENTER].orEmpty().filter { it.extraction.captureUsable }
            val centerBounds = center.map { ModalEnergyBounds.bound(it.impact.windows.last(), queryLow, queryHigh) }
            val centerFrequency = center.mapNotNull { o -> o.extraction.trajectories.filter { it.hz >= low / 2.0.pow(rules.calibrationMatchCents / 1200) && it.hz <= high * 2.0.pow(rules.calibrationMatchCents / 1200) }.singleOrNull()?.hz }
            val bound = if (centerBounds.size < 3) null else ModalEnergyBound(
                median(centerBounds.map { it.lower }), median(centerBounds.map { it.upper }), centerBounds.map { it.source }.distinct().joinToString("+"))
            val state = when {
                center.size < 3 -> "capture_unusable_or_insufficient"
                centerFrequency.size >= 3 -> "resolved_family_observed"
                bound == null || bound.source.contains("missing") || bound.source.contains("invalid") -> "unresolved_without_sufficient_energy_summary"
                else -> "unresolved_with_energy_enclosure"
            }
            positions.add(ModalPositionEvidence(ModalPosition.CENTER, center.size, centerFrequency, null, 0, bound, state))
            if (bound == null) reasons.add("CENTER_capture_insufficient")
            val edgeEnergy = positions.take(2).mapNotNull { it.energy?.lower }.minOrNull()
            val lower = if (edgeEnergy != null && bound != null) if (bound.upper == 0.0) Double.POSITIVE_INFINITY else edgeEnergy / bound.upper else null
            val upper = if (edgeEnergy != null && bound != null) if (bound.lower == 0.0) Double.POSITIVE_INFINITY else edgeEnergy / bound.lower else null
            if (lower == null) reasons.add("contrast_evidence_insufficient")
            else if (lower < rules.minimumEdgeContrast) reasons.add(if (upper!! < rules.minimumEdgeContrast) "contrast_not_edge_prominent" else "contrast_evidence_insufficient")
            ModalFamilyEvidence(low, high, positions, lower, upper, reasons.distinct(), queryLow, queryHigh,
                edgeReasons, reasons.drop(edgeReasons.size), edgeDifference)
        }
        val plausible = candidates.filter { c -> c.reasons.none { it != "contrast_evidence_insufficient" } }
        val qualifying = plausible.filter { it.reasons.isEmpty() }
        val separated = qualifying.filter { candidate -> plausible.filter { it !== candidate }.all { rival ->
            val upper = rival.contrastUpper ?: Double.POSITIVE_INFINITY
            upper.isFinite() && candidate.contrastLower!! >= upper * rules.minimumFamilyMargin
        } }
        val winner = separated.singleOrNull()
            ?: return ModalFamilyDecision(null, candidates, if (qualifying.isEmpty()) "indeterminate" else "competitor_contrast_not_separated")
        val hz = 2.0.pow(median(winner.positions.take(2).flatMap { it.frequencies }.map { log2(it) }))
        return ModalFamilyDecision(hz, candidates, "provisional_edge_family")
    }
}
