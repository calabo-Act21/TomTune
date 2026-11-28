package com.tomtune.audio

import com.tomtune.contracts.*
import java.io.File
import kotlin.test.*

/** Replays Kotlin decisions on versioned metadata. The physical PCM was never recorded. */
class ModalPhysicalMetadataTest {
    private val root = File(System.getProperty("tomtune.root"))
    private fun fields(line: String) = Regex("([A-Za-z0-9_]+)=([^\\s]+)").findAll(line).associate { it.groupValues[1] to it.groupValues[2] }
    private data class Key(val generation: String, val strike: String)
    private fun observations(): Map<ModalPosition, List<ImpactDiagnostic>> {
        val windows = mutableMapOf<Key, MutableMap<Int, DiagnosticWindow>>()
        val qualities = mutableMapOf<Key, MutableList<Pair<Int, DiagnosticPeak>>>()
        val clipped = mutableMapOf<Key, Double>()
        val frames = mutableMapOf<Key, Long>()
        val text = File(root, "docs/lot2-3/preuves/essai-modal-floor14-2026-11-28/metadata.log").readText()
        text.lineSequence().forEach { line ->
            val f = fields(line)
            if ("phase=native config=current " in line) {
                val key = Key(f.getValue("generation"), f.getValue("nativeStrike"))
                frames[key] = f.getValue("frame").toLong()
                if (" Attack " in line) clipped[key] = f.getValue("clippedFraction").toDouble()
                if (" Window " in line) {
                    val peaks = f.getValue("peaks").split(';').map { value -> value.split(',').let {
                        DiagnosticPeak(it[0].toDouble(), it[1].toDouble(), it[2].toDouble(), it[3].toBoolean())
                    } }
                    windows.getOrPut(key) { mutableMapOf() }[f.getValue("index").toInt()] =
                        DiagnosticWindow(f.getValue("offsetSeconds").toDouble(), f.getValue("concentration").toDouble(), peaks)
                }
            }
            if ("MODAL Trajectory " in line) {
                val key = Key(f.getValue("generation"), f.getValue("strike"))
                val frequencies = f.getValue("frequencies").split(',').map { it.toDouble() }
                val powers = f.getValue("powers").split(',').map { it.toDouble() }
                val noise = f.getValue("noiseRatios").split(',').map { it.toDouble() }
                val fractions = f.getValue("bandFractions").split(',').map { it.toDouble() }
                val widths = f.getValue("widthsHz").split(',').map { it.toDouble() }
                frequencies.indices.forEach { index ->
                    qualities.getOrPut(key) { mutableListOf() }.add(f.getValue("firstWindow").toInt() + index to
                        DiagnosticPeak(frequencies[index], powers[index], 0.0, false, noise[index], fractions[index], widths[index]))
                }
            }
        }
        fun report(key: Key): ImpactDiagnostic {
            val restored = windows.getValue(key).toSortedMap().map { (index, window) ->
                window.copy(peaks = window.peaks.map { p ->
                    val evidence = qualities[key].orEmpty().filter { (i, value) -> i == index && value.hz == p.hz }.map { it.second }.distinct()
                    assertTrue(evidence.size <= 1, "Conflicting saved evidence for $key ${p.hz}")
                    evidence.singleOrNull()?.let { p.copy(noiseRatio = it.noiseRatio, bandFraction = it.bandFraction, widthHz = it.widthHz) } ?: p
                })
            }
            return ImpactDiagnostic(key.strike.toLong(), frames.getValue(key), 48000, .0, .0, clipped.getValue(key),
                restored, emptyList(), "legacy_physical_metadata_only", null, StrikeEvent.Rejected(key.strike.toLong(), .0, RejectionReason.Noise))
        }
        // Exact manifest of the 15 prominent groups in the reference report; not a claim of synchronized strokes.
        return mapOf(
            ModalPosition.EDGE1 to (22..26).map { report(Key("3", it.toString())) },
            ModalPosition.EDGE2 to (1..5).map { report(Key("6", it.toString())) },
            ModalPosition.CENTER to (6..10).map { report(Key("6", it.toString())) },
        )
    }
    private fun json(value: Any?): String = when (value) {
        null -> "null"
        is String -> "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
        is Number -> if (value.toDouble().isFinite()) value.toString() else json(value.toString())
        is Boolean -> value.toString()
        is Map<*, *> -> value.entries.joinToString(",", "{", "}") { json(it.key.toString()) + ":" + json(it.value) }
        is Iterable<*> -> value.joinToString(",", "[", "]") { json(it) }
        else -> json(value.toString())
    }
    @Test fun physicalMetadataDecisionsUseTheSameExtractorAndEvaluatorAsRuntime() {
        val reports = observations()
        val preparation = reports.mapValues { (_, list) -> list.map { ModalObservation(it, ModalTrajectoryExtractor().extract(it)) } }
        val decision = ModalFamilyEvaluator().evaluate(preparation)
        val candidate = decision.candidates.single { it.lowHz in 120.0..127.0 && it.highHz in 127.0..132.0 }
        assertEquals(5, candidate.positions[0].frequencies.size)
        assertEquals(5, candidate.positions[1].frequencies.size)
        assertEquals(0, candidate.positions[2].frequencies.size)
        assertEquals(5, candidate.positions[2].usableCaptures)
        assertTrue(candidate.positions[1].spreadCents!! > 18)
        assertTrue(candidate.positions[2].energy!!.upper > 0)
        assertNull(decision.frequencyHz, "Do not hard-code the reported 126 Hz candidate as a winner")
        val output = mapOf(
            "source" to "retrospective versioned metadata; NOT physical PCM replay",
            "referenceCommit" to "14d6f03724d99ed1fd7b743c45beb44699d5c276",
            "attribution" to "15 prominent groups from operator manifest; 21 other detections excluded, no synchronized physical tops",
            "decision" to decision.reason, "familyHz" to decision.frequencyHz,
            "positions" to preparation.map { (position, observations) -> mapOf(
                "position" to position.name, "observations" to observations.map { o -> mapOf(
                    "strike" to o.impact.strikeId, "captureUsable" to o.extraction.captureUsable,
                    "retained" to o.extraction.trajectories.map { t -> mapOf("hz" to t.hz, "coverage" to t.points.size, "widthsHz" to t.points.map { it.widthHz }, "lateFraction" to t.lateFraction) },
                    "abstentions" to o.extraction.issues.map { mapOf("candidateHz" to it.hz, "reason" to it.reason.name) },
                    "globalRejection" to o.extraction.rejection?.name,
                ) }
            ) },
            "families" to decision.candidates.map { c -> mapOf(
                "lowHz" to c.lowHz, "highHz" to c.highHz, "centerBandLowHz" to c.centerBandLowHz, "centerBandHighHz" to c.centerBandHighHz, "contrastLower" to c.contrastLower, "contrastUpper" to c.contrastUpper, "reasons" to c.reasons,
                "positions" to c.positions.map { p -> mapOf("position" to p.position.name, "usableCaptures" to p.usableCaptures,
                    "frequencies" to p.frequencies, "spreadCents" to p.spreadCents, "ambiguousObservations" to p.ambiguousObservations,
                    "energyLower" to p.energy?.lower, "energyUpper" to p.energy?.upper, "energySource" to p.energy?.source, "centerState" to p.centreState) }
            ) },
        )
        System.getenv("TOMTUNE_MODAL_REPLAY_OUTPUT")?.let { path -> File(path).apply { parentFile.mkdirs(); writeText(json(output) + "\n") } }
        println("PHYSICAL_METADATA_ONLY familyHz=${decision.frequencyHz} decision=${decision.reason} families=${decision.candidates.size}")
        decision.candidates.forEach { c -> println("FAMILY ${c.lowHz}..${c.highHz} contrast=${c.contrastLower}..${c.contrastUpper} reasons=${c.reasons}") }
    }
}
