package com.tomtune.audio

import com.tomtune.tuning.lugAnalysisParameters
import kotlin.math.*
import kotlin.test.*

class ModalQualityTest {
    private fun analyze(samples: List<Float>): ImpactDiagnostic {
        var diagnostic: ImpactDiagnostic? = null
        TomStrikeAnalyzer(lugAnalysisParameters(), diagnostic = { diagnostic = it }).evaluateImpact(samples, 8000, 0, 1)
        return diagnostic!!
    }
    private fun signal(mode: Double, competitor: Double, amplitude: Double = .3, other: Double = .03) = List(2560) { i ->
        val t = i / 8000.0
        (exp(-7*t) * (amplitude * sin(2*PI*mode*t) + other * sin(2*PI*competitor*t))).toFloat()
    }
    @Test fun injectedClearCandidateSurvivesAnIndependentWidePeak() {
        val pcm = List(2560) { i ->
            val t = i / 8000.0
            (exp(-7*t) * (.3*sin(2*PI*184*t) + .08*sin(2*PI*494*t) + .08*sin(2*PI*506*t))).toFloat()
        }
        val report = analyze(pcm)
        assertTrue(report.windows.flatMap { it.peaks }.any { it.hz > 400 && it.widthHz > 18 }, "Control must actually include a broad rival")
        val extraction = ModalTrajectoryExtractor().extract(report)
        assertNull(extraction.rejection)
        assertTrue(extraction.trajectories.any { abs(it.hz - 184) < .6 })
        assertTrue(extraction.issues.any { it.hz > 400 })
    }
    @Test fun injectedMergingNearCandidateAbstainsLocallyButIndependent700Survives() {
        val pcm = List(2560) { i ->
            val t = i / 8000.0
            (exp(-7*t) * (.2*sin(2*PI*(170*t+50*t*t)) + .2*sin(2*PI*(200*t-50*t*t)) + .15*sin(2*PI*700*t))).toFloat()
        }
        val extraction = ModalTrajectoryExtractor().extract(analyze(pcm))
        assertTrue(extraction.trajectories.none { it.hz in 160.0..210.0 })
        assertTrue(extraction.issues.any { it.hz in 160.0..210.0 && it.reason in setOf(ModalCandidateReason.UNRESOLVED_ENTRY, ModalCandidateReason.NEARBY_RESONANCE, ModalCandidateReason.BRANCH_OR_SHARED_PEAK) })
        assertTrue(extraction.trajectories.any { abs(it.hz - 700) < .6 })
    }
    private fun preparation(center: ImpactDiagnostic): Map<ModalPosition, List<ModalObservation>> {
        val edge = analyze(signal(184.0, 135.0))
        fun observation(r: ImpactDiagnostic) = ModalObservation(r, ModalTrajectoryExtractor().extract(r))
        return mapOf(ModalPosition.EDGE1 to List(3) { observation(edge) },
            ModalPosition.EDGE2 to List(3) { observation(edge) }, ModalPosition.CENTER to List(3) { observation(center) })
    }
    @Test fun injectedWeakUnresolvedCenterOnGoodCaptureUsesPositiveUpperBound() {
        // Known generator: the border mode remains present but falls below the peak observation floor.
        val center = analyze(signal(184.0, 135.0, amplitude = .001, other = .3))
        assertTrue(ModalTrajectoryExtractor().extract(center).captureUsable)
        assertTrue(ModalTrajectoryExtractor().extract(center).trajectories.none { abs(it.hz - 184) < 2 })
        val decision = ModalFamilyEvaluator().evaluate(preparation(center))
        assertEquals(184.0, decision.frequencyHz!!, .6)
        val candidate = decision.candidates.single { it.lowHz in 182.0..186.0 }
        val central = candidate.positions.last()
        assertEquals("unresolved_with_energy_enclosure", central.centreState)
        assertTrue(central.energy!!.upper > 0.0)
        assertTrue(central.energy.upper < .1)
        assertTrue(candidate.contrastLower!! >= 1.5)
    }
    @Test fun injectedBadCenterCannotMasqueradeAsZeroEnergy() {
        var random = 1729
        val noise = List(2560) {
            random = random * 1664525 + 1013904223
            (((random ushr 8) / 16777216.0 - .5) * .3).toFloat()
        }
        val center = analyze(noise)
        assertFalse(ModalTrajectoryExtractor().extract(center).captureUsable)
        val decision = ModalFamilyEvaluator().evaluate(preparation(center))
        assertNull(decision.frequencyHz)
        assertTrue(decision.candidates.all { "CENTER_capture_insufficient" in it.reasons })
        assertTrue(decision.candidates.all { it.positions.last().energy == null })
    }
    @Test fun boundedContrastMarginSelectsNeitherFirstNorMostPowerfulEdgePeakByDefault() {
        fun impact(center: Boolean, equalContrast: Boolean = false): ImpactDiagnostic {
            val first = if (!center) .6 else if (equalContrast) .15 else .15
            val second = if (!center) .3 else if (equalContrast) .075 else .01
            val peaks = listOf(184.0 to first, 311.0 to second).map { (hz, fraction) ->
                DiagnosticPeak(hz, fraction * 100, 0.0, true, 100.0, fraction, 12.0)
            }
            val cells = if (!center) emptyList() else listOf(
                DiagnosticEnergyCell(55.0, 150.0, 1 - first - second), DiagnosticEnergyCell(150.0, 175.0, 0.0),
                DiagnosticEnergyCell(175.0, 193.0, first), DiagnosticEnergyCell(193.0, 300.0, 0.0),
                DiagnosticEnergyCell(300.0, 320.0, second), DiagnosticEnergyCell(320.0, 900.0, 0.0))
            val base = analyze(signal(184.0, 311.0))
            return base.copy(windows = List(3) { DiagnosticWindow(.020 + it * .064, .9, peaks, cells) })
        }
        fun prepare(equal: Boolean): Map<ModalPosition, List<ModalObservation>> = ModalPosition.entries.take(3).associateWith { pos ->
            List(3) { impact(pos == ModalPosition.CENTER, equal).let { ModalObservation(it, ModalTrajectoryExtractor().extract(it)) } }
        }
        val distinct = ModalFamilyEvaluator().evaluate(prepare(false))
        assertEquals(311.0, distinct.frequencyHz!!, .001)
        assertNull(ModalFamilyEvaluator().evaluate(prepare(true)).frequencyHz)
    }
    @Test fun legacyComplementDoesNotDoubleSubtractOverlappingPeakMasses() {
        val peaks = listOf(100.0 to .7, 101.0 to .6, 350.0 to .1).map { (hz, mass) ->
            DiagnosticPeak(hz, 1.0, 0.0, true, 100.0, mass, 12.0)
        }
        val bound = ModalEnergyBounds.bound(DiagnosticWindow(.148, .8, peaks), 180.0, 210.0)
        assertEquals(.2, bound.upper, 1e-10)
        assertEquals(0.0, bound.lower)
        assertTrue(bound.upper > 0)
    }
    @Test fun inconsistentLegacyMassesCannotCertifyAbsence() {
        val peaks = listOf(100.0, 350.0).map { DiagnosticPeak(it, 1.0, 0.0, true, 100.0, .8, 12.0) }
        val bound = ModalEnergyBounds.bound(DiagnosticWindow(.148, .8, peaks), 180.0, 210.0)
        assertEquals(1.0, bound.upper)
        assertEquals("inconsistent_legacy_masses", bound.source)
    }
    @Test fun incompleteCentralCellsAreNotEvidenceOfAbsence() {
        val bound = ModalEnergyBounds.bound(DiagnosticWindow(.148, .8, emptyList(),
            listOf(DiagnosticEnergyCell(55.0, 100.0, 1.0))), 170.0, 200.0)
        assertEquals(1.0, bound.upper)
        assertEquals("invalid_energy_cells", bound.source)
    }
}
