package com.Wuxxiba5.Tumraf.presentation.settings

import com.Wuxxiba5.Tumraf.core.config.GameConfig

data class SettingsUiState(
    val gatePreview: Boolean = true,
    val moveBudget: Int = GameConfig.BUDGET_STANDARD,
    val highContrast: Boolean = false
)
