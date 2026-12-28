package com.ceilingcraft.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val designId: String,
    val savedAtEpochMs: Long = System.currentTimeMillis()
)
