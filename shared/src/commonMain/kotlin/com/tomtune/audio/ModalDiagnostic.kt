package com.tomtune.audio

import com.tomtune.tuning.StrikeSeries
import com.tomtune.tuning.cents
import kotlin.math.*

/** Frozen debug hypotheses, not an acoustic calibration. All frequencies are measured, never targets. */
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
data class ModalTrajectory(val points: List<DiagnosticPeak>, val firstWindow: Int) {
    val hz get() = points.last().hz
    val driftCents get() = cents(hz, points.first().hz)
    val travelCents get() = points.zipWithNext().sumOf { (a, b) -> abs(cents(b.hz, a.hz)) }
    val lateFraction get() = points.last().bandFraction
    val minimumNoiseRatio get() = points.minOf { it.noiseRatio }
}
data class ModalExtraction(val trajectories: List<ModalTrajectory>, val rejection: ModalRejection? = null)

/** Adjacent-window graph: never greedily merge, cross, or share a spectral peak. */
class ModalTrajectoryExtractor(private val rules: ModalRules = ModalRules()) {
    fun extract(impact: ImpactDiagnostic): ModalExtraction {
        if (impact.clippedFraction > .005) return ModalExtraction(emptyList(), ModalRejection.SATURATION)
        val windows = impact.windows
        if (windows.size != 3) return ModalExtraction(emptyList(), ModalRejection.TRAJECTORY_LOST)
        if (windows.last().concentration < rules.minimumConcentration)
            return ModalExtraction(emptyList(), ModalRejection.LOW_SIGNAL)
        val peaks = windows.map { w -> w.peaks.filter { it.noiseRatio >= rules.minimumNoiseRatio } }
        if (peaks.last().isEmpty()) return ModalExtraction(emptyList(), ModalRejection.LOW_SIGNAL)
        val tracks = mutableListOf<ModalTrajectory>()
        var competing = peaks.any { row ->
            row.sortedBy { it.hz }.zipWithNext().any { (a, b) -> abs(a.hz - b.hz) < 2 * 8000.0 / 1024 }
        }
        for (late in peaks[2]) {
            val middles = peaks[1].filter { abs(cents(late.hz, it.hz)) <= rules.adjacentCents }
            if (middles.size > 1) { competing = true; continue }
            val middle = middles.singleOrNull() ?: continue
            val early = peaks[0].filter { abs(cents(middle.hz, it.hz)) <= rules.adjacentCents }
            if (early.size > 1) { competing = true; continue }
            val track = ModalTrajectory(listOfNotNull(early.singleOrNull(), middle, late), if (early.isEmpty()) 1 else 0)
            if (track.travelCents <= rules.cumulativeCents &&
                windows.drop(track.firstWindow).all { it.concentration >= rules.minimumConcentration }) tracks.add(track)
        }
        // Reused nodes or unresolved neighbouring peaks cannot establish two independent identities.
        for ((index, a) in tracks.withIndex()) for (b in tracks.drop(index + 1)) {
            if (a.points.any { p -> b.points.any { it === p } } || abs(a.hz - b.hz) < 2 * 8000.0 / 1024) competing = true
        }
        if (tracks.any { t -> t.points.any { it.widthHz > rules.maximumWidthHz } }) competing = true
        if (competing) return ModalExtraction(tracks, ModalRejection.COMPETING_MODES)
        return ModalExtraction(tracks, if (tracks.isEmpty()) ModalRejection.TRAJECTORY_LOST else null)
    }
}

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
    private val preparation = ModalPosition.entries.take(3).associateWith { mutableListOf<List<ModalTrajectory>>() }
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
        trace("MODAL Rules adjacentCents=${rules.adjacentCents} cumulativeCents=${rules.cumulativeCents} noiseRatio=${rules.minimumNoiseRatio} concentration=${rules.minimumConcentration} matchCents=${rules.calibrationMatchCents} spreadCents=${rules.calibrationSpreadCents} familyRangeCents=${rules.familyRangeCents} contrast=${rules.minimumEdgeContrast} margin=${rules.minimumFamilyMargin} minimumSeparationHz=15.625 maximumWidthHz=${rules.maximumWidthHz}")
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
    private fun median(values: List<Double>): Double {
        val sorted = values.sorted()
        return (sorted[(sorted.size - 1) / 2] + sorted[sorted.size / 2]) / 2
    }
    private fun identify() {
        val groups = preparation.values.toList()
        if (groups.any { it.size < 3 }) { trace("MODAL Family decision=need_preparation counts=${groups.map { it.size }}"); return }
        val seeds = groups[0].flatten().map { it.hz }.sorted().fold(mutableListOf<Double>()) { acc, hz ->
            if (acc.none { abs(cents(hz, it)) <= rules.calibrationMatchCents }) acc.add(hz)
            acc
        }
        data class Evidence(val hz: Double, val contrast: Double)
        val evidence = seeds.mapNotNull { seed ->
            val matches = groups.map { repetitions -> repetitions.map { tracks ->
                tracks.filter { abs(cents(it.hz, seed)) <= rules.calibrationMatchCents }.singleOrNull()
            } }
            if (matches.any { repetitions -> repetitions.count { it != null } < 3 }) return@mapNotNull null
            val edges = matches.take(2).flatten().filterNotNull()
            val spreads = matches.map { row -> row.filterNotNull().let { tracks -> cents(tracks.maxOf { it.hz }, tracks.minOf { it.hz }) } }
            val spread = spreads.max()
            val fractions = matches.map { repetitions -> median(repetitions.filterNotNull().map { it.lateFraction }) }
            val contrast = minOf(fractions[0], fractions[1]) / fractions[2].coerceAtLeast(1e-12)
            trace("MODAL Evidence seedHz=$seed edge1Fraction=${fractions[0]} edge2Fraction=${fractions[1]} centerFraction=${fractions[2]} contrast=$contrast positionSpreadsCents=${spreads.joinToString(",")} repetitions=${matches.map { row -> row.count { it != null } }}")
            if (spread > rules.calibrationSpreadCents) null
            else Evidence(2.0.pow(median(edges.map { log2(it.hz) })), contrast)
        }.sortedByDescending { it.contrast }
        val best = evidence.firstOrNull()
        val margin = if (evidence.size > 1) best!!.contrast / evidence[1].contrast else Double.POSITIVE_INFINITY
        if (best == null || best.contrast < rules.minimumEdgeContrast || margin < rules.minimumFamilyMargin) {
            trace("MODAL Family decision=indeterminate margin=$margin candidates=${evidence.size}"); return
        }
        family = best.hz
        trace("MODAL Family decision=locked familyHz=$family contrast=${best.contrast} margin=$margin identity=provisional_edge_mode_not_proof_of_11")
    }
    fun accept(impact: ImpactDiagnostic) {
        val extraction = extractor.extract(impact)
        extraction.trajectories.forEachIndexed { i, t ->
            trace("MODAL Trajectory strike=${impact.strikeId} index=$i hz=${t.hz} firstWindow=${t.firstWindow} coverage=${t.points.size} driftCents=${t.driftCents} travelCents=${t.travelCents} noiseRatio=${t.minimumNoiseRatio} lateFraction=${t.lateFraction} widthsHz=${t.points.map { it.widthHz }.joinToString(",")} frequencies=${t.points.map { it.hz }.joinToString(",")} powers=${t.points.map { it.power }.joinToString(",")} noiseRatios=${t.points.map { it.noiseRatio }.joinToString(",")} bandFractions=${t.points.map { it.bandFraction }.joinToString(",")}")
        }
        var rejection = extraction.rejection
        var hz: Double? = null
        var ready = false
        if (position != ModalPosition.MEASURE) {
            if (rejection == null) {
                val repetitions = preparation.getValue(position)
                repetitions.add(extraction.trajectories)
                if (repetitions.size > 5) repetitions.removeAt(0)
            }
            rejection = rejection ?: ModalRejection.PREPARATION
        } else if (rejection == null) {
            val anchor = family
            if (anchor == null) rejection = ModalRejection.PREPARATION
            else {
                val matches = extraction.trajectories.filter { abs(cents(it.hz, anchor)) <= rules.familyRangeCents }
                when (matches.size) {
                    0 -> rejection = ModalRejection.FAMILY_MISSING
                    1 -> hz = matches.single().hz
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
        last = last.copy(position = position, preparationCounts = preparation.values.map { it.size }, familyHz = family)
        display(last)
    }
}
