package com.ceilingcraft.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceilingcraft.app.data.repository.DesignRepository
import com.ceilingcraft.app.domain.model.CeilingDesign
import com.ceilingcraft.app.domain.model.CeilingStyle
import com.ceilingcraft.app.domain.model.Difficulty
import com.ceilingcraft.app.domain.model.RoomCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val selectedRoom: RoomCategory? = null,
    val selectedStyle: CeilingStyle? = null,
    val selectedDifficulty: Difficulty? = null,
    val results: List<CeilingDesign> = emptyList()
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val designRepository: DesignRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedRoom = MutableStateFlow<RoomCategory?>(null)
    private val selectedStyle = MutableStateFlow<CeilingStyle?>(null)
    private val selectedDifficulty = MutableStateFlow<Difficulty?>(null)

    val uiState: StateFlow<SearchUiState> = combine(
        designRepository.observeDesigns(),
        query,
        selectedRoom,
        selectedStyle,
        selectedDifficulty
    ) { designs, q, room, style, difficulty ->
        val trimmed = q.trim()
        val filtered = designs.filter { design ->
            val matchesQuery = trimmed.isEmpty() ||
                design.title.contains(trimmed, ignoreCase = true) ||
                design.description.contains(trimmed, ignoreCase = true) ||
                design.room.label.contains(trimmed, ignoreCase = true) ||
                design.style.label.contains(trimmed, ignoreCase = true)
            val matchesRoom = room == null || design.room == room
            val matchesStyle = style == null || design.style == style
            val matchesDifficulty = difficulty == null || design.difficulty == difficulty
            matchesQuery && matchesRoom && matchesStyle && matchesDifficulty
        }
        SearchUiState(
            query = q,
            selectedRoom = room,
            selectedStyle = style,
            selectedDifficulty = difficulty,
            results = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState()
    )

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun toggleRoom(room: RoomCategory) {
        selectedRoom.value = if (selectedRoom.value == room) null else room
    }

    fun toggleStyle(style: CeilingStyle) {
        selectedStyle.value = if (selectedStyle.value == style) null else style
    }

    fun toggleDifficulty(difficulty: Difficulty) {
        selectedDifficulty.value = if (selectedDifficulty.value == difficulty) null else difficulty
    }

    fun clearAll() {
        query.value = ""
        selectedRoom.value = null
        selectedStyle.value = null
        selectedDifficulty.value = null
    }

    fun toggleFavorite(designId: String) {
        viewModelScope.launch {
            designRepository.toggleFavorite(designId)
        }
    }
}
