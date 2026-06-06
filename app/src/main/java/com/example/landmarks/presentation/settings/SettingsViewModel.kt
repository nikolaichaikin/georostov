package com.example.landmarks.presentation.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.landmarks.domain.repository.HistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val confidenceThreshold: Float = 0.10f,
    val autoSaveHistory: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    companion object {
        val THRESHOLD_KEY = floatPreferencesKey("confidence_threshold")
        val AUTOSAVE_KEY = booleanPreferencesKey("auto_save_history")
    }

    val state: StateFlow<SettingsUiState> = dataStore.data.map { prefs ->
        SettingsUiState(
            confidenceThreshold = prefs[THRESHOLD_KEY] ?: 0.10f,
            autoSaveHistory = prefs[AUTOSAVE_KEY] ?: false
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, SettingsUiState())

    fun setThreshold(value: Float) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[THRESHOLD_KEY] = value
            }
        }
    }

    fun setAutoSave(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[AUTOSAVE_KEY] = enabled
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
        }
    }
}
