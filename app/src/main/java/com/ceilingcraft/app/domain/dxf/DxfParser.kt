package com.ceilingcraft.app.domain.dxf

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Self-contained pure Kotlin ASCII DXF parser (zero third-party library dependencies).
 * Supports:
 * - HEADER: $INSUNITS
 * - BLOCKS & INSERT expansion (translation, scale, rotation)
 * - ENTITIES: LINE, LWPOLYLINE (with bulge), POLYLINE/VERTEX/SEQEND (with bulge), ARC, CIRCLE
 * Reports skipped entity types and handles malformed, binary DXF, and DWG files safely.
 */
object DxfParser {

    private const val CURVE_SEGMENTS_PER_ARC = 16

    private data class PairItem(val code: Int, val value: String)

    private data class RawVertex(val x: Double, val y: Double, val bulge: Double = 0.0)

    fun parse(
        content: String,
        fileName: String = "drawing.dxf",
        onProgress: (Float) -> Unit = {},
        isCancelled: () -> Boolean = { false }
    ): DxfParseResult {
        if (content.isBlank()) {
            return DxfParseResult.Error("The selected file is empty.")
        }

        val head = content.take(64)
        if (head.startsWith("AutoCAD Binary DXF", ignoreCase = true)) {
            return DxfParseResult.BinaryOrDwg("Binary DXF detected")
        }
        if (head.startsWith("AC10")) {
            return DxfParseResult.BinaryOrDwg("DWG file detected")
        }
        if (fileName.endsWith(".dwg", ignoreCase = true)) {
            return DxfParseResult.BinaryOrDwg("DWG file detected")
        }

        val lines = content.lineSequence().toList()
        if (lines.size < 4) {
            return DxfParseResult.Error("File does not contain valid DXF group pairs.")
        }

        val pairs = ArrayList<PairItem>(lines.size / 2)
        var i = 0
        while (i + 1 < lines.size) {
            if (isCancelled()) return DxfParseResult.Error("Import cancelled.")
            val code = lines[i].trim().toIntOrNull()
            if (code == null) {
                return DxfParseResult.Error("Invalid ASCII DXF format near line ${i + 1}.")
            }
            pairs.add(PairItem(code, lines[i + 1].trim()))
            i += 2
        }

        var detectedUnit: DrawingUnit? = null
        val blocks = mutableMapOf<String, List<DxfEntity>>()
        val entities = mutableListOf<DxfEntity>()
        val skipped = mutableMapOf<String, Int>()
        val layers = linkedSetOf<String>()

        var currentSection = ""
        var idx = 0
        val total = pairs.size.coerceAtLeast(1)

        while (idx < pairs.size) {
            if (isCancelled()) return DxfParseResult.Error("Import cancelled.")
            if (idx % 200 == 0) {
                onProgress((idx.toFloat() / total).coerceIn(0f, 0.95f))
            }

            val pair = pairs[idx]
            if (pair.code == 0 && pair.value.equals("SECTION", ignoreCase = true)) {
                val next = pairs.getOrNull(idx + 1)
                if (next?.code == 2) {
                    currentSection = next.value.uppercase()
                    idx += 2
                    continue
                }
            }
            if (pair.code == 0 && pair.value.equals("ENDSEC", ignoreCase = true)) {
                currentSection = ""
                idx++
                continue
            }

            when (currentSection) {
                "HEADER" -> {
                    if (pair.code == 9 && pair.value.equals("\$INSUNITS", ignoreCase = true)) {
                        val unitPair = pairs.getOrNull(idx + 1)
                        if (unitPair?.code == 70) {
                            detectedUnit = DrawingUnit.fromInsUnits(unitPair.value.toIntOrNull())
                        }
                        idx += 2
                    } else {
                        idx++
                    }
                }

                "BLOCKS" -> {
                    if (pair.code == 0 && pair.value.equals("BLOCK", ignoreCase = true)) {
                        var blockName = ""
                        idx++
                        while (idx < pairs.size && pairs[idx].code != 0) {
                            if (pairs[idx].code == 2 || pairs[idx].code == 3) {
                                if (blockName.isEmpty()) blockName = pairs[idx].value
                            }
                            idx++
                        }
                        val blockEntities = mutableListOf<DxfEntity>()
                        while (idx < pairs.size && !(pairs[idx].code == 0 && pairs[idx].value.equals("ENDBLK", ignoreCase = true))) {
                            if (pairs[idx].code == 0) {
                                val nextIdx = parseSingleEntity(
                                    pairs = pairs,
                                    startIndex = idx,
                                    blocks = blocks,
                                    outEntities = blockEntities,
                                    skipped = skipped
                                )
                                idx = nextIdx
                            } else {
                                idx++
                            }
                        }
                        if (blockName.isNotEmpty()) {
                            blocks[blockName] = blockEntities
                        }
                    } else {
                        idx++
                    }
                }

                "ENTITIES" -> {
                    if (pair.code == 0) {
                        idx = parseSingleEntity(
                            pairs = pairs,
                            startIndex = idx,
                            blocks = blocks,
                            outEntities = entities,
                            skipped = skipped
                        )
                    } else {
                        idx++
                    }
                }

                else -> idx++
            }
        }

        entities.forEach { layers.add(it.layer) }
        if (layers.isEmpty()) layers.add("0")

        onProgress(1f)
        val doc = DxfDocument(
            fileName = fileName,
            entities = entities,
            layers = layers.toList().sorted(),
            detectedUnit = detectedUnit,
            skippedEntities = skipped,
            bounds = DxfBounds.fromEntities(entities)
        )
        return DxfParseResult.Success(doc)
    }

