package com.ceilingcraft.app.data.repository

import com.ceilingcraft.app.data.local.FavoriteDao
import com.ceilingcraft.app.data.local.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeFavoriteDao : FavoriteDao {
    private val ids = MutableStateFlow<Set<String>>(emptySet())

    override fun observeFavoriteIds(): Flow<List<String>> = ids.map { it.toList() }

    override suspend fun isFavorite(designId: String): Boolean = designId in ids.value

    override suspend fun addFavorite(favorite: FavoriteEntity) {
        ids.value = ids.value + favorite.designId
    }

    override suspend fun removeFavorite(designId: String) {
        ids.value = ids.value - designId
    }
}

class LocalDesignRepositoryTest {

    @Test
    fun `observeDesigns emits all 8 sample designs`() = runTest {
        val repo = LocalDesignRepository(FakeFavoriteDao())
        val designs = repo.observeDesigns().first()
        assertEquals(8, designs.size)
    }

    @Test
    fun `toggleFavorite adds and removes design from favorites`() = runTest {
        val repo = LocalDesignRepository(FakeFavoriteDao())
        val targetId = "design-01"

        val before = repo.observeDesignById(targetId).first()
        assertNotNull(before)
        assertFalse(before!!.isFavorite)

        repo.toggleFavorite(targetId)
        val afterAdd = repo.observeDesignById(targetId).first()
        assertTrue(afterAdd!!.isFavorite)

        repo.toggleFavorite(targetId)
        val afterRemove = repo.observeDesignById(targetId).first()
        assertFalse(afterRemove!!.isFavorite)
    }

    @Test
    fun `observeRelatedDesigns excludes current design and respects limit`() = runTest {
        val repo = LocalDesignRepository(FakeFavoriteDao())
        val current = repo.observeDesignById("design-01").first()!!
        val related = repo.observeRelatedDesigns(current, limit = 4).first()

        assertEquals(4, related.size)
        assertTrue(related.none { it.id == current.id })
    }
}
