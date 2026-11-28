package com.tomtune.audio

import com.tomtune.contracts.*
import com.tomtune.tuning.lugAnalysisParameters
import java.io.File
import kotlin.test.*

class ModalReplayTest {
    @Test fun preparationThenTwoGainBlocksAndLugReturnUseSamePcmWithoutChangingA() {
        for (rate in listOf(8000, 48000)) {
            val lines = mutableListOf<String>()
            var display = ModalDisplay()
            val modal = ModalDiagnostic({ lines.add(it) }, { display = it })
            modal.context("batter:1", 0)
            var comparison = LugDiagnosticComparison(modal) { lines.add(it) }
            var a = TomStrikeAnalyzer(lugAnalysisParameters())
            var frame = 0L
            fun strike(position: ModalPosition, gain: Double = .4, lug: Int = 0): List<StrikeEvent> {
                val result = mutableListOf<StrikeEvent>()
                repeat(200) { offset ->
                    val block = PcmBlock(ModalPcmFixture.block(position, offset * (rate / 100), rate / 100, rate, gain, lug), rate, frame)
                    val reference = a.accept(block)
                    val actual = comparison.accept(block)
                    assertEquals(reference, actual, "B must never change A events")
                    result.addAll(actual)
                    frame += block.samples.size
                }
                return result
            }
            for (position in ModalPosition.entries.take(3)) {
                modal.command(position.name.lowercase())
                repeat(3) { strike(position) }
            }
            modal.command("measure")
            assertNotNull(display.familyHz, lines.filter { "MODAL" in it }.joinToString("\n"))
            assertEquals(184.0, display.familyHz!!, .7)
            for ((name, gain) in listOf("light" to .4, "firm" to .9)) {
                modal.resetSeries()
                var aEstimates = 0
                var aRejections = 0
                var firstStable: Int? = null
                repeat(10) { ordinal ->
                    val events = strike(ModalPosition.MEASURE, gain)
                    assertEquals(1, events.filterIsInstance<StrikeEvent.Detected>().size)
                    aEstimates += events.filterIsInstance<StrikeEvent.Estimate>().size
                    aRejections += events.filterIsInstance<StrikeEvent.Rejected>().size
                    if (display.ready && firstStable == null) firstStable = ordinal + 1
                    assertEquals(184.0, display.hz!!, 1.0)
                }
                assertEquals(3, firstStable)
                lines.add("RESULT source=injected rate=$rate block=$name played=10 aEstimates=$aEstimates aRejected=$aRejections bFirstStable=$firstStable bStableHz=${display.stableHz} acousticIdentity=synthetic_known_184")
            }
            for (lug in listOf(1, 0)) {
                modal.context("batter:1", lug)
                comparison = LugDiagnosticComparison(modal) { lines.add(it) }; a = TomStrikeAnalyzer(lugAnalysisParameters()); frame = 0
                repeat(3) { strike(ModalPosition.MEASURE, .4, lug) }
                assertTrue(display.ready)
                assertEquals(184.0 + lug * 3, display.stableHz!!, 1.0)
            }
            System.getenv("TOMTUNE_MODAL_OUTPUT")?.let { directory ->
                File(directory).apply { mkdirs() }.resolve("modal-injected-$rate.log").writeText(lines.joinToString("\n") + "\n")
            }
            lines.filter { it.startsWith("RESULT") }.forEach(::println)
            assertFalse(lines.any { "config=lot0 " in it || "config=band80_700 " in it || "phase=paired " in it })
        }
    }
    @Test fun optionalHistoricalComparisonsPreserveAllAEvents() {
        for (historical in listOf(false, true)) {
            val lines = mutableListOf<String>()
            val modal = ModalDiagnostic({ lines.add(it) })
            val comparison = LugDiagnosticComparison(modal, historical) { lines.add(it) }
            val plain = TomStrikeAnalyzer(lugAnalysisParameters())
            for (offset in 0 until 400) {
                val block = PcmBlock(ModalPcmFixture.block(ModalPosition.MEASURE, offset % 200 * 80, 80, 8000), 8000, offset * 80L)
                assertEquals(plain.accept(block), comparison.accept(block))
            }
            assertEquals(plain.finish(), comparison.finish())
            assertTrue(lines.any { "MODAL Selection" in it })
            assertEquals(historical, lines.any { "config=lot0 " in it })
            assertEquals(historical, lines.any { "config=band80_700 " in it })
            assertEquals(historical, lines.any { "phase=paired " in it })
        }
    }
    @Test fun cueWithoutImpactStillHasBoundedPreAndPostMetadataAndInFlightCalibrationIsIgnored() {
        val lines = mutableListOf<String>()
        val engine = ModalDiagnostic({ lines.add(it) })
        val comparison = LugDiagnosticComparison(engine) { lines.add(it) }
        // 10 seconds of silence: only 60 metadata hops retained until a top, no PCM exported.
        repeat(1000) { comparison.accept(PcmBlock(FloatArray(80), 8000, it * 80L)) }
        comparison.cue()
        repeat(200) { comparison.accept(PcmBlock(FloatArray(80), 8000, 80000 + it * 80L)) }
        val hops = lines.filter { it.startsWith("ACQ Hop") }
        assertEquals(60, hops.count { "phase=before" in it })
        assertEquals(240, hops.count { "phase=after" in it })
        assertTrue(hops.all { "absolute_threshold" in it })
        assertFalse(lines.any { "NativeDetected" in it })
        comparison.reset(); lines.clear()
        for (i in 0..25) comparison.accept(PcmBlock(ModalPcmFixture.block(ModalPosition.EDGE1, i * 80, 80, 8000), 8000, i * 80L))
        engine.command("center") // current strike began at the edge, cannot count as centre evidence.
        for (i in 26..100) comparison.accept(PcmBlock(ModalPcmFixture.block(ModalPosition.EDGE1, i * 80, 80, 8000), 8000, i * 80L))
        assertTrue(lines.any { "MODAL StaleImpact" in it })
        assertFalse(lines.any { "MODAL Selection" in it })
    }
}
