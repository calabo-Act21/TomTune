package com.tomtune.audio

import com.tomtune.tuning.cents
import kotlin.math.*

/** Frozen diagnostic hypotheses; no change to A, onset, band or strike-series tolerances. */
data class ModalRules(
    val adjacentCents: Double = 35.0, val cumulativeCents: Double = 70.0,
    val maximumWidthHz: Double = 18.0,
    val minimumNoiseRatio: Double = 8.0, val minimumConcentration: Double = .45,
    val calibrationMatchCents: Double = 90.0, val calibrationSpreadCents: Double = 18.0,
    val familyRangeCents: Double = 180.0, val minimumEdgeContrast: Double = 1.5,
    val minimumFamilyMargin: Double = 1.5,
)
enum class ModalRejection { LOW_SIGNAL, SATURATION, TRAJECTORY_LOST, COMPETING_MODES, PREPARATION, FAMILY_MISSING }
enum class ModalPosition { EDGE1, EDGE2, CENTER, MEASURE }
enum class ModalCandidateReason { WIDE_PEAK, MISSING_PEAK_EVIDENCE, LOW_SNR, LOW_WINDOW_QUALITY,
    NEARBY_RESONANCE, BRANCH_OR_SHARED_PEAK, UNRESOLVED_ENTRY, EXCESSIVE_TRAVEL, NO_LATE_CONTINUITY }
data class ModalCandidateIssue(val hz: Double, val firstWindow: Int, val reason: ModalCandidateReason,
    val supportHalfWidthHz: Double = 0.0)

/** Same conservative competitor neighbourhood in preparation and measurement.
 * Frequency proximity OR overlap of spectral supports; never the observed min/max alone.
 * 128 ms provides 7.8125 Hz resolution, regardless of the zero-padded FFT grid.
 */
class ModalCompetition(private val rules: ModalRules = ModalRules()) {
    fun concerns(issue: ModalCandidateIssue, lowHz: Double, highHz: Double = lowHz): Boolean {
        if (issue.reason == ModalCandidateReason.NO_LATE_CONTINUITY) return false
        val slack = 2.0.pow(rules.familyRangeCents / 1200)
        val halfResolution = 8000.0 / 1024 / 2
        val support = maxOf(issue.supportHalfWidthHz, halfResolution)
        return issue.hz in lowHz / slack..highHz * slack ||
            (issue.hz + support >= lowHz - halfResolution && issue.hz - support <= highHz + halfResolution)
    }
}
data class ModalTrajectory(val points: List<DiagnosticPeak>, val firstWindow: Int) {
    val hz get() = points.last().hz
    val driftCents get() = cents(hz, points.first().hz)
    val travelCents get() = points.zipWithNext().sumOf { (a, b) -> abs(cents(b.hz, a.hz)) }
    val lateFraction get() = points.last().bandFraction
    val minimumNoiseRatio get() = points.minOf { it.noiseRatio }
}
data class ModalExtraction(val trajectories: List<ModalTrajectory>, val rejection: ModalRejection? = null,
    val issues: List<ModalCandidateIssue> = emptyList(), val captureUsable: Boolean = true)

