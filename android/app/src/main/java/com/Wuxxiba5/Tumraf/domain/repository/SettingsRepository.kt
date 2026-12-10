package com.Wuxxiba5.Tumraf.domain.repository

import com.Wuxxiba5.Tumraf.domain.model.GameSettings

interface SettingsRepository {
    fun settings(): GameSettings
    fun setGatePreview(enabled: Boolean)
    fun setMoveBudget(budget: Int)
    fun setHighContrast(enabled: Boolean)
}
