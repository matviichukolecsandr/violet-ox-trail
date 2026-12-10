package com.Wuxxiba5.Tumraf.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Wuxxiba5.Tumraf.data.sample.SampleData
import com.Wuxxiba5.Tumraf.domain.model.TrailOutcome
import com.Wuxxiba5.Tumraf.presentation.app.AppViewModel
import com.Wuxxiba5.Tumraf.presentation.game.GameViewModel
import com.Wuxxiba5.Tumraf.presentation.gameover.GameOverViewModel
import com.Wuxxiba5.Tumraf.presentation.menu.MenuViewModel
import com.Wuxxiba5.Tumraf.presentation.rules.RulesViewModel
import com.Wuxxiba5.Tumraf.presentation.settings.SettingsViewModel
import com.Wuxxiba5.Tumraf.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val trailIndex: Int = 0,
    private val outcome: TrailOutcome? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(ServiceLocator.progressRepository())

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    trailIndex,
                    ServiceLocator.progressRepository(),
                    ServiceLocator.settingsRepository()
                )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(
                    outcome ?: SampleData.emptyOutcome,
                    ServiceLocator.settingsRepository()
                )

            modelClass.isAssignableFrom(RulesViewModel::class.java) ->
                RulesViewModel(ServiceLocator.settingsRepository())

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(ServiceLocator.settingsRepository())

            else -> error(modelClass.name)
        }
        return created as T
    }
}
