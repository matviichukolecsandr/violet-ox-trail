package com.Wuxxiba5.Tumraf.presentation.game

import com.Wuxxiba5.Tumraf.core.config.GameConfig
import com.Wuxxiba5.Tumraf.domain.model.GameSettings
import com.Wuxxiba5.Tumraf.domain.model.GateVerdict
import com.Wuxxiba5.Tumraf.domain.model.Stamp
import com.Wuxxiba5.Tumraf.domain.model.TrailBoard
import com.Wuxxiba5.Tumraf.core.ui.GateVisual
import com.Wuxxiba5.Tumraf.domain.usecase.ApplyMoveUseCase
import com.Wuxxiba5.Tumraf.domain.usecase.EvaluateGateUseCase

private val stepRules = ApplyMoveUseCase()
private val lockRules = EvaluateGateUseCase()

enum class GamePhase {
    GENERATING,
    PLAYING,
    WALKING,
    HELD,
    WON,
    LOST
}

data class GameUiState(
    val phase: GamePhase = GamePhase.GENERATING,
    val board: TrailBoard? = null,
    val oxRow: Int = GameConfig.ROWS,
    val oxCol: Int = GameConfig.START_COLUMN,
    val facingLeft: Boolean = false,
    val walked: Set<Int> = emptySet(),
    val hoofprint: List<Stamp> = emptyList(),
    val movesUsed: Int = 0,
    val charges: Int = GameConfig.MAX_CHARGES,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val multiplier: Float = 1f,
    val fortune: Int = 0,
    val selected: Int? = null,
    val verdict: GateVerdict = GateVerdict.Idle,
    val rewindAvailable: Boolean = true,
    val shakingGate: Int? = null,
    val flashingGate: Int? = null,
    val lanternsTaken: Set<Int> = emptySet(),
    val idleWarning: Boolean = false,
    val paused: Boolean = false,
    val quitAsked: Boolean = false,
    val settings: GameSettings = GameSettings()
) {
    val token: List<Stamp>
        get() = hoofprint.takeLast(GameConfig.TOKEN_WINDOW)

    val movesLeft: Int
        get() = (board?.moveBudget ?: settings.moveBudget) - movesUsed

    val interactive: Boolean
        get() = phase == GamePhase.PLAYING && !paused && !quitAsked

    val incomingStamp: Stamp?
        get() {
            val chosen = selected ?: return null
            val laid = board ?: return null
            val gate = laid.gates[chosen]
            return if (visualOf(chosen) == GateVisual.OPEN) gate.stamp else null
        }

    fun visualOf(index: Int): GateVisual {
        val laid = board ?: return GateVisual.UNREACHABLE
        if (walked.contains(index)) return GateVisual.WALKED
        val gate = laid.gates[index]
        val reachable = stepRules.isStep(oxRow, oxCol, gate.row, gate.col, laid.rows, laid.cols)
        if (!reachable) return GateVisual.UNREACHABLE
        return if (lockRules.isOpen(gate.lock, token)) GateVisual.OPEN else GateVisual.HELD
    }
}
