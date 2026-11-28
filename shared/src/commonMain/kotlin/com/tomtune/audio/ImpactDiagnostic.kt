package com.tomtune.audio

import com.tomtune.contracts.StrikeEvent

/** Metadata only. Power is FFT-bin power (not calibrated SPL); dB uses power ratios. */
data class OnsetDiagnostic(val strikeId: Long, val frame: Long, val rate: Int,
    val rms: Double, val peak: Double, val noise: Double, val envelope: Double)
data class DiagnosticPeak(val hz: Double, val power: Double, val relativeDb: Double, val selectionEligible: Boolean,
    val noiseRatio: Double = 0.0, val bandFraction: Double = 0.0, val widthHz: Double = 0.0)
/** Disjoint coarse FFT-bin cells: normalized observed energy, never an isolated-mode decomposition. */
data class DiagnosticEnergyCell(val lowHz: Double, val highHz: Double, val fraction: Double)
data class DiagnosticWindow(val startSeconds: Double, val concentration: Double, val peaks: List<DiagnosticPeak>,
    val energyCells: List<DiagnosticEnergyCell> = emptyList())
data class DiagnosticTrack(val hz: Double, val frequencies: List<Double?>, val powers: List<Double?>,
    val decayDb: List<Double?>, val eligible: Boolean)
data class ImpactDiagnostic(val strikeId: Long, val frame: Long, val rate: Int,
    val attackRms: Double, val attackPeak: Double, val clippedFraction: Double,
    val windows: List<DiagnosticWindow>, val tracks: List<DiagnosticTrack>, val rule: String,
    val persistenceAdvantage: Double?, val result: StrikeEvent)

/** One short line per window/track, below Android's log entry limit. No PCM serialization. */
fun ImpactDiagnostic.traceLines(includeSpectralEvidence: Boolean = false): List<String> = buildList {
    add("Attack rms20ms=$attackRms peak20ms=$attackPeak clippedFraction=$clippedFraction")
    windows.forEachIndexed { i, w ->
        add("Window index=$i offsetSeconds=${w.startSeconds} concentration=${w.concentration} peaks=" +
            w.peaks.joinToString(";") { "${it.hz},${it.power},${it.relativeDb},${it.selectionEligible}" })
    }
    if (includeSpectralEvidence) windows.forEachIndexed { index, window ->
        window.peaks.forEachIndexed { p, peak ->
            add("PeakEvidence window=$index index=$p hz=${peak.hz} noiseRatio=${peak.noiseRatio} widthHz=${peak.widthHz} bandFraction=${peak.bandFraction}")
        }
        window.energyCells.chunked(16).forEachIndexed { part, cells ->
            add("EnergyCells window=$index part=$part cells=" + cells.joinToString(";") { "${it.lowHz},${it.highHz},${it.fraction}" })
        }
    }
    tracks.forEachIndexed { i, t ->
        add("Mode index=$i hz=${t.hz} eligible=${t.eligible} frequencies=${t.frequencies.joinToString(",")} " +
            "powers=${t.powers.joinToString(",")} decayDb=${t.decayDb.joinToString(",")}")
    }
    add("Selection rule=$rule advantage=$persistenceAdvantage " + when (val e = result) {
        is StrikeEvent.Estimate -> "hz=${e.frequencyHz} confidence=${e.confidence}"
        is StrikeEvent.Rejected -> "reason=${e.reason}"
        else -> error("Expected terminal result")
    })
}

/** One detector hop; metadata only, before noise/envelope adaptation. */
data class CaptureHop(val startFrame: Long, val endFrame: Long, val rate: Int, val rms: Double,
    val peak: Double, val clippedFraction: Double, val noise: Double, val envelope: Double,
    val armedBefore: Boolean, val armedAfter: Boolean, val blocker: String)
