package com.tomtune.session

import com.tomtune.audio.TomStrikeAnalyzer
import com.tomtune.audio.AnalysisParameters
import com.tomtune.audio.LugDiagnosticComparison
import com.tomtune.audio.ModalDiagnostic
import com.tomtune.audio.ModalDisplay
import com.tomtune.contracts.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class MeasurementState(val listening: Boolean = false, val event: StrikeEvent? = null,
                            val issue: CaptureIssue? = null, val generation: Long = 0)
/** One ordered analysis worker; no PCM is processed on the rendering thread. */
class MeasurementController(
    private val stopCapture: () -> Unit,
    analysisDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val diagnosticTrace: ((Long, String) -> Unit)? = null,
    private val diagnosticClockNanos: () -> Long = { 0L },
    private val enableModalDiagnostic: Boolean = false,
    private val historicalComparison: Boolean = false,
    private val onModal: (Long, ModalDisplay) -> Unit = { _, _ -> },
    private val onEvent: (Long, StrikeEvent) -> Unit = { _, _ -> },
) {
    private data class Work(val generation: Long, val block: PcmBlock?, val parameters: AnalysisParameters,
        val context: String = "", val lug: Int = 0, val command: String? = null, val queuedNanos: Long = 0)
    private val mutableState = MutableStateFlow(MeasurementState())
    val state: StateFlow<MeasurementState> = mutableState
    private val queue = Channel<Work>(32)
    private val scope = CoroutineScope(SupervisorJob() + analysisDispatcher)
    init {
        scope.launch {
            var analyzer: StrikeAnalyzer = TomStrikeAnalyzer()
            var nextFrame: Long? = null
            var rate = 0
            var current = -1L
            var blocks = 0L
            var maximumQueueNanos = 0L
            var maximumProcessingNanos = 0L
            val modal = if (enableModalDiagnostic) ModalDiagnostic(trace = { detail ->
                if (isActiveSession(current)) diagnosticTrace?.invoke(current, "$detail monotonicNanos=${diagnosticClockNanos()}")
            }, display = { value -> if (isActiveSession(current)) onModal(current, value) }) else null
            for (work in queue) {
                if (work.command == "release" || !isActiveSession(work.generation)) {
                    if (current == work.generation) { analyzer.reset(); modal?.resetSeries() }
                    continue
                }
                val started = diagnosticClockNanos()
                if (current != work.generation) {
                    current = work.generation; nextFrame = null
                    blocks = 0; maximumQueueNanos = 0; maximumProcessingNanos = 0
                    analyzer = if (diagnosticTrace != null && work.parameters.requireDecayEvidenceForOctaves)
                        LugDiagnosticComparison(modal, historicalComparison) { detail ->
                            if (isActiveSession(work.generation)) diagnosticTrace.invoke(work.generation, "$detail monotonicNanos=${diagnosticClockNanos()}")
                        } else TomStrikeAnalyzer(work.parameters)
                    modal?.context(work.context, work.lug)
                    modal?.resetSeries()
                }
                if (work.command != null) {
                    if (work.command == "cue") (analyzer as? LugDiagnosticComparison)?.cue()
                    else modal?.command(work.command)
                    diagnosticTrace?.invoke(current, "ACQ Command command=${work.command} active=true processedFrame=$nextFrame monotonicNanos=$started queueMs=${(started - work.queuedNanos) / 1e6}")
                    continue
                }
                val block = work.block ?: continue
                if (nextFrame != null && (nextFrame != block.startFrame || rate != block.sampleRate)) {
                    diagnosticTrace?.invoke(current, "ACQ Gap expectedFrame=$nextFrame receivedFrame=${block.startFrame} expectedRate=$rate receivedRate=${block.sampleRate}")
                    publish(work.generation) { MeasurementState(issue = CaptureIssue.Overrun, generation = work.generation + 1) }
                    continue
                }
                nextFrame = block.startFrame + block.samples.size
                rate = block.sampleRate
                analyzer.accept(block).forEach { event ->
                    if (publish(work.generation) { it.copy(event = event) }) {
                        runCatching { onEvent(work.generation, event) }
                    }
                }
                blocks++
                maximumQueueNanos = maxOf(maximumQueueNanos, started - work.queuedNanos)
                maximumProcessingNanos = maxOf(maximumProcessingNanos, diagnosticClockNanos() - started)
                if (blocks == 1L || blocks % 100 == 0L) diagnosticTrace?.invoke(current,
                    "ACQ Stream active=true blocks=$blocks receivedFrame=$nextFrame rate=$rate queuedAtNanos=${work.queuedNanos} processedAtNanos=$started maxQueueMs=${maximumQueueNanos / 1e6} maxProcessingMs=${maximumProcessingNanos / 1e6}")
            }
        }
    }
    private fun isActiveSession(id: Long) = mutableState.value.let { it.generation == id && it.listening }
    private fun publish(id: Long, change: (MeasurementState) -> MeasurementState): Boolean {
        while (true) {
            val old = mutableState.value
            if (old.generation != id || !old.listening) return false
            if (mutableState.compareAndSet(old, change(old))) return true
        }
    }
    /** Called on the host UI thread, as are stop/dispose. */
    fun start(startCapture: (PcmSink) -> Unit): Long = start(AnalysisParameters(), startCapture)
    fun start(parameters: AnalysisParameters, startCapture: (PcmSink) -> Unit): Long = start(parameters, "", 0, startCapture)
    private var activeParameters = AnalysisParameters()
    private var activeContext = ""
    private var activeLug = 0
    fun debugCommand(command: String) {
        val id = mutableState.value.generation
        if (diagnosticTrace == null || !isActiveSession(id)) return
        if (queue.trySend(Work(id, null, activeParameters, activeContext, activeLug, command, diagnosticClockNanos())).isFailure) {
            diagnosticTrace.invoke(id, "ACQ CommandDropped command=$command reason=queue_full")
            publish(id) { MeasurementState(issue = CaptureIssue.Overrun, generation = id + 1) }
        }
    }
    fun start(parameters: AnalysisParameters, context: String = "", lug: Int = 0, startCapture: (PcmSink) -> Unit): Long {
        stop()
        activeParameters = parameters; activeContext = context; activeLug = lug
        val id = mutableState.value.generation + 1
        mutableState.value = MeasurementState(listening = true, generation = id)
        startCapture(object : PcmSink {
            override fun onPcm(block: PcmBlock) {
                if (!isActiveSession(id)) return
                if (queue.trySend(Work(id, block, parameters, context, lug, queuedNanos = diagnosticClockNanos())).isFailure) {
                    diagnosticTrace?.invoke(id, "ACQ QueueOverflow frame=${block.startFrame} rate=${block.sampleRate}")
                    onIssue(CaptureIssue.Overrun)
                }
            }
            override fun onIssue(issue: CaptureIssue) {
                publish(id) { MeasurementState(issue = issue, generation = id + 1) }
                // Host observes the fault and releases capture on its UI thread.
            }
        })
        return id
    }
    fun stop() {
        val previous = mutableState.value.generation
        mutableState.value = MeasurementState(generation = mutableState.value.generation + 1)
        stopCapture()
        // Release retained PCM on its owning worker, even when no further capture is started.
        queue.trySend(Work(previous, null, activeParameters, command = "release"))
    }
    fun interrupt() {
        val old = mutableState.value
        if (old.listening) {
            mutableState.value = MeasurementState(issue = CaptureIssue.Interrupted, generation = old.generation + 1)
            queue.trySend(Work(old.generation, null, activeParameters, command = "release"))
        }
        stopCapture()
    }
    fun releaseAfterIssue() {
        stopCapture()
        queue.trySend(Work(mutableState.value.generation - 1, null, activeParameters, command = "release"))
    }
    fun dispose() { stop(); queue.close(); scope.cancel() }
}
