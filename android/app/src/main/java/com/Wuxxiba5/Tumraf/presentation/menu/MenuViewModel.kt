package com.Wuxxiba5.Tumraf.presentation.menu

import androidx.lifecycle.ViewModel
import com.Wuxxiba5.Tumraf.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val walked = progress.trailsWalked()
        _state.update {
            it.copy(
                bestFortune = progress.bestFortune(),
                trailsWalked = walked,
                bestStreak = progress.bestStreak(),
                nextTrailIndex = walked + 1
            )
        }
    }
}
