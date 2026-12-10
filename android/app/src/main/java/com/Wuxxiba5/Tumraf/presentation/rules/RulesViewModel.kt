package com.Wuxxiba5.Tumraf.presentation.rules

import androidx.lifecycle.ViewModel
import com.Wuxxiba5.Tumraf.domain.model.GameSettings
import com.Wuxxiba5.Tumraf.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RulesViewModel(
    settings: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(settings.settings())
    val state: StateFlow<GameSettings> = _state.asStateFlow()
}
