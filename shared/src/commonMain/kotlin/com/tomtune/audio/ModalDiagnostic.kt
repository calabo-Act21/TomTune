package com.tomtune.audio

import com.tomtune.tuning.StrikeSeries
import com.tomtune.tuning.cents
import kotlin.math.*

data class ModalDisplay(
    val position: ModalPosition = ModalPosition.MEASURE,
    val preparationCounts: List<Int> = listOf(0, 0, 0), val familyHz: Double? = null,
    val hz: Double? = null, val stableHz: Double? = null, val ready: Boolean = false,
    val count: Int = 0, val rejection: ModalRejection? = ModalRejection.PREPARATION,
)

/** Worker-confined, bounded preparation + family per head/pass and fresh series per capture/lug.
 * B never publishes product events or writes a reference. Calibration strikes are excluded from B series.
 */
class ModalDiagnostic(
    private val trace: (String) -> Unit,
    private val display: (ModalDisplay) -> Unit = {},
    private val rules: ModalRules = ModalRules(),
) {
    private val extractor = ModalTrajectoryExtractor(rules)
    private val competition = ModalCompetition(rules)
    private val preparation = ModalPosition.entries.take(3).associateWith { mutableListOf<ModalObservation>() }
    internal var revision = 0L; private set
    private val series = StrikeSeries()
    private var context = ""
    private var lug = -1
    private var family: Double? = null
    private var position = ModalPosition.MEASURE
    private var lastStable: Double? = null
    private var last = ModalDisplay()
    fun context(key: String, selectedLug: Int) {
        if (context != key) { context = key; resetFamily() }
        if (lug != selectedLug) { lug = selectedLug; resetSeries() }
        emit()
    }
    fun resetSeries() {
        revision++; series.reset(); lastStable = null
        last = last.copy(hz = null, stableHz = null, ready = false, count = 0,
            rejection = if (family == null) ModalRejection.PREPARATION else null)
        emit()
    }
    private fun resetFamily() {
        preparation.values.forEach { it.clear() }; family = null; position = ModalPosition.MEASURE
        resetSeries(); trace("MODAL Reset context=$context")
        trace("MODAL Rules adjacentCents=${rules.adjacentCents} cumulativeCents=${rules.cumulativeCents} noiseRatio=${rules.minimumNoiseRatio} concentration=${rules.minimumConcentration} matchCents=${rules.calibrationMatchCents} spreadCents=${rules.calibrationSpreadCents} familyRangeCents=${rules.familyRangeCents} contrast=${rules.minimumEdgeContrast} margin=${rules.minimumFamilyMargin} entryNeighborhoodHz=15.625 pathCompetition=half_power_overlap familyCompetition=proximity_or_support_overlap resolutionHz=7.8125 maximumWidthHz=${rules.maximumWidthHz}")
    }
    fun command(command: String) {
        if (command == "reset_family") { resetFamily(); return }
        val selected = ModalPosition.entries.firstOrNull { it.name.lowercase() == command } ?: return
        // A fresh preparation invalidates any previous family; switching preparation positions retains samples.
        if (selected != ModalPosition.MEASURE && family != null) resetFamily()
        position = selected
        resetSeries()
        if (position == ModalPosition.MEASURE) identify()
        trace("MODAL Position position=$position familyHz=$family")
        if (family != null && position == ModalPosition.MEASURE) last = last.copy(rejection = null)
        emit()
    }
    private fun identify() {
        val decision = ModalFamilyEvaluator(rules).evaluate(preparation)
        decision.candidates.forEach { c ->
            trace("MODAL FamilyCandidate lowHz=${c.lowHz} highHz=${c.highHz} contrastLower=${c.contrastLower} contrastUpper=${c.contrastUpper} centerBandLowHz=${c.centerBandLowHz} centerBandHighHz=${c.centerBandHighHz} reasons=${c.reasons.joinToString(",")} edgeStatus=${c.edgeStatus} edgeReasons=${c.edgeReasons.joinToString(",")} contrastReasons=${c.contrastReasons.joinToString(",")} edgeDifferenceCents=${c.edgeDifferenceCents} validated=false")
            c.positions.forEach { p ->
                trace("MODAL PositionEvidence lowHz=${c.lowHz} highHz=${c.highHz} position=${p.position} usable=${p.usableCaptures} frequencies=${p.frequencies.joinToString(",")} recurrence=${p.frequencies.size}/${p.usableCaptures} spreadCents=${p.spreadCents} ambiguous=${p.ambiguousObservations} energyLower=${p.energy?.lower} energyUpper=${p.energy?.upper} energySource=${p.energy?.source} centerState=${p.centreState} reasons=${p.reasons.joinToString(",")}")
            }
        }
        family = decision.frequencyHz
        trace("MODAL Family decision=${if (family == null) "indeterminate" else "locked"} familyHz=$family reason=${decision.reason} candidates=${decision.candidates.size} identity=provisional_edge_mode_not_proof_of_11")
    }
    fun accept(impact: ImpactDiagnostic) {
        val extraction = extractor.extract(impact)
        extraction.issues.forEach { issue ->
            trace("MODAL CandidateRejected strike=${impact.strikeId} candidateHz=${issue.hz} firstWindow=${issue.firstWindow} reason=${issue.reason} supportHalfWidthHz=${issue.supportHalfWidthHz}")
        }
        extraction.trajectories.forEachIndexed { i, t ->
            trace("MODAL Trajectory strike=${impact.strikeId} index=$i hz=${t.hz} firstWindow=${t.firstWindow} coverage=${t.points.size} driftCents=${t.driftCents} travelCents=${t.travelCents} noiseRatio=${t.minimumNoiseRatio} lateFraction=${t.lateFraction} widthsHz=${t.points.map { it.widthHz }.joinToString(",")} frequencies=${t.points.map { it.hz }.joinToString(",")} powers=${t.points.map { it.power }.joinToString(",")} noiseRatios=${t.points.map { it.noiseRatio }.joinToString(",")} bandFractions=${t.points.map { it.bandFraction }.joinToString(",")}")
        }
        var rejection = extraction.rejection
        var hz: Double? = null
        var ready = false
        if (position != ModalPosition.MEASURE) {
            // Keep capture quality separate from frequency resolution, including usable centres
            // with no resolved peak in the candidate neighbourhood. Never insert synthetic zero energy.
            if (extraction.captureUsable) {
                val repetitions = preparation.getValue(position)
                repetitions.add(ModalObservation(impact, extraction))
                if (repetitions.size > 5) repetitions.removeAt(0)
            } else trace("MODAL PreparationCaptureRejected strike=${impact.strikeId} position=$position reason=${extraction.rejection}")
            rejection = rejection ?: ModalRejection.PREPARATION
        } else if (rejection == null) {
            val anchor = family
            if (anchor == null) rejection = ModalRejection.PREPARATION
            else {
                val matches = extraction.trajectories.filter { abs(cents(it.hz, anchor)) <= rules.familyRangeCents }
                val unresolved = extraction.issues.any { competition.concerns(it, anchor) }
                when {
                    unresolved -> rejection = ModalRejection.COMPETING_MODES
                    matches.isEmpty() -> rejection = ModalRejection.FAMILY_MISSING
                    matches.size == 1 -> hz = matches.single().hz
                    else -> rejection = ModalRejection.COMPETING_MODES
                }
            }
        }
        if (hz != null) {
            val confirmed = series.add(hz)
            if (confirmed != null) { lastStable = confirmed; ready = true }
        } else {
            // An unsupported B impact invalidates the decision, keeping previous stable informationally.
            series.reset()
        }
        last = last.copy(hz = hz, stableHz = lastStable, ready = ready, count = series.count, rejection = rejection)
        trace("MODAL Selection strike=${impact.strikeId} frame=${impact.frame} rate=${impact.rate} position=$position familyHz=$family hz=$hz reason=$rejection stableHz=$lastStable ready=$ready count=${series.count}")
        emit()
    }
    private fun emit() {
        last = last.copy(position = position, preparationCounts = preparation.values.map { row -> row.count { it.extraction.captureUsable } }, familyHz = family)
        display(last)
    }
}
