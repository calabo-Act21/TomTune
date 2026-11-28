package com.tomtune.audio

import com.tomtune.contracts.*
import java.io.File
import kotlin.test.*

/** Recalculate decisions from all 15 attributed observations; physical PCM does not exist on disk. */
class ModalSynchronizedMetadataTest {
    private val root = File(System.getProperty("tomtune.root"))
    private fun fields(line: String) = Regex("([A-Za-z0-9_]+)=([^\\s]+)").findAll(line)
        .associate { it.groupValues[1] to it.groupValues[2] }
    private fun json(value: Any?): String = when (value) {
        null -> "null"
        is String -> "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
        is Number -> if (value.toDouble().isFinite()) value.toString() else json(value.toString())
        is Boolean -> value.toString()
        is Map<*, *> -> value.entries.joinToString(",", "{", "}") { json(it.key.toString()) + ":" + json(it.value) }
        is Iterable<*> -> value.joinToString(",", "[", "]") { json(it) }
        else -> error("Unsupported metadata value")
    }
    @Test fun allAttributedStrikesUseRuntimeExtractorAndEvaluatorWithoutPcmReplay() {
        val text = File(root, "docs/lot2-3/preuves/reprise-modale-2026-11-28/metadata.log").readText()
        val records = text.lineSequence().map { it to fields(it) }.toList()
        // Exact operator.json manifest, checked separately by its existing verify-results.py.
        val preparation = listOf(ModalPosition.EDGE1 to "6", ModalPosition.EDGE2 to "15", ModalPosition.CENTER to "21")
            .associate { (position, generation) ->
                val native = records.filter { (line, f) -> "phase=native config=current " in line && f["generation"] == generation }
                    .groupBy { it.second.getValue("nativeStrike") }
                assertEquals((1..5).map { it.toString() }.toSet(), native.keys)
                position to (1..5).map { strike ->
                    val rows = native.getValue(strike.toString())
                    val attack = rows.single { " Attack " in it.first }.second
                    val windows = (0..2).map { window ->
                        val w = rows.single { " Window " in it.first && it.second["index"] == window.toString() }.second
                        val qualities = rows.filter { " PeakEvidence " in it.first && it.second["window"] == window.toString() }
                            .associate { it.second.getValue("index").toInt() to it.second }
                        val peaks = w.getValue("peaks").split(';').mapIndexed { index, tuple ->
                            val p = tuple.split(','); val q = qualities.getValue(index)
                            assertEquals(p[0].toDouble(), q.getValue("hz").toDouble())
                            DiagnosticPeak(p[0].toDouble(), p[1].toDouble(), p[2].toDouble(), p[3].toBoolean(),
                                q.getValue("noiseRatio").toDouble(), q.getValue("bandFraction").toDouble(), q.getValue("widthHz").toDouble())
                        }
                        assertEquals(peaks.size, qualities.size)
                        val parts = rows.filter { " EnergyCells " in it.first && it.second["window"] == window.toString() }
                            .map { it.second }.sortedBy { it.getValue("part").toInt() }
                        assertEquals(parts.indices.toList(), parts.map { it.getValue("part").toInt() })
                        val cells = parts.flatMap { it.getValue("cells").split(';') }.map { tuple -> tuple.split(',').let {
                            DiagnosticEnergyCell(it[0].toDouble(), it[1].toDouble(), it[2].toDouble()) } }
                        assertTrue(cells.isNotEmpty())
                        assertEquals(1.0, cells.sumOf { it.fraction }, 1e-6)
                        DiagnosticWindow(w.getValue("offsetSeconds").toDouble(), w.getValue("concentration").toDouble(), peaks, cells)
                    }
                    val report = ImpactDiagnostic(strike.toLong(), attack.getValue("frame").toLong(), attack.getValue("rate").toInt(),
                        attack.getValue("rms20ms").toDouble(), attack.getValue("peak20ms").toDouble(), attack.getValue("clippedFraction").toDouble(),
                        windows, emptyList(), "physical_metadata_only", null, StrikeEvent.Rejected(strike.toLong(), 0.0, RejectionReason.Noise))
                    val extraction = ModalTrajectoryExtractor().extract(report)
                    assertTrue(extraction.captureUsable)
                    val recorded = records.filter { (line, f) -> "MODAL Trajectory " in line && f["generation"] == generation && f["strike"] == strike.toString() }
                        .map { it.second.getValue("hz").toDouble() }.sorted()
                    assertEquals(recorded, extraction.trajectories.map { it.hz }.sorted(), "Trajectory extraction must not change")
                    ModalObservation(report, extraction)
                }
            }
        val decision = ModalFamilyEvaluator().evaluate(preparation)
        assertNull(decision.frequencyHz)
        assertEquals(11, decision.candidates.size)
        assertTrue(decision.candidates.none { it.edgeReasons.isEmpty() })
        val low = decision.candidates.single { it.lowHz in 123.0..126.0 }
        assertTrue(114.0 in low.centerBandLowHz..low.centerBandHighHz)
        assertEquals(listOf(2, 2, 0), low.positions.map { it.frequencies.size })
        val high = decision.candidates.single { it.lowHz in 364.0..368.0 }
        assertEquals(listOf(5, 2, 3), high.positions.map { it.frequencies.size })
        val baseline = records.filter { (line, f) -> "MODAL FamilyCandidate " in line && f["generation"] == "21" }.map { it.second }
        assertEquals(11, baseline.size)
        val output = mapOf<String, Any?>(
            "source" to "versioned physical metadata only; NOT physical PCM replay",
            "comparisonCommit" to "3d26d6eefcef4ef3c5d51f830076b83288f7917c",
            "manifest" to "reprise-modale-2026-11-28/operator.json: EDGE1 generation 6, EDGE2 generation 15, CENTER generation 21; strikes 1..5 each",
            "decision" to decision.reason, "familyHz" to decision.frequencyHz,
            "observations" to preparation.map { (position, rows) -> mapOf("position" to position.name, "strikes" to rows.map { o -> mapOf(
                "strike" to o.impact.strikeId, "captureUsable" to o.extraction.captureUsable,
                "resolvedHz" to o.extraction.trajectories.map { it.hz },
                "issues" to o.extraction.issues.map { mapOf("hz" to it.hz, "reason" to it.reason.name, "supportHalfWidthHz" to it.supportHalfWidthHz) }) }) },
            "candidates" to decision.candidates.map { c ->
                val old = baseline.single { it.getValue("lowHz").toDouble() == c.lowHz }
                val previous = old.getValue("reasons").split(',')
                assertTrue((previous - c.reasons.toSet()).isEmpty())
                mapOf<String, Any?>("lowHz" to c.lowHz, "highHz" to c.highHz, "edgeStatus" to c.edgeStatus,
                    "edgeDifferenceCents" to c.edgeDifferenceCents, "edgeReasons" to c.edgeReasons,
                    "contrastReasons" to c.contrastReasons, "reasons" to c.reasons, "baselineReasons" to previous,
                    "addedReasons" to (c.reasons - previous.toSet()), "removedReasons" to (previous - c.reasons.toSet()),
                    "centerBandLowHz" to c.centerBandLowHz, "centerBandHighHz" to c.centerBandHighHz,
                    "contrastLower" to c.contrastLower, "contrastUpper" to c.contrastUpper,
                    "positions" to c.positions.map { p ->
                        val oldPosition = records.single { (line, f) -> "MODAL PositionEvidence " in line && f["generation"] == "21" &&
                            f["lowHz"]?.toDouble() == c.lowHz && f["position"] == p.position.name }.second
                        mapOf<String, Any?>("position" to p.position.name, "usableCaptures" to p.usableCaptures,
                        "frequencies" to p.frequencies, "recurrence" to p.frequencies.size, "spreadCents" to p.spreadCents,
                        "ambiguousObservations" to p.ambiguousObservations, "reasons" to p.reasons,
                        "baselineAmbiguousObservations" to oldPosition.getValue("ambiguous").toInt(),
                        "unresolvedEvidence" to if (p.position == ModalPosition.CENTER) emptyList() else preparation.getValue(p.position).flatMap { o ->
                            o.extraction.issues.filter { ModalCompetition().concerns(it, c.lowHz, c.highHz) }.map { issue ->
                                mapOf("strike" to o.impact.strikeId, "hz" to issue.hz, "reason" to issue.reason.name,
                                    "supportHalfWidthHz" to issue.supportHalfWidthHz) } },
                        "energyLower" to p.energy?.lower, "energyUpper" to p.energy?.upper, "centerState" to p.centreState) })
            })
        System.getenv("TOMTUNE_MODAL_AUDIT_OUTPUT")?.let { path -> File(path).apply { parentFile.mkdirs(); writeText(json(output) + "\n") } }
        decision.candidates.forEach { println("METADATA_ONLY ${it.lowHz}..${it.highHz} edge=${it.edgeStatus} delta=${it.edgeDifferenceCents} reasons=${it.reasons}") }
    }
}
