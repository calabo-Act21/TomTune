package com.tomtune.audio

import com.tomtune.contracts.StrikeEvent
import com.tomtune.tuning.lugAnalysisParameters
import kotlin.math.*
import kotlin.test.*

class ModalDiagnosticTest {
    private fun peak(hz: Double, fraction: Double = .6, noise: Double = 100.0, eligible: Boolean = true) =
        DiagnosticPeak(hz, fraction * 100, -1.0, eligible, noise, fraction, 12.0)
    private fun report(rows: List<List<DiagnosticPeak>>, clipped: Double = 0.0) = ImpactDiagnostic(
        1, 0, 8000, .1, .5, clipped,
        rows.mapIndexed { i, peaks -> DiagnosticWindow(listOf(.020, .084, .148)[i], .9, peaks) },
        emptyList(), "test_metadata", null, StrikeEvent.Rejected(1, .32, com.tomtune.contracts.RejectionReason.Noise))
    private fun steady(hz: Double = 184.0, fraction: Double = .6, otherFraction: Double = .25) =
        report(List(3) { listOf(peak(hz, fraction), peak(135.0, otherFraction)) })
    private fun prepare(engine: ModalDiagnostic) {
        engine.context("batter:1", 0)
        for (position in listOf("edge1", "edge2", "center")) {
            engine.command(position)
            repeat(3) { engine.accept(if (position == "center") steady(fraction = .15, otherFraction = .7) else steady()) }
        }
        engine.command("measure")
    }
    @Test fun adjacentGlideIsMeasuredLateAndCumulativeTravelIsBounded() {
        val extraction = ModalTrajectoryExtractor().extract(report(listOf(139.0, 137.0, 135.0).map { listOf(peak(it)) }))
        assertNull(extraction.rejection)
        assertEquals(135.0, extraction.trajectories.single().hz)
        assertTrue(extraction.trajectories.single().travelCents in 49.0..58.0)
        // Three windows, each step < 35, total variation > 70 is impossible for a 3-node monotonic path;
        // separately test a tighter configurable cumulative bound, including direction reversal.
        val constrained = ModalTrajectoryExtractor(ModalRules(cumulativeCents = 40.0))
        assertEquals(ModalRejection.TRAJECTORY_LOST, constrained.extract(report(listOf(139.0, 137.0, 135.0).map { listOf(peak(it)) })).rejection)
        assertEquals(ModalRejection.TRAJECTORY_LOST, constrained.extract(report(listOf(139.0, 137.0, 139.0).map { listOf(peak(it)) })).rejection)
    }
    @Test fun lateEntryAndWeakInitialCompetitorRemainCandidates() {
        val late = ModalTrajectoryExtractor().extract(report(listOf(emptyList(), listOf(peak(184.0)), listOf(peak(183.0)))))
        assertNull(late.rejection)
        assertEquals(1, late.trajectories.single().firstWindow)
        val weak = ModalTrajectoryExtractor().extract(report(List(3) { listOf(peak(135.0), peak(184.0, .02, eligible = false)) }))
        assertEquals(2, weak.trajectories.size)
        assertNull(weak.rejection)
    }
    @Test fun crossingOrReusedNodeAbstainsInsteadOfMerging() {
        val crossing = report(listOf(listOf(peak(180.0), peak(184.0)), listOf(peak(182.0)), listOf(peak(181.0), peak(183.0))))
        assertEquals(ModalRejection.COMPETING_MODES, ModalTrajectoryExtractor().extract(crossing).rejection)
        val sharing = report(listOf(listOf(peak(184.0)), listOf(peak(184.0)), listOf(peak(182.0), peak(186.0))))
        assertEquals(ModalRejection.COMPETING_MODES, ModalTrajectoryExtractor().extract(sharing).rejection)
    }
    @Test fun missingLateWindowLowNoiseEvidenceAndSaturationAreDistinct() {
        val extractor = ModalTrajectoryExtractor()
        assertEquals(ModalRejection.LOW_SIGNAL, extractor.extract(report(listOf(listOf(peak(184.0)), listOf(peak(184.0)), emptyList()))).rejection)
        assertEquals(ModalRejection.TRAJECTORY_LOST, extractor.extract(report(listOf(emptyList(), emptyList(), listOf(peak(184.0))))).rejection)
        assertEquals(ModalRejection.LOW_SIGNAL, extractor.extract(report(List(3) { listOf(peak(184.0, noise = 2.0)) })).rejection)
        assertEquals(ModalRejection.SATURATION, extractor.extract(steady().copy(clippedFraction = .01)).rejection)
    }
    @Test fun familyUsesRepeatedEdgeContrastNotFirstOrStrongestPeakAndSeriesIsSeparate() {
        var latest = ModalDisplay()
        val lines = mutableListOf<String>()
        val engine = ModalDiagnostic({ lines.add(it) }, { latest = it })
        // Without preparation even a single convincing resonance must not seed a family.
        repeat(5) { engine.accept(steady()) }
        assertNull(latest.familyHz); assertFalse(latest.ready)
        prepare(engine)
        assertEquals(184.0, latest.familyHz!!, 1e-9)
        assertEquals(0, latest.count); assertFalse(latest.ready)
        repeat(3) { engine.accept(steady(fraction = .2, otherFraction = .7)) }
        assertTrue(latest.ready); assertEquals(184.0, latest.stableHz)
        // The old family is missing: no octave substitution, old stable becomes informational.
        engine.accept(report(List(3) { listOf(peak(368.0)) }))
        assertEquals(ModalRejection.FAMILY_MISSING, latest.rejection)
        assertFalse(latest.ready); assertEquals(184.0, latest.stableHz); assertEquals(0, latest.count)
        engine.accept(steady())
        assertFalse(latest.ready); assertEquals(1, latest.count)
        assertTrue(lines.any { "contrastLower=" in it && "MODAL FamilyCandidate" in it })
    }
    @Test fun preparationSeparatesWithinPositionStabilityFromRealDifferencesBetweenLugs() {
        var latest = ModalDisplay()
        val engine = ModalDiagnostic({}, { latest = it })
        for (position in listOf("edge1", "edge2", "center")) {
            engine.command(position)
            repeat(3) { engine.accept(if (position == "center") steady(fraction = .15, otherFraction = .7)
                else steady(hz = if (position == "edge2") 191.0 else 184.0)) }
        }
        engine.command("measure")
        assertNotNull(latest.familyHz)
        assertTrue(latest.familyHz!! in 184.0..191.0)
    }
    @Test fun preparationWithoutContrastOrWithTiedCandidatesDoesNotLock() {
        var latest = ModalDisplay()
        val engine = ModalDiagnostic({}, { latest = it })
        for (position in listOf("edge1", "edge2", "center")) {
            engine.command(position); repeat(3) { engine.accept(steady()) }
        }
        engine.command("measure")
        assertNull(latest.familyHz)
        engine.command("reset_family")
        for (position in listOf("edge1", "edge2", "center")) {
            engine.command(position)
            repeat(3) { engine.accept(steady(fraction = if (position == "center") .1 else .4, otherFraction = if (position == "center") .1 else .4)) }
        }
        engine.command("measure")
        assertNull(latest.familyHz); assertFalse(latest.ready)
    }
    @Test fun sameHeadLugReturnPreservesFamilyAndNewPassOrHeadClearsIt() {
        var latest = ModalDisplay()
        val engine = ModalDiagnostic({}, { latest = it })
        prepare(engine)
        for ((lug, hz) in listOf(0 to 184.0, 1 to 191.0, 0 to 184.0)) {
            engine.context("batter:1", lug)
            assertEquals(184.0, latest.familyHz!!, 1e-9)
            assertEquals(0, latest.count)
            repeat(3) { engine.accept(steady(hz)) }
            assertTrue(latest.ready); assertEquals(hz, latest.stableHz)
        }
        engine.context("batter:2", 0)
        assertNull(latest.familyHz); assertFalse(latest.ready)
        engine.context("resonant:1", 0)
        assertEquals(listOf(0, 0, 0), latest.preparationCounts)
    }
    private fun pcm(hz: Double, glide: Double = 0.0, other: Boolean = false, clip: Boolean = false): List<Float> =
        List(2560) { i ->
            val t = i / 8000.0
            val signal = .3 * exp(-7 * t) * sin(2 * PI * (hz * t + .5 * glide * t * t)) +
                if (other) (.008 + .12 * (t / .16).coerceIn(0.0, 1.0)) * exp(-4 * t) * sin(2 * PI * 184 * t) else 0.0
            (if (clip) (signal * 10).coerceIn(-1.0, 1.0) else signal).toFloat()
        }
    private fun analyze(samples: List<Float>): ImpactDiagnostic {
        var report: ImpactDiagnostic? = null
        TomStrikeAnalyzer(lugAnalysisParameters(), diagnostic = { report = it }).evaluateImpact(samples, 8000, 0, 1)
        return report!!
    }
    @Test fun injectedChirpUsesRealFftAndLatePhase() {
        val report = analyze(pcm(141.625, -31.25))
        val extracted = ModalTrajectoryExtractor().extract(report)
        assertNull(extracted.rejection, report.toString())
        assertEquals(135.0, extracted.trajectories.single().hz, .6)
        assertTrue(extracted.trajectories.single().travelCents in 45.0..65.0)
    }
    @Test fun injectedWeakConcurrentLateModeIsNotDiscardedByAEligibility() {
        val report = analyze(pcm(135.0, other = true))
        val extracted = ModalTrajectoryExtractor().extract(report)
        assertNull(extracted.rejection)
        assertTrue(extracted.trajectories.any { abs(it.hz - 184.0) < 1 })
        assertTrue(extracted.trajectories.any { abs(it.hz - 135.0) < 1 })
    }
    @Test fun injectedCrossingAndDisappearingModeDoNotBecomeAStableTrajectory() {
        val crossing = List(2560) { i ->
            val t = i / 8000.0
            (.2 * exp(-7 * t) * (sin(2 * PI * (170 * t + 50 * t * t)) + sin(2 * PI * (200 * t - 50 * t * t)))).toFloat()
        }
        assertNotNull(ModalTrajectoryExtractor().extract(analyze(crossing)).rejection, analyze(crossing).windows.toString())
        val disappearing = pcm(184.0).mapIndexed { i, value -> if (i > 1120) 0f else value }
        assertNotNull(ModalTrajectoryExtractor().extract(analyze(disappearing)).rejection)
        var state = 739
        val noise = List(2560) {
            state = state * 1664525 + 1013904223
            (((state ushr 8) / 16777216.0 - .5) * .3).toFloat()
        }
        assertEquals(ModalRejection.LOW_SIGNAL, ModalTrajectoryExtractor().extract(analyze(noise)).rejection)
    }
    @Test fun injected700HzIsRealAndClippingOrSilenceCannotGiveBReading() {
        val extractor = ModalTrajectoryExtractor()
        assertEquals(700.0, extractor.extract(analyze(pcm(700.0))).trajectories.single().hz, .5)
        assertEquals(ModalRejection.SATURATION, extractor.extract(analyze(pcm(135.0, clip = true))).rejection)
        assertEquals(ModalRejection.LOW_SIGNAL, extractor.extract(analyze(List(2560) { 0f })).rejection)
    }
}
