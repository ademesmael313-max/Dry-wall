package com.ceilingcraft.app.data.repository

import com.ceilingcraft.app.data.local.FavoriteDao
import com.ceilingcraft.app.data.local.FavoriteEntity
import com.ceilingcraft.app.data.local.SampleDesigns
import com.ceilingcraft.app.domain.model.CeilingDesign
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDesignRepository @Inject constructor(
    private val favoriteDao: FavoriteDao
) : DesignRepository {

    override fun observeDesigns(): Flow<List<CeilingDesign>> {
        return favoriteDao.observeFavoriteIds().map { favoriteIds ->
            val favSet = favoriteIds.toSet()
            SampleDesigns.all.map { design ->
                design.copy(isFavorite = design.id in favSet)
            }
        }
    }

    override fun observeDesignById(id: String): Flow<CeilingDesign?> {
        return observeDesigns().map { list -> list.firstOrNull { it.id == id } }
    }

    override fun observeRelatedDesigns(design: CeilingDesign, limit: Int): Flow<List<CeilingDesign>> {
        return observeDesigns().map { list ->
            list.filter { it.id != design.id }
                .sortedByDescending { candidate ->
                    var score = 0
                    if (candidate.room == design.room) score += 2
                    if (candidate.style == design.style) score += 2
                    if (candidate.difficulty == design.difficulty) score += 1
                    score
                }
                .take(limit)
        }
    }

    override suspend fun toggleFavorite(designId: String) {
        if (favoriteDao.isFavorite(designId)) {
            favoriteDao.removeFavorite(designId)
        } else {
            favoriteDao.addFavorite(FavoriteEntity(designId = designId))
        }
    }
}
