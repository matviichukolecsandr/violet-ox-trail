package com.Wuxxiba5.Tumraf.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wuxxiba5.Tumraf.core.di.AppViewModelFactory
import com.Wuxxiba5.Tumraf.core.navigation.Screen
import com.Wuxxiba5.Tumraf.core.theme.InkDeep
import com.Wuxxiba5.Tumraf.presentation.game.GameRoute
import com.Wuxxiba5.Tumraf.presentation.gameover.GameOverRoute
import com.Wuxxiba5.Tumraf.presentation.menu.MenuRoute
import com.Wuxxiba5.Tumraf.presentation.rules.RulesRoute
import com.Wuxxiba5.Tumraf.presentation.settings.SettingsRoute
import com.Wuxxiba5.Tumraf.presentation.splash.SplashRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is Screen.Game) {
                    (fadeIn(tween(durationMillis = 280)) +
                        slideInVertically(tween(durationMillis = 280)) { full -> full / 12 }
                        ) togetherWith fadeOut(tween(durationMillis = 220))
                } else {
                    fadeIn(tween(durationMillis = 320)) togetherWith
                        fadeOut(tween(durationMillis = 320))
                }
            },
            label = "trail_screen"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashRoute(
                    onFinished = { appViewModel.replace(Screen.Menu) }
                )

                is Screen.Menu -> MenuRoute(
                    onPlay = { index -> appViewModel.navigate(Screen.Game(index)) },
                    onRules = { appViewModel.navigate(Screen.Rules) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                is Screen.Game -> GameRoute(
                    trailIndex = current.trailIndex,
                    onGameOver = { outcome -> appViewModel.replace(Screen.GameOver(outcome)) },
                    onQuit = { appViewModel.goMenu() }
                )

                is Screen.GameOver -> GameOverRoute(
                    outcome = current.outcome,
                    onPlayAgain = { index -> appViewModel.replace(Screen.Game(index)) },
                    onMenu = { appViewModel.goMenu() }
                )

                is Screen.Rules -> RulesRoute(
                    onMenu = { appViewModel.goMenu() }
                )

                is Screen.Settings -> SettingsRoute(
                    onMenu = { appViewModel.goMenu() }
                )
            }
        }
    }
}