    private fun parseSingleEntity(
        pairs: List<PairItem>,
        startIndex: Int,
        blocks: Map<String, List<DxfEntity>>,
        outEntities: MutableList<DxfEntity>,
        skipped: MutableMap<String, Int>
    ): Int {
        val type = pairs[startIndex].value.uppercase()
        var idx = startIndex + 1

        if (type == "ENDSEC" || type == "EOF" || type == "ENDBLK" || type == "SEQEND") {
            return idx
        }

        val props = mutableListOf<PairItem>()
        while (idx < pairs.size && pairs[idx].code != 0) {
            props.add(pairs[idx])
            idx++
        }

        val layer = props.firstOrNull { it.code == 8 }?.value?.ifBlank { "0" } ?: "0"

        when (type) {
            "LINE" -> {
                val x1 = props.firstDouble(10)
                val y1 = props.firstDouble(20)
                val x2 = props.firstDouble(11)
                val y2 = props.firstDouble(21)
                if (x1 != null && y1 != null && x2 != null && y2 != null) {
                    outEntities.add(DxfEntity.Line(layer, Point2D(x1, y1), Point2D(x2, y2)))
                }
            }

            "CIRCLE" -> {
                val cx = props.firstDouble(10)
                val cy = props.firstDouble(20)
                val r = props.firstDouble(40)
                if (cx != null && cy != null && r != null && r > 0.0) {
                    outEntities.add(DxfEntity.Circle(layer, Point2D(cx, cy), r))
                }
            }

            "ARC" -> {
                val cx = props.firstDouble(10)
                val cy = props.firstDouble(20)
                val r = props.firstDouble(40)
                val startAng = props.firstDouble(50) ?: 0.0
                val endAng = props.firstDouble(51) ?: 360.0
                if (cx != null && cy != null && r != null && r > 0.0) {
                    outEntities.add(DxfEntity.Arc(layer, Point2D(cx, cy), r, startAng, endAng))
                }
            }

            "LWPOLYLINE" -> {
                val flags = props.firstOrNull { it.code == 70 }?.value?.toIntOrNull() ?: 0
                val isClosed = (flags and 1) != 0
                val rawVertices = mutableListOf<RawVertex>()
                var pendingX: Double? = null
                var pendingY: Double? = null
                var pendingBulge = 0.0

                fun flushVertex() {
                    if (pendingX != null && pendingY != null) {
                        rawVertices.add(RawVertex(pendingX!!, pendingY!!, pendingBulge))
                    }
                    pendingX = null
                    pendingY = null
                    pendingBulge = 0.0
                }

                props.forEach { p ->
                    when (p.code) {
                        10 -> {
                            flushVertex()
                            pendingX = p.value.toDoubleOrNull()
                        }
                        20 -> pendingY = p.value.toDoubleOrNull()
                        42 -> pendingBulge = p.value.toDoubleOrNull() ?: 0.0
                    }
                }
                flushVertex()

                if (rawVertices.size >= 2) {
                    val tessellated = tessellatePolyline(rawVertices, isClosed)
                    outEntities.add(DxfEntity.Polyline(layer, tessellated, isClosed))
                }
            }

            "POLYLINE" -> {
                val flags = props.firstOrNull { it.code == 70 }?.value?.toIntOrNull() ?: 0
                val isClosed = (flags and 1) != 0
                val rawVertices = mutableListOf<RawVertex>()

                while (idx < pairs.size) {
                    val next = pairs[idx]
                    if (next.code == 0 && next.value.equals("SEQEND", ignoreCase = true)) {
                        idx++
                        while (idx < pairs.size && pairs[idx].code != 0) idx++
                        break
                    } else if (next.code == 0 && next.value.equals("VERTEX", ignoreCase = true)) {
                        idx++
                        var vx: Double? = null
                        var vy: Double? = null
                        var vBulge = 0.0
                        while (idx < pairs.size && pairs[idx].code != 0) {
                            when (pairs[idx].code) {
                                10 -> vx = pairs[idx].value.toDoubleOrNull()
                                20 -> vy = pairs[idx].value.toDoubleOrNull()
                                42 -> vBulge = pairs[idx].value.toDoubleOrNull() ?: 0.0
                            }
                            idx++
                        }
                        if (vx != null && vy != null) {
                            rawVertices.add(RawVertex(vx, vy, vBulge))
                        }
                    } else {
                        break
                    }
                }

                if (rawVertices.size >= 2) {
                    val tessellated = tessellatePolyline(rawVertices, isClosed)
                    outEntities.add(DxfEntity.Polyline(layer, tessellated, isClosed))
                }
            }

            "INSERT" -> {
                val blockName = props.firstOrNull { it.code == 2 }?.value ?: ""
                val tx = props.firstDouble(10) ?: 0.0
                val ty = props.firstDouble(20) ?: 0.0
                val sx = props.firstDouble(41) ?: 1.0
                val sy = props.firstDouble(42) ?: 1.0
                val rotDeg = props.firstDouble(50) ?: 0.0
                val blockEntities = blocks[blockName]
                if (blockEntities != null) {
                    val rad = rotDeg * PI / 180.0
                    val cosA = cos(rad)
                    val sinA = sin(rad)
                    fun transform(p: Point2D): Point2D {
                        val rx = p.x * sx
                        val ry = p.y * sy
                        return Point2D(
                            x = rx * cosA - ry * sinA + tx,
                            y = rx * sinA + ry * cosA + ty
                        )
                    }
                    blockEntities.forEach { child ->
                        when (child) {
                            is DxfEntity.Line -> outEntities.add(
                                child.copy(layer = if (child.layer == "0") layer else child.layer,
                                    start = transform(child.start), end = transform(child.end))
                            )
                            is DxfEntity.Polyline -> outEntities.add(
                                child.copy(layer = if (child.layer == "0") layer else child.layer,
                                    points = child.points.map(::transform))
                            )
                            is DxfEntity.Circle -> outEntities.add(
                                child.copy(layer = if (child.layer == "0") layer else child.layer,
                                    center = transform(child.center), radius = child.radius * abs(sx))
                            )
                            is DxfEntity.Arc -> outEntities.add(
                                child.copy(
                                    layer = if (child.layer == "0") layer else child.layer,
                                    center = transform(child.center),
                                    radius = child.radius * abs(sx),
                                    startAngleDeg = child.startAngleDeg + rotDeg,
                                    endAngleDeg = child.endAngleDeg + rotDeg
                                )
                            )
                        }
                    }
                } else {
                    skipped["INSERT($blockName)"] = (skipped["INSERT($blockName)"] ?: 0) + 1
                }
            }

            else -> {
                skipped[type] = (skipped[type] ?: 0) + 1
            }
        }

        return idx
    }

