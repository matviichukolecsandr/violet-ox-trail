package com.Wuxxiba5.Tumraf.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Wuxxiba5.Tumraf.domain.model.TrailOutcome
import com.Wuxxiba5.Tumraf.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GameOverUiState(
    val outcome: TrailOutcome,
    val highContrast: Boolean
)

class GameOverViewModel(
    outcome: TrailOutcome,
    settingsSource: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        GameOverUiState(
            outcome = outcome,
            highContrast = settingsSource.settings().highContrast
        )
    )
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()
}
