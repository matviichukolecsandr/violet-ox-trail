package com.Wuxxiba5.Tumraf.core.navigation

import com.Wuxxiba5.Tumraf.domain.model.TrailOutcome

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object Rules : Screen
    data object Settings : Screen
    data class Game(val trailIndex: Int) : Screen
    data class GameOver(val outcome: TrailOutcome) : Screen
}
