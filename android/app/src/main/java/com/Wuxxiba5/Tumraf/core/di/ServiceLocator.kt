package com.Wuxxiba5.Tumraf.core.di

import android.content.Context
import com.Wuxxiba5.Tumraf.data.local.PreferencesStore
import com.Wuxxiba5.Tumraf.data.repository.ProgressRepositoryImpl
import com.Wuxxiba5.Tumraf.data.repository.SettingsRepositoryImpl
import com.Wuxxiba5.Tumraf.domain.repository.ProgressRepository
import com.Wuxxiba5.Tumraf.domain.repository.SettingsRepository

object ServiceLocator {

    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null

    fun init(context: Context) {
        if (progress != null && settings != null) return
        val store = PreferencesStore(context.applicationContext)
        progress = ProgressRepositoryImpl(store)
        settings = SettingsRepositoryImpl(store)
    }

    fun progressRepository(): ProgressRepository =
        progress ?: error(NOT_READY)

    fun settingsRepository(): SettingsRepository =
        settings ?: error(NOT_READY)

    private const val NOT_READY = "ServiceLocator.init has not been called"
}
