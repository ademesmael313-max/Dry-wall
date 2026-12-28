package com.ceilingcraft.app.domain.dxf

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Drawing units mapped from DXF $INSUNITS header codes.
 */
enum class DrawingUnit(
    val label: String,
    val insUnitsCode: Int,
    val toMetersFactor: Double
) {
    MM("mm", 4, 0.001),
    CM("cm", 5, 0.01),
    M("m", 6, 1.0),
    INCH("in", 1, 0.0254),
    FOOT("ft", 2, 0.3048);

    companion object {
        fun fromInsUnits(code: Int?): DrawingUnit? = entries.firstOrNull { it.insUnitsCode == code }
    }
}

data class Point2D(
    val x: Double,
    val y: Double
) {
    fun distanceTo(other: Point2D): Double {
        val dx = other.x - x
        val dy = other.y - y
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}

sealed class DxfEntity {
    abstract val layer: String

    data class Line(
        override val layer: String,
        val start: Point2D,
        val end: Point2D
    ) : DxfEntity()

    data class Polyline(
        override val layer: String,
        val points: List<Point2D>,
        val isClosed: Boolean
    ) : DxfEntity()

    data class Circle(
        override val layer: String,
        val center: Point2D,
        val radius: Double
    ) : DxfEntity()

    data class Arc(
        override val layer: String,
        val center: Point2D,
        val radius: Double,
        val startAngleDeg: Double,
        val endAngleDeg: Double
    ) : DxfEntity()
}

data class DxfBounds(
    val minX: Double,
    val maxX: Double,
    val minY: Double,
    val maxY: Double
) {
    val width: Double get() = max(0.0, maxX - minX)
    val height: Double get() = max(0.0, maxY - minY)
    val isEmpty: Boolean get() = !minX.isFinite() || !maxX.isFinite() || (abs(width) < 1e-9 && abs(height) < 1e-9)

    companion object {
        fun fromEntities(entities: List<DxfEntity>): DxfBounds {
            var minX = Double.POSITIVE_INFINITY
            var maxX = Double.NEGATIVE_INFINITY
            var minY = Double.POSITIVE_INFINITY
            var maxY = Double.NEGATIVE_INFINITY

            fun include(x: Double, y: Double) {
                if (!x.isFinite() || !y.isFinite()) return
                minX = min(minX, x)
                maxX = max(maxX, x)
                minY = min(minY, y)
                maxY = max(maxY, y)
            }

            entities.forEach { entity ->
                when (entity) {
                    is DxfEntity.Line -> {
                        include(entity.start.x, entity.start.y)
                        include(entity.end.x, entity.end.y)
                    }
                    is DxfEntity.Polyline -> {
                        entity.points.forEach { include(it.x, it.y) }
                    }
                    is DxfEntity.Circle -> {
                        include(entity.center.x - entity.radius, entity.center.y - entity.radius)
                        include(entity.center.x + entity.radius, entity.center.y + entity.radius)
                    }
                    is DxfEntity.Arc -> {
                        include(entity.center.x - entity.radius, entity.center.y - entity.radius)
                        include(entity.center.x + entity.radius, entity.center.y + entity.radius)
                    }
                }
            }

            return if (minX.isFinite()) DxfBounds(minX, maxX, minY, maxY)
            else DxfBounds(0.0, 0.0, 0.0, 0.0)
        }
    }
}

data class DxfDocument(
    val fileName: String,
    val entities: List<DxfEntity>,
    val layers: List<String>,
    val detectedUnit: DrawingUnit?,
    val skippedEntities: Map<String, Int>,
    val bounds: DxfBounds
) {
    val totalSkippedCount: Int get() = skippedEntities.values.sum()
}

sealed class DxfParseResult {
    data class Success(val document: DxfDocument) : DxfParseResult()
    data class BinaryOrDwg(val reason: String) : DxfParseResult()
    data class Error(val message: String) : DxfParseResult()
}
