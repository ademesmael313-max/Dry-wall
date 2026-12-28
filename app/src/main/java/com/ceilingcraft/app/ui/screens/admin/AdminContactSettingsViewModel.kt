package com.ceilingcraft.app.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceilingcraft.app.data.contact.ContactSettings
import com.ceilingcraft.app.data.contact.ContactSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminContactSettingsViewModel @Inject constructor(
    private val contactSettingsRepository: ContactSettingsRepository
) : ViewModel() {

    val contactSettings: StateFlow<ContactSettings> = contactSettingsRepository.contactSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ContactSettings()
        )

    fun save(settings: ContactSettings, onComplete: () -> Unit) {
        viewModelScope.launch {
            contactSettingsRepository.save(settings)
            onComplete()
        }
    }
}
