package com.ceilingcraft.app.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceilingcraft.app.data.repository.DesignRepository
import com.ceilingcraft.app.domain.model.CeilingDesign
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val designRepository: DesignRepository
) : ViewModel() {

    val favoriteDesigns: StateFlow<List<CeilingDesign>> = designRepository.observeDesigns()
        .map { list -> list.filter { it.isFavorite } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun toggleFavorite(designId: String) {
        viewModelScope.launch {
            designRepository.toggleFavorite(designId)
        }
    }
}
