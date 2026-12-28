package com.ceilingcraft.app.data.repository

import com.ceilingcraft.app.domain.model.CeilingDesign
import kotlinx.coroutines.flow.Flow

interface DesignRepository {
    fun observeDesigns(): Flow<List<CeilingDesign>>
    fun observeDesignById(id: String): Flow<CeilingDesign?>
    fun observeRelatedDesigns(design: CeilingDesign, limit: Int = 4): Flow<List<CeilingDesign>>
    suspend fun toggleFavorite(designId: String)
}
