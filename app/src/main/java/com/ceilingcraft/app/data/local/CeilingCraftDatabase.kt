package com.ceilingcraft.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CeilingCraftDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}
