package com.ceilingcraft.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.ceilingcraft.app.data.local.CeilingCraftDatabase
import com.ceilingcraft.app.data.local.FavoriteDao
import com.ceilingcraft.app.data.repository.DesignRepository
import com.ceilingcraft.app.data.repository.LocalDesignRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ceiling_craft_settings")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.dataStore

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): CeilingCraftDatabase {
        return Room.databaseBuilder(
            context,
            CeilingCraftDatabase::class.java,
            "ceiling_craft.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideFavoriteDao(database: CeilingCraftDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    @Singleton
    fun provideDesignRepository(favoriteDao: FavoriteDao): DesignRepository {
        return LocalDesignRepository(favoriteDao)
    }
}
