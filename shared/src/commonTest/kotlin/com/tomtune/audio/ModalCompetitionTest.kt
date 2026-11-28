package com.tomtune.audio

import com.tomtune.contracts.*
import kotlin.test.*

/** Decision metadata controls, not recordings or physical PCM replay. */
class ModalCompetitionTest {
    private fun impact(hz: Double, width: Double = 12.0, center: Boolean = false): ImpactDiagnostic {
        val peaks = listOf(DiagnosticPeak(hz, 100.0, 0.0, true, 100.0, if (center) .05 else .8, width)) +
            if (center) listOf(DiagnosticPeak(300.0, 100.0, 0.0, true, 100.0, .9, 12.0)) else emptyList()
        return ImpactDiagnostic(1, 0, 8000, .1, .5, 0.0,
            List(3) { DiagnosticWindow(.020 + .064 * it, .9, peaks) }, emptyList(), "synthetic_metadata", null,
            StrikeEvent.Rejected(1, .32, RejectionReason.Noise))
    }
    private fun observation(report: ImpactDiagnostic) = ModalObservation(report, ModalTrajectoryExtractor().extract(report))
    private fun preparation() = mapOf(
        ModalPosition.EDGE1 to listOf(124.9, 125.0, 125.2).map { observation(impact(it)) },
        ModalPosition.EDGE2 to listOf(124.9, 125.0, 125.2).map { observation(impact(it)) },
        ModalPosition.CENTER to List(3) { observation(impact(125.0, center = true)) })

    @Test fun broadPeakCrossingObservedBoundDoesNotChangePreparationOrMeasurementVerdict() {
        val clean = preparation()
        assertNotNull(ModalFamilyEvaluator().evaluate(clean).frequencyHz)
        for (hz in listOf(125.00, 125.25)) {
            val broad = impact(hz, width = 20.0)
            val observations = clean + (ModalPosition.EDGE1 to (clean.getValue(ModalPosition.EDGE1) + observation(broad)))
            val decision = ModalFamilyEvaluator().evaluate(observations)
            assertNull(decision.frequencyHz)
            assertEquals(124.9, decision.candidates.single().lowHz)
            assertEquals(125.2, decision.candidates.single().highHz)
            assertEquals(1, decision.candidates.single().positions[0].ambiguousObservations)
            assertContains(decision.candidates.single().edgeReasons, "EDGE1_candidate_unresolved")
            var display = ModalDisplay()
            val modal = ModalDiagnostic({}, { display = it })
            clean.forEach { (position, rows) ->
                modal.command(position.name.lowercase()); rows.forEach { modal.accept(it.impact) }
            }
            modal.command("measure")
            assertNotNull(display.familyHz)
            modal.accept(broad)
            assertEquals(ModalRejection.COMPETING_MODES, display.rejection)
            assertFalse(display.ready)
        }
    }

    @Test fun commonRuleUsesSpectralResolutionAsWellAsFrequencyProximity() {
        val rule = ModalCompetition()
        fun issue(hz: Double, halfWidth: Double = 6.0) = ModalCandidateIssue(hz, 0, ModalCandidateReason.WIDE_PEAK, halfWidth)
        assertTrue(rule.concerns(issue(125.25), 124.9, 125.2))
        assertTrue(rule.concerns(issue(143.0, 20.0), 124.9, 125.2), "Wide support reaches family beyond 180 cents")
        assertFalse(rule.concerns(issue(365.0, 20.0), 124.9, 125.2), "Independent remote peak must stay independent")
        assertFalse(rule.concerns(ModalCandidateIssue(125.0, 2, ModalCandidateReason.NO_LATE_CONTINUITY), 125.0))
    }

    @Test fun exploratoryEdgeComparisonSurvivesMissingOrUnfavourableCentralContrast() {
        val noCenter = ModalFamilyEvaluator().evaluate(preparation() - ModalPosition.CENTER)
        assertNull(noCenter.frequencyHz)
        val edge = noCenter.candidates.single()
        assertEquals("repeatable_edges_exploratory", edge.edgeStatus)
        assertEquals(0.0, edge.edgeDifferenceCents)
        assertTrue(edge.edgeReasons.isEmpty())
        assertContains(edge.contrastReasons, "CENTER_capture_insufficient")
        val sameEverywhere = preparation() + (ModalPosition.CENTER to List(3) { observation(impact(125.0)) })
        val unfavourable = ModalFamilyEvaluator().evaluate(sameEverywhere)
        assertNull(unfavourable.frequencyHz)
        assertTrue(unfavourable.candidates.single().edgeReasons.isEmpty())
        assertContains(unfavourable.candidates.single().contrastReasons, "contrast_not_edge_prominent")
    }
}
