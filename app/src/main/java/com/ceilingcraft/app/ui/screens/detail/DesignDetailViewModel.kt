package com.ceilingcraft.app.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceilingcraft.app.data.contact.ContactSettings
import com.ceilingcraft.app.data.contact.ContactSettingsRepository
import com.ceilingcraft.app.data.repository.DesignRepository
import com.ceilingcraft.app.domain.model.CeilingDesign
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DesignDetailUiState(
    val design: CeilingDesign? = null,
    val relatedDesigns: List<CeilingDesign> = emptyList(),
    val contactSettings: ContactSettings = ContactSettings(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DesignDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val designRepository: DesignRepository,
    contactSettingsRepository: ContactSettingsRepository
) : ViewModel() {

    private val designId: String = checkNotNull(savedStateHandle["designId"])

    val uiState: StateFlow<DesignDetailUiState> = combine(
        designRepository.observeDesignById(designId)
            .flatMapLatest { design ->
                if (design == null) {
                    flowOf(null to emptyList())
                } else {
                    designRepository.observeRelatedDesigns(design, limit = 4)
                        .combine(flowOf(design)) { related, current -> current to related }
                }
            },
        contactSettingsRepository.contactSettingsFlow
    ) { (design, related), contact ->
        DesignDetailUiState(
            design = design,
            relatedDesigns = related,
            contactSettings = contact,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DesignDetailUiState(isLoading = true)
    )

    fun toggleFavorite(id: String = designId) {
        viewModelScope.launch {
            designRepository.toggleFavorite(id)
        }
    }
}