    private fun tessellatePolyline(vertices: List<RawVertex>, isClosed: Boolean): List<Point2D> {
        val out = mutableListOf<Point2D>()
        val count = if (isClosed) vertices.size else vertices.size - 1
        for (i in 0 until count) {
            val v1 = vertices[i]
            val v2 = vertices[(i + 1) % vertices.size]
            out.add(Point2D(v1.x, v1.y))
            if (abs(v1.bulge) > 1e-6) {
                out.addAll(bulgeArcPoints(v1, v2, v1.bulge))
            }
        }
        if (!isClosed && vertices.isNotEmpty()) {
            val last = vertices.last()
            out.add(Point2D(last.x, last.y))
        }
        return out
    }

    private fun bulgeArcPoints(v1: RawVertex, v2: RawVertex, bulge: Double): List<Point2D> {
        val dx = v2.x - v1.x
        val dy = v2.y - v1.y
        val chord = sqrt(dx * dx + dy * dy)
        if (chord < 1e-9) return emptyList()

        val includedAngle = 4.0 * atan(bulge)
        val sinHalf = sin(includedAngle / 2.0)
        if (abs(sinHalf) < 1e-9) return emptyList()

        val radius = abs(chord / (2.0 * sinHalf))
        val midX = (v1.x + v2.x) / 2.0
        val midY = (v1.y + v2.y) / 2.0

        val distToCenter = sqrt((radius * radius - (chord * chord) / 4.0).coerceAtLeast(0.0))
        val perpX = -dy / chord
        val perpY = dx / chord
        val sign = if (bulge > 0) 1.0 else -1.0
        val cx = midX + sign * perpX * distToCenter
        val cy = midY + sign * perpY * distToCenter

        val startAngle = kotlin.math.atan2(v1.y - cy, v1.x - cx)
        val result = mutableListOf<Point2D>()
        for (s in 1 until CURVE_SEGMENTS_PER_ARC) {
            val t = s.toDouble() / CURVE_SEGMENTS_PER_ARC
            val angle = startAngle + includedAngle * t
            result.add(Point2D(cx + radius * cos(angle), cy + radius * sin(angle)))
        }
        return result
    }

    private fun List<PairItem>.firstDouble(code: Int): Double? =
        firstOrNull { it.code == code }?.value?.toDoubleOrNull()
}
