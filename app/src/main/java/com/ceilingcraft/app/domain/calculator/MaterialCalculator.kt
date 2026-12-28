package com.ceilingcraft.app.domain.calculator

import kotlin.math.ceil

/**
 * Pure Kotlin metric material estimator for standard flat drywall (gypsum board) ceilings.
 * All outputs are planning estimates rounded up to whole purchasable units.
 */
object MaterialCalculator {

    const val BOARD_WIDTH_M = 1.2
    const val BOARD_LENGTH_M = 2.5
    const val BOARD_AREA_SQ_M = BOARD_WIDTH_M * BOARD_LENGTH_M // 3.0 m²
    const val PROFILE_LENGTH_M = 3.0
    const val CD_SPACING_M = 0.6
    const val HANGERS_PER_SQ_M = 1.2
    const val SCREWS_PER_SQ_M = 18.0
    const val COMPOUND_KG_PER_SQ_M = 0.45

    data class MaterialEstimate(
        val areaSqM: Double,
        val areaWithWasteSqM: Double,
        val perimeterM: Double,
        val wastePercent: Int,
        val gypsumBoards: Int,
        val cdProfiles3m: Int,
        val udTracks3m: Int,
        val hangers: Int,
        val screws: Int,
        val jointCompoundKg: Int
    )

    fun calculate(
        lengthMeters: Double,
        widthMeters: Double,
        wastePercent: Int = 10
    ): MaterialEstimate? {
        if (!lengthMeters.isFinite() || !widthMeters.isFinite()) return null
        if (lengthMeters <= 0.0 || widthMeters <= 0.0) return null

        val safeWaste = wastePercent.coerceIn(0, 50)
        val wasteFactor = 1.0 + (safeWaste / 100.0)

        val area = lengthMeters * widthMeters
        val areaWithWaste = area * wasteFactor
        val perimeter = 2.0 * (lengthMeters + widthMeters)

        val gypsumBoards = ceil(areaWithWaste / BOARD_AREA_SQ_M).toInt()

        // CD 60/27 main profiles run along room length, spaced every 0.6 m across width.
        val cdRuns = ceil(widthMeters / CD_SPACING_M).toInt() + 1
        val cdTotalMeters = cdRuns * lengthMeters * wasteFactor
        val cdProfiles3m = ceil(cdTotalMeters / PROFILE_LENGTH_M).toInt()

        // UD 28/27 perimeter tracks follow the room perimeter.
        val udTracks3m = ceil((perimeter * wasteFactor) / PROFILE_LENGTH_M).toInt()

        val hangers = ceil(area * HANGERS_PER_SQ_M * wasteFactor).toInt()
        val screws = ceil(area * SCREWS_PER_SQ_M * wasteFactor).toInt()
        val jointCompoundKg = ceil(area * COMPOUND_KG_PER_SQ_M * wasteFactor).toInt()

        return MaterialEstimate(
            areaSqM = area,
            areaWithWasteSqM = areaWithWaste,
            perimeterM = perimeter,
            wastePercent = safeWaste,
            gypsumBoards = gypsumBoards,
            cdProfiles3m = cdProfiles3m,
            udTracks3m = udTracks3m,
            hangers = hangers,
            screws = screws,
            jointCompoundKg = jointCompoundKg
        )
    }
}
