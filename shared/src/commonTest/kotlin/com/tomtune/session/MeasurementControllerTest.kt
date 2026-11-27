package com.tomtune.session

import com.tomtune.contracts.*
import com.tomtune.audio.*
import com.tomtune.tuning.lugAnalysisParameters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlin.test.*
import kotlin.math.*

@OptIn(ExperimentalCoroutinesApi::class)
class MeasurementControllerTest {
    @Test fun stoppingDiscardsQueuedPcmAndLateCallbacks() = runTest {
        var releases = 0
        val controller = MeasurementController({ releases++ }, StandardTestDispatcher(testScheduler))
        lateinit var oldSink: PcmSink
        controller.start { oldSink = it }
        oldSink.onPcm(attack())
        controller.stop()
        val stopped = controller.state.value
        oldSink.onPcm(attack())
        oldSink.onIssue(CaptureIssue.Interrupted)
        runCurrent()
        assertEquals(stopped, controller.state.value)
        assertFalse(controller.state.value.listening)
        assertTrue(releases >= 2)
        controller.dispose()
    }
    @Test fun resumeAcceptsFreshStrikeAndIgnoresOldSessionFault() = runTest {
        val controller = MeasurementController({}, StandardTestDispatcher(testScheduler))
        lateinit var oldSink: PcmSink
        lateinit var freshSink: PcmSink
        controller.start { oldSink = it }
        controller.start { freshSink = it }
        oldSink.onIssue(CaptureIssue.PermissionDenied)
        freshSink.onPcm(attack())
        runCurrent()
        assertTrue(controller.state.value.event is StrikeEvent.Detected)
        assertTrue(controller.state.value.listening)
        assertNull(controller.state.value.issue)
        controller.dispose()
    }
    @Test fun overrunIsExplicitAndDoesNotPublishStaleFrequency() = runTest {
        val controller = MeasurementController({}, StandardTestDispatcher(testScheduler))
        lateinit var sink: PcmSink
        controller.start { sink = it }
        repeat(33) { sink.onPcm(PcmBlock(FloatArray(480), 48000, it * 480L)) }
        runCurrent()
        assertEquals(CaptureIssue.Overrun, controller.state.value.issue)
        assertFalse(controller.state.value.listening)
        assertNull(controller.state.value.event)
        controller.dispose()
    }
    @Test fun backgroundAlwaysReleasesCaptureEvenAfterOverrun() = runTest {
        var releases = 0
        val controller = MeasurementController({ releases++ }, StandardTestDispatcher(testScheduler))
        lateinit var sink: PcmSink
        controller.start { sink = it }
        repeat(33) { sink.onPcm(PcmBlock(FloatArray(480), 48000, it * 480L)) }
        assertEquals(CaptureIssue.Overrun, controller.state.value.issue)
        val before = releases
        controller.interrupt()
        assertEquals(before + 1, releases)
        assertEquals(CaptureIssue.Overrun, controller.state.value.issue)
        runCurrent()
        controller.dispose()
    }
    @Test fun modalCommandsAndCaptureGenerationsKeepFamilyButNeverAnOldLugSeries() = runTest {
        val lines = mutableListOf<String>()
        var modal = ModalDisplay()
        var tick = 0L
        val controller = MeasurementController({}, StandardTestDispatcher(testScheduler),
            diagnosticTrace = { _, detail -> lines.add(detail) }, diagnosticClockNanos = { ++tick * 1000 },
            enableModalDiagnostic = true, onModal = { _, value -> modal = value })
        lateinit var sink: PcmSink
        var frame = 0L
        fun start(context: String, lug: Int) {
            frame = 0
            controller.start(lugAnalysisParameters(), context, lug) { sink = it }
        }
        suspend fun strike(position: ModalPosition) {
            repeat(200) { offset ->
                sink.onPcm(PcmBlock(ModalPcmFixture.block(position, offset * 80, 80, 8000), 8000, frame))
                frame += 80; runCurrent()
            }
        }
        start("batter:1", 0)
        for (position in ModalPosition.entries.take(3)) {
            controller.debugCommand(position.name.lowercase()); runCurrent()
            repeat(3) { strike(position) }
        }
        controller.debugCommand("measure"); runCurrent()
        assertNotNull(modal.familyHz)
        repeat(3) { strike(ModalPosition.MEASURE) }
        assertTrue(modal.ready)
        val stale = sink
        start("batter:1", 1)
        stale.onPcm(attack()); stale.onIssue(CaptureIssue.Interrupted)
        controller.debugCommand("cue"); runCurrent()
        assertNotNull(modal.familyHz); assertEquals(0, modal.count); assertFalse(modal.ready)
        assertTrue(controller.state.value.listening)
        start("resonant:1", 0)
        controller.debugCommand("cue"); runCurrent()
        assertNull(modal.familyHz)
        assertEquals(listOf(0, 0, 0), modal.preparationCounts)
        assertTrue(lines.any { "ACQ Command command=cue" in it })
        assertFalse(lines.any { "QueueOverflow" in it })
        controller.dispose()
    }
    private fun attack() = PcmBlock(FloatArray(12000) { i ->
        val t = i / 48000.0 - .1
        if (t < 0) 0f else (.3 * exp(-7 * t) * sin(2 * PI * 185 * t)).toFloat()
    }, 48000, 0)
}
