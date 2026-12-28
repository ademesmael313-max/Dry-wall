package com.ceilingcraft.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceilingcraft.app.data.repository.DesignRepository
import com.ceilingcraft.app.domain.model.CeilingDesign
import com.ceilingcraft.app.domain.model.CeilingStyle
import com.ceilingcraft.app.domain.model.RoomCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val featuredDesigns: List<CeilingDesign> = emptyList(),
    val filteredDesigns: List<CeilingDesign> = emptyList(),
    val selectedRoom: RoomCategory? = null,
    val selectedStyle: CeilingStyle? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val designRepository: DesignRepository
) : ViewModel() {

    private val selectedRoom = MutableStateFlow<RoomCategory?>(null)
    private val selectedStyle = MutableStateFlow<CeilingStyle?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        designRepository.observeDesigns(),
        selectedRoom,
        selectedStyle
    ) { designs, room, style ->
        val filtered = designs.filter { design ->
            (room == null || design.room == room) &&
                (style == null || design.style == style)
        }
        HomeUiState(
            featuredDesigns = designs.filter { it.isFeatured },
            filteredDesigns = filtered,
            selectedRoom = room,
            selectedStyle = style
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun selectRoom(room: RoomCategory?) {
        selectedRoom.value = if (selectedRoom.value == room) null else room
    }

    fun selectStyle(style: CeilingStyle?) {
        selectedStyle.value = if (selectedStyle.value == style) null else style
    }

    fun resetFilters() {
        selectedRoom.value = null
        selectedStyle.value = null
    }

    fun toggleFavorite(designId: String) {
        viewModelScope.launch {
            designRepository.toggleFavorite(designId)
        }
    }
}
