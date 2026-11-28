package com.tomtune.audio

import com.tomtune.contracts.*
import kotlin.math.*

/** Feasibility parameters only: calibrate on physical toms before product use. */
data class AnalysisParameters(
    val minHz: Double = 80.0,
    val maxHz: Double = 700.0,
    val onsetRms: Double = 0.018,
    val noiseRatio: Double = 5.0,
    val analysisSeconds: Double = 0.32,
    val rearmSeconds: Double = 0.40,
    val clippingLevel: Float = 0.985f,
    val clippingFraction: Double = 0.005,
    val requireDecayEvidenceForOctaves: Boolean = false,
)

/** Streaming mono analyzer; call from one analysis worker, never the render thread. No target bias. */
class TomStrikeAnalyzer(private val parameters: AnalysisParameters = AnalysisParameters(),
    private val diagnostic: ((ImpactDiagnostic) -> Unit)? = null,
    private val onset: ((OnsetDiagnostic) -> Unit)? = null,
    private val captureDiagnostic: ((CaptureHop) -> Unit)? = null,
) : StrikeAnalyzer {
    private var rate = 0
    private var nextFrame = 0L
    private var id = 0L
    private var onsetFrame = 0L
    private var lastOnset = Long.MIN_VALUE / 2
    private var envelope = 0.0
    private var noise = 0.001
    private var armed = false
    private var frame = ArrayList<Float>()
    private var pending: ArrayList<Float>? = null

    override fun reset() {
        rate = 0; nextFrame = 0; id = 0; onsetFrame = 0; lastOnset = Long.MIN_VALUE / 2
        envelope = 0.0; noise = 0.001; armed = false; frame.clear(); pending = null
    }

    override fun accept(block: PcmBlock): List<StrikeEvent> {
        require(block.sampleRate in 8000..192000) { "Unsupported PCM rate" }
        require(block.samples.all { it.isFinite() }) { "PCM must be finite" }
        if (rate != 0 && (rate != block.sampleRate || nextFrame != block.startFrame)) reset()
        if (rate == 0) { rate = block.sampleRate; nextFrame = block.startFrame }
        val events = ArrayList<StrikeEvent>()
        val hop = (rate * 0.005).roundToInt()
        for (sample in block.samples) {
            frame.add(sample)
            pending?.add(sample)
            nextFrame++
            if (frame.size >= hop) {
                val rms = sqrt(frame.sumOf { it.toDouble() * it } / frame.size)
                val since = (nextFrame - lastOnset).toDouble() / rate
                val wasArmed = armed
                val beforeNoise = noise
                val beforeEnvelope = envelope
                var triggered = false
                if (!armed && pending == null && since >= parameters.rearmSeconds && rms < 0.010) armed = true
                if (armed && pending == null && rms > parameters.onsetRms && rms > noise * parameters.noiseRatio && rms > envelope * 2.2) {
                    triggered = true
                    id++; onsetFrame = nextFrame - frame.size; lastOnset = onsetFrame
                    pending = ArrayList<Float>().also { it.addAll(frame) }
                    armed = false
                    onset?.invoke(OnsetDiagnostic(id, onsetFrame, rate, rms,
                        frame.maxOf { abs(it.toDouble()) }, noise, envelope))
                    events.add(StrikeEvent.Detected(id, nextFrame.toDouble() / rate))
                }
                captureDiagnostic?.invoke(CaptureHop(nextFrame - frame.size, nextFrame, rate, rms,
                    frame.maxOf { abs(it.toDouble()) }, frame.count { abs(it) >= parameters.clippingLevel }.toDouble() / frame.size,
                    beforeNoise, beforeEnvelope, wasArmed, armed, when {
                        triggered -> "triggered"
                        pending != null -> "capture_pending"
                        !armed && since < parameters.rearmSeconds -> "refractory"
                        !armed -> "await_quiet"
                        rms <= parameters.onsetRms -> "absolute_threshold"
                        rms <= beforeNoise * parameters.noiseRatio -> "noise_threshold"
                        rms <= beforeEnvelope * 2.2 -> "envelope_threshold"
                        else -> "ready"
                    }))
                if (rms < parameters.onsetRms && pending == null) noise = noise * 0.97 + rms * 0.03
                envelope = max(rms, envelope * 0.88)
                frame.clear()
            }
            val capture = pending
            if (capture != null && capture.size >= (rate * parameters.analysisSeconds).toInt()) {
                events.add(estimate(capture, nextFrame.toDouble() / rate))
                pending = null
            }
        }
        return events
    }

    override fun finish(): List<StrikeEvent> {
        val capture = pending ?: return emptyList()
        pending = null
        return listOf(if (capture.size >= rate * 0.28) estimate(capture, nextFrame.toDouble() / rate)
        else StrikeEvent.Rejected(id, nextFrame.toDouble() / rate, RejectionReason.TooShort))
    }

    /** Debug comparison only: identical capture boundary for all configurations, no onset detector. */
    internal fun evaluateImpact(samples: List<Float>, sampleRate: Int, startFrame: Long, strikeId: Long): StrikeEvent {
        rate = sampleRate; onsetFrame = startFrame; id = strikeId
        return estimate(samples, (startFrame + samples.size).toDouble() / sampleRate)
    }

    private fun estimate(samples: List<Float>, time: Double): StrikeEvent {
        val clipped = samples.count { abs(it) >= parameters.clippingLevel }.toDouble() / samples.size
        // Diagnostics also inspect clipped/noisy windows so a rejection does not erase the evidence.
        if (diagnostic == null && clipped > parameters.clippingFraction)
            return StrikeEvent.Rejected(id, time, RejectionReason.Clipped)
        val starts = listOf(0.020, 0.084, 0.148)
        val windows = starts.map { SpectralPeakExtractor.spectrum(samples, rate, it, parameters, diagnostic != null) }
        val tracks = windows.first().peaks.mapNotNull { peak ->
            val matches = windows.map { window -> window.peaks.minByOrNull { abs(1200 * log2(it.hz / peak.hz)) } }
            if (matches.any { it == null || abs(1200 * log2(it.hz / peak.hz)) > 35 }) null
            else matches.filterNotNull()
        }.filter { track -> track.last().power >= windows.last().peaks.maxOf { it.power } * 0.035 }
        var rule = "single_persistent"
        var advantage: Double? = null
        fun complete(event: StrikeEvent): StrikeEvent {
            diagnostic?.let { emit ->
                // Union across windows, including modes absent at the start or lost during decay.
                val seeds = mutableListOf<Double>()
                windows.flatMap { it.observed }.forEach { p ->
                    if (seeds.none { abs(1200 * log2(it / p.hz)) <= 35 }) seeds.add(p.hz)
                }
                val attack = samples.take((rate * .020).toInt())
                emit(ImpactDiagnostic(id, onsetFrame, rate,
                    sqrt(attack.sumOf { it.toDouble() * it } / attack.size.coerceAtLeast(1)),
                    attack.maxOfOrNull { abs(it.toDouble()) } ?: 0.0, clipped,
                    windows.mapIndexed { index, w -> DiagnosticWindow(starts[index], w.concentration,
                        w.observed.map { p -> DiagnosticPeak(p.hz, p.power,
                            10 * log10(p.power / w.observed.maxOf { it.power }), p in w.peaks, p.noiseRatio, p.bandFraction, p.widthHz) }, w.energyCells) },
                    seeds.map { hz ->
                        val matches = windows.map { w -> w.observed.minByOrNull { abs(1200 * log2(it.hz / hz)) }
                            ?.takeIf { abs(1200 * log2(it.hz / hz)) <= 35 } }
                        val first = matches.first()?.power
                        DiagnosticTrack(hz, matches.map { it?.hz }, matches.map { it?.power },
                            matches.map { p -> if (p != null && first != null) 10 * log10(p.power / first) else null },
                            tracks.any { abs(1200 * log2(it.first().hz / hz)) <= 35 })
                    }, rule, advantage, event))
            }
            return event
        }
        fun reject(reason: RejectionReason): StrikeEvent { rule = "reject_$reason"; return complete(StrikeEvent.Rejected(id, time, reason)) }
        if (clipped > parameters.clippingFraction) return reject(RejectionReason.Clipped)
        if (windows.any { it.peaks.isEmpty() || it.concentration < 0.45 }) return reject(RejectionReason.Noise)
        if (tracks.isEmpty()) return reject(RejectionReason.Noise)
        val byLatePower = tracks.sortedByDescending { it.last().power }
        var winner = byLatePower.first()
        if (byLatePower.size > 1) {
            val lower = byLatePower.minBy { it.first().hz }
            val harmonicFamily = byLatePower.all { track ->
                val ratio = track.first().hz / lower.first().hz
                abs(1200 * log2(ratio / ratio.roundToInt().coerceAtLeast(1))) < 20
            }
            if (!parameters.requireDecayEvidenceForOctaves && harmonicFamily) {
                rule = "historical_harmonic_lower"
                winner = lower
            } else {
                val persistence = byLatePower.sortedByDescending { it.last().power / it.first().power }
                val best = persistence[0]
                val other = persistence[1]
                val ratio = (best.last().power / best.first().power) / (other.last().power / other.first().power)
                advantage = ratio
                if (ratio < 2.5) return reject(RejectionReason.AmbiguousModes)
                rule = "decay_advantage"
                winner = best
            }
        }
        val frequencies = winner.map { it.hz }.sorted()
        val hz = frequencies[frequencies.size / 2]
        return complete(StrikeEvent.Estimate(id, time, hz, windows.minOf { it.concentration }.coerceIn(0.0, 1.0)))
    }

}
