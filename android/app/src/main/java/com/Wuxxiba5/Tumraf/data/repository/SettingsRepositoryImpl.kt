package com.Wuxxiba5.Tumraf.data.repository

import com.Wuxxiba5.Tumraf.core.config.GameConfig
import com.Wuxxiba5.Tumraf.data.local.PreferencesStore
import com.Wuxxiba5.Tumraf.domain.model.GameSettings
import com.Wuxxiba5.Tumraf.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val store: PreferencesStore
) : SettingsRepository {

    override fun settings(): GameSettings = GameSettings(
        gatePreview = store.readBoolean(KEY_PREVIEW, true),
        moveBudget = store.readInt(KEY_BUDGET, GameConfig.BUDGET_STANDARD),
        highContrast = store.readBoolean(KEY_CONTRAST, false)
    )

    override fun setGatePreview(enabled: Boolean) {
        store.writeBoolean(KEY_PREVIEW, enabled)
    }

    override fun setMoveBudget(budget: Int) {
        store.writeInt(KEY_BUDGET, budget)
    }

    override fun setHighContrast(enabled: Boolean) {
        store.writeBoolean(KEY_CONTRAST, enabled)
    }

    private companion object {
        const val KEY_PREVIEW = "gate_preview"
        const val KEY_BUDGET = "move_budget"
        const val KEY_CONTRAST = "high_contrast"
    }
}
