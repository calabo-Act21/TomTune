package com.tomtune.audio

import com.tomtune.contracts.*
import com.tomtune.tuning.lugAnalysisParameters
import kotlin.math.abs
import kotlin.math.roundToInt

/** A and B share the native A impact. Historical detectors + union-onset reanalysis are opt-in.
 * No target bias or change to A product events; optional B maintains its own diagnostic family.
 * The ring is trimmed to 400 ms after each block; no PCM leaves this object.
 */
class LugDiagnosticComparison(private val modal: ModalDiagnostic? = null,
    private val historicalComparison: Boolean = false,
    private val trace: (String) -> Unit) : StrikeAnalyzer {
    private val modalRevisions = mutableMapOf<Long, Long>()
    private val hops = ArrayDeque<CaptureHop>()
    private var traceUntil = -1L
    fun cue() {
        traceUntil = (nextFrame ?: 0L) + (rate * 1.2).roundToInt()
        trace("ACQ Cue processedFrame=$nextFrame rate=$rate historyHops=${hops.size} postUntil=$traceUntil")
        hops.forEach { traceHop(it, "before") }
    }
    private fun traceHop(h: CaptureHop, phase: String) {
        trace("ACQ Hop phase=$phase startFrame=${h.startFrame} endFrame=${h.endFrame} rate=${h.rate} rms=${h.rms} peak=${h.peak} clippedFraction=${h.clippedFraction} noise=${h.noise} envelope=${h.envelope} armedBefore=${h.armedBefore} armedAfter=${h.armedAfter} blocker=${h.blocker}")
    }
    private data class Impact(val id: Long, var frame: Long, val native: MutableMap<String, Long> = mutableMapOf())
    private val configurations = linkedMapOf(
        "current" to lugAnalysisParameters(),
    ).apply {
        if (historicalComparison) {
            put("lot0", AnalysisParameters())
            put("band80_700", lugAnalysisParameters().copy(minHz = 80.0, maxHz = 700.0))
        }
    }
    private var ordinal = 0L
    private var rate = 0
    private var nextFrame: Long? = null
    private var bufferStart = 0L
    private val buffer = ArrayDeque<Float>()
    private val impacts = mutableListOf<Impact>()
    private val nativeIds = mutableMapOf<Pair<String, Long>, Long>()
    private val analyzers = configurations.mapValues { (name, params) ->
        TomStrikeAnalyzer(params, diagnostic = { report ->
            if (name == "current" && modal != null) {
                if (modalRevisions.remove(report.strikeId) == modal.revision) modal.accept(report)
                else trace("MODAL StaleImpact strike=${report.strikeId} reason=preparation_or_context_changed")
            }
            val impactId = nativeIds.remove(name to report.strikeId)
            report.traceLines(includeSpectralEvidence = name == "current" && modal != null).forEach { detail ->
                trace("CMP phase=native config=$name impact=$impactId nativeStrike=${report.strikeId} frame=${report.frame} rate=${report.rate} $detail")
            }
        }, onset = { onset ->
            if (name == "current" && modal != null) modalRevisions[onset.strikeId] = modal.revision
            val impact = impacts.firstOrNull { abs(it.frame - onset.frame) <= onset.rate * .040 }
                ?: Impact(++ordinal, onset.frame).also { impacts.add(it) }
            impact.frame = minOf(impact.frame, onset.frame)
            impact.native[name] = onset.frame
            nativeIds[name to onset.strikeId] = impact.id
            trace("CMP NativeDetected config=$name impact=${impact.id} nativeStrike=${onset.strikeId} frame=${onset.frame} rate=${onset.rate} rms5ms=${onset.rms} peak5ms=${onset.peak} noise=${onset.noise} envelope=${onset.envelope}")
        }, captureDiagnostic = if (name == "current") { hop ->
            hops.addLast(hop)
            while (hops.size > 60) hops.removeFirst()
            if (hop.endFrame <= traceUntil) traceHop(hop, "after")
        } else null)
    }
    override fun accept(block: PcmBlock): List<StrikeEvent> {
        if (nextFrame != null && (nextFrame != block.startFrame || rate != block.sampleRate)) {
            trace("CMP Reset reason=pcm_discontinuity"); reset()
        }
        if (nextFrame == null) { bufferStart = block.startFrame; rate = block.sampleRate }
        if (historicalComparison) buffer.addAll(block.samples.toList())
        nextFrame = block.startFrame + block.samples.size
        val results = analyzers.mapValues { (_, analyzer) -> analyzer.accept(block) }
        completeImpacts()
        val keepFrom = nextFrame!! - (rate * .40).roundToInt()
        while (bufferStart < keepFrom && buffer.isNotEmpty()) { buffer.removeFirst(); bufferStart++ }
        return results.getValue("current")
    }
    private fun completeImpacts() {
        val count = (rate * .32).toInt()
        val completed = impacts.filter { it.frame + count <= nextFrame!! }
        for (impact in completed) {
            trace("CMP Impact impact=${impact.id} frame=${impact.frame} rate=$rate pcmSeconds=${impact.frame.toDouble()/rate} " +
                configurations.keys.joinToString(" ") { "$it=${impact.native[it] ?: "missed"}" })
            if (!historicalComparison) continue
            val offset = (impact.frame - bufferStart).toInt()
            if (offset < 0 || offset + count > buffer.size) {
                trace("CMP Incomplete impact=${impact.id} frame=${impact.frame} reason=buffer_gap")
                continue
            }
            val samples = (offset until offset + count).map { buffer[it] }
            configurations.forEach { (name, params) ->
                TomStrikeAnalyzer(params, diagnostic = { report ->
                    report.traceLines().forEach { detail ->
                        trace("CMP phase=paired config=$name impact=${impact.id} frame=${impact.frame} rate=$rate $detail")
                    }
                }).evaluateImpact(samples, rate, impact.frame, impact.id)
            }
        }
        impacts.removeAll(completed.toSet())
    }
    override fun finish(): List<StrikeEvent> {
        val events = analyzers.mapValues { (_, a) -> a.finish() }.getValue("current")
        impacts.forEach { trace("CMP Incomplete impact=${it.id} frame=${it.frame} reason=end_before_320ms") }
        impacts.clear(); nativeIds.clear(); buffer.clear()
        return events
    }
    override fun reset() {
        analyzers.values.forEach { it.reset() }; hops.clear(); modalRevisions.clear(); traceUntil = -1L
        impacts.clear(); nativeIds.clear(); buffer.clear(); bufferStart = 0; nextFrame = null; rate = 0; ordinal = 0
    }
}
