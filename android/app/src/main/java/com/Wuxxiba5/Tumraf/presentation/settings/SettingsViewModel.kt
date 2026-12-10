package com.Wuxxiba5.Tumraf.presentation.settings

import androidx.lifecycle.ViewModel
import com.Wuxxiba5.Tumraf.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val settings: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        val stored = settings.settings()
        _state.value = SettingsUiState(
            gatePreview = stored.gatePreview,
            moveBudget = stored.moveBudget,
            highContrast = stored.highContrast
        )
    }

    fun onTogglePreview(enabled: Boolean) {
        settings.setGatePreview(enabled)
        _state.update { it.copy(gatePreview = enabled) }
    }

    fun onSelectTrailLength(budget: Int) {
        settings.setMoveBudget(budget)
        _state.update { it.copy(moveBudget = budget) }
    }

    fun onToggleHighContrast(enabled: Boolean) {
        settings.setHighContrast(enabled)
        _state.update { it.copy(highContrast = enabled) }
    }
}