/** Quality belongs to each path. A remote broad peak never invalidates an independent path. */
class ModalTrajectoryExtractor(private val rules: ModalRules = ModalRules()) {
    private val separationHz = 2 * 8000.0 / 1024
    fun extract(impact: ImpactDiagnostic): ModalExtraction {
        fun global(reason: ModalRejection) = ModalExtraction(emptyList(), reason, captureUsable = false)
        if (impact.clippedFraction > .005) return global(ModalRejection.SATURATION)
        val windows = impact.windows
        if (windows.size != 3) return global(ModalRejection.TRAJECTORY_LOST)
        if (windows.last().concentration < rules.minimumConcentration || windows.last().peaks.isEmpty()) return global(ModalRejection.LOW_SIGNAL)
        if (windows.last().peaks.none { it.noiseRatio >= rules.minimumNoiseRatio }) {
            if (windows.last().peaks.all { it.noiseRatio == 0.0 }) return ModalExtraction(emptyList(), ModalRejection.COMPETING_MODES,
                windows.last().peaks.map { ModalCandidateIssue(it.hz, 2, ModalCandidateReason.MISSING_PEAK_EVIDENCE) }, captureUsable = false)
            return global(ModalRejection.LOW_SIGNAL)
        }
        // Unknown legacy evidence remains a possible competitor, never a certified narrow/quiet peak.
        val observed = windows.map { w -> w.peaks.filter { it.noiseRatio == 0.0 || it.noiseRatio >= rules.minimumNoiseRatio } }
        val paths = mutableListOf<ModalTrajectory>()
        val issues = mutableListOf<ModalCandidateIssue>()
        for (late in observed[2]) {
            val middle = observed[1].filter { abs(cents(late.hz, it.hz)) <= rules.adjacentCents }
            if (middle.isEmpty()) issues.add(ModalCandidateIssue(late.hz, 2, ModalCandidateReason.NO_LATE_CONTINUITY))
            for (m in middle) {
                val early = observed[0].filter { abs(cents(m.hz, it.hz)) <= rules.adjacentCents }
                if (early.isEmpty()) paths.add(ModalTrajectory(listOf(m, late), 1))
                else early.forEach { paths.add(ModalTrajectory(listOf(it, m, late), 0)) }
            }
        }
        val kept = paths.filter { path ->
            val reasons = mutableSetOf<ModalCandidateReason>()
            if (path.travelCents > rules.cumulativeCents) reasons.add(ModalCandidateReason.EXCESSIVE_TRAVEL)
            for ((i, p) in path.points.withIndex()) {
                val w = path.firstWindow + i
                if (p.widthHz <= 0 || p.noiseRatio <= 0 || p.bandFraction <= 0)
                    reasons.add(ModalCandidateReason.MISSING_PEAK_EVIDENCE)
                if (p.noiseRatio in 0.0..<rules.minimumNoiseRatio) reasons.add(ModalCandidateReason.LOW_SNR)
                if (p.widthHz > rules.maximumWidthHz) reasons.add(ModalCandidateReason.WIDE_PEAK)
                if (windows[w].concentration < rules.minimumConcentration) reasons.add(ModalCandidateReason.LOW_WINDOW_QUALITY)
                observed[w].filter { it !== p }.forEach { other ->
                    if (other.widthHz <= 0 && abs(cents(other.hz, p.hz)) <= rules.adjacentCents)
                        reasons.add(ModalCandidateReason.MISSING_PEAK_EVIDENCE)
                    else if (other.widthHz > 0 && abs(other.hz - p.hz) < (other.widthHz + p.widthHz) / 2)
                        reasons.add(ModalCandidateReason.NEARBY_RESONANCE)
                }
                if (paths.any { other -> other !== path && other.points.indices.any { j ->
                        other.firstWindow + j == w && other.points[j] === p } })
                    reasons.add(ModalCandidateReason.BRANCH_OR_SHARED_PEAK)
            }
            if (path.firstWindow == 1) {
                val nearEntry = observed[0].filter { abs(it.hz - path.points.first().hz) < separationHz }
                if (nearEntry.size > 1 || nearEntry.any { it.widthHz > rules.maximumWidthHz })
                    reasons.add(ModalCandidateReason.UNRESOLVED_ENTRY)
            }
            val support = path.points.maxOf { abs(it.hz - path.hz) + maxOf(it.widthHz / 2, separationHz / 4) }
            reasons.forEach { issues.add(ModalCandidateIssue(path.hz, path.firstWindow, it, support)) }
            reasons.isEmpty()
        }
        val reason = if (kept.isNotEmpty()) null else if (issues.any { it.reason in setOf(
                ModalCandidateReason.WIDE_PEAK, ModalCandidateReason.NEARBY_RESONANCE,
                ModalCandidateReason.BRANCH_OR_SHARED_PEAK, ModalCandidateReason.UNRESOLVED_ENTRY,
                ModalCandidateReason.MISSING_PEAK_EVIDENCE) }) ModalRejection.COMPETING_MODES else ModalRejection.TRAJECTORY_LOST
        return ModalExtraction(kept, reason, issues.distinct())
    }
}
