package com.ceilingcraft.app.domain.model

enum class RoomCategory(val label: String) {
    LIVING_ROOM("Living room"),
    BEDROOM("Bedroom"),
    KITCHEN("Kitchen"),
    OFFICE("Office"),
    HALL("Hall"),
    CORRIDOR("Corridor"),
    COMMERCIAL("Commercial")
}

enum class CeilingStyle(val label: String) {
    MODERN("Modern"),
    CLASSIC("Classic"),
    MINIMAL("Minimal"),
    COFFERED("Coffered"),
    TRAY("Tray"),
    CURVED("Curved"),
    LED_COVE("LED cove")
}

enum class Difficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

data class BuildStep(
    val order: Int,
    val title: String,
    val description: String
)

data class CeilingDesign(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val room: RoomCategory,
    val style: CeilingStyle,
    val difficulty: Difficulty,
    val estimatedTime: String,
    val imageUrls: List<String>,
    val videoUrl: String,
    val materials: List<String>,
    val tools: List<String>,
    val steps: List<BuildStep>,
    val safetyTips: List<String>,
    val isFeatured: Boolean = false,
    val isFavorite: Boolean = false
)
