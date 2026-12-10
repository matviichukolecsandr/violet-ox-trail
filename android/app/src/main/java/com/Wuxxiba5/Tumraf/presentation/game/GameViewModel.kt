package com.Wuxxiba5.Tumraf.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Wuxxiba5.Tumraf.core.config.GameConfig
import com.Wuxxiba5.Tumraf.data.sample.SampleData
import com.Wuxxiba5.Tumraf.domain.model.Gate
import com.Wuxxiba5.Tumraf.domain.model.GateVerdict
import com.Wuxxiba5.Tumraf.domain.model.TrailBoard
import com.Wuxxiba5.Tumraf.domain.model.TrailEnding
import com.Wuxxiba5.Tumraf.domain.model.TrailOutcome
import com.Wuxxiba5.Tumraf.domain.repository.ProgressRepository
import com.Wuxxiba5.Tumraf.domain.repository.SettingsRepository
import com.Wuxxiba5.Tumraf.domain.usecase.ApplyMoveUseCase
import com.Wuxxiba5.Tumraf.domain.usecase.EvaluateGateUseCase
import com.Wuxxiba5.Tumraf.domain.usecase.GenerateTrailUseCase
import com.Wuxxiba5.Tumraf.domain.usecase.ScoreTrailUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class MoveRecord(
    val gateIndex: Int,
    val oxRow: Int,
    val oxCol: Int,
    val facingLeft: Boolean,
    val fortune: Int,
    val lanternsTaken: Set<Int>
)

class GameViewModel(
    private val trailIndex: Int,
    private val progress: ProgressRepository,
    settingsSource: SettingsRepository
) : ViewModel() {

    private val generator = GenerateTrailUseCase()
    private val evaluator = EvaluateGateUseCase()
    private val rules = ApplyMoveUseCase()
    private val scorer = ScoreTrailUseCase()

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val outcomeChannel = Channel<TrailOutcome>(Channel.BUFFERED)
    val outcomes: Flow<TrailOutcome> = outcomeChannel.receiveAsFlow()

    private val history = ArrayDeque<MoveRecord>()
    private var idleJob: Job? = null
    private var ended = false

    init {
        val stored = settingsSource.settings()
        _state.update { it.copy(settings = stored) }
        viewModelScope.launch {
            delay(GameConfig.GENERATION_HOLD_MS)
            val laid = withContext(Dispatchers.Default) {
                generator.generateOrNull(
                    trailIndex = trailIndex,
                    budget = stored.moveBudget,
                    rows = GameConfig.ROWS,
                    cols = GameConfig.COLS,
                    startColumn = GameConfig.START_COLUMN,
                    window = GameConfig.TOKEN_WINDOW,
                    lanterns = GameConfig.LANTERNS_PER_BOARD,
                    attempts = GameConfig.MAX_GENERATION_ATTEMPTS
                )
            } ?: SampleData.fallbackTrail(stored.moveBudget)
            _state.update { it.copy(board = laid, phase = GamePhase.PLAYING) }
            armIdle()
        }
    }

    fun onGateTap(index: Int) {
        val current = _state.value
        if (!current.interactive) return
        val board = current.board ?: return
        if (index !in board.gates.indices) return
        val gate = board.gates[index]
        _state.update { it.copy(selected = index, verdict = verdictFor(current, board, gate, index)) }
    }

    fun onGo() {
        val current = _state.value
        if (!current.interactive) return
        val board = current.board ?: return
        val chosen = current.selected?.takeIf { isLegalStep(current, board, it) } ?: autoPick(current)
        if (chosen == null) {
            startEnding(TrailEnding.OUT_OF_ROUTE)
            return
        }
        val gate = board.gates[chosen]
        if (evaluator.isOpen(gate.lock, current.token)) {
            walkThrough(current, board, gate, chosen)
        } else {
            forceGate(current, gate, chosen)
        }
    }

    fun onRewind() {
        val current = _state.value
        if (!current.interactive || !current.rewindAvailable) return
        val record = history.removeLastOrNull() ?: return
        _state.update {
            it.copy(
                oxRow = record.oxRow,
                oxCol = record.oxCol,
                facingLeft = record.facingLeft,
                walked = it.walked - record.gateIndex,
                hoofprint = it.hoofprint.dropLast(1),
                movesUsed = (it.movesUsed - 1).coerceAtLeast(0),
                fortune = record.fortune,
                lanternsTaken = record.lanternsTaken,
                rewindAvailable = false,
                selected = null,
                verdict = GateVerdict.Idle,
                idleWarning = false
            )
        }
        armIdle()
    }

    fun onPauseOpen() {
        if (_state.value.phase != GamePhase.PLAYING) return
        idleJob?.cancel()
        idleJob = null
        _state.update { it.copy(paused = true, selected = null) }
    }

    fun onPauseClose() {
        if (!_state.value.paused) return
        _state.update { it.copy(paused = false) }
        armIdle()
    }

    fun onQuitAsk() {
        if (_state.value.phase != GamePhase.PLAYING) return
        idleJob?.cancel()
        idleJob = null
        _state.update { it.copy(quitAsked = true, selected = null) }
    }

    fun onQuitCancel() {
        if (!_state.value.quitAsked) return
        _state.update { it.copy(quitAsked = false) }
        armIdle()
    }

    fun pause() {
        idleJob?.cancel()
        idleJob = null
    }

    private fun verdictFor(
        current: GameUiState,
        board: TrailBoard,
        gate: Gate,
        index: Int
    ): GateVerdict = when {
        current.walked.contains(index) -> GateVerdict.AlreadyWalked
        !rules.isStep(
            current.oxRow,
            current.oxCol,
            gate.row,
            gate.col,
            board.rows,
            board.cols
        ) -> GateVerdict.Unreachable

        else -> evaluator.verdict(gate, current.token, board.target, GameConfig.TOKEN_WINDOW)
    }

    private fun isLegalStep(current: GameUiState, board: TrailBoard, index: Int): Boolean {
        if (current.walked.contains(index)) return false
        val gate = board.gates[index]
        return rules.isStep(
            current.oxRow,
            current.oxCol,
            gate.row,
            gate.col,
            board.rows,
            board.cols
        )
    }

    private fun autoPick(current: GameUiState): Int? =
        rules.stepsFrom(current.oxRow, current.oxCol, GameConfig.ROWS, GameConfig.COLS)
            .firstOrNull { !current.walked.contains(it) }

    private fun walkThrough(
        current: GameUiState,
        board: TrailBoard,
        gate: Gate,
        index: Int
    ) {
        history.addLast(
            MoveRecord(
                gateIndex = index,
                oxRow = current.oxRow,
                oxCol = current.oxCol,
                facingLeft = current.facingLeft,
                fortune = current.fortune,
                lanternsTaken = current.lanternsTaken
            )
        )
        val streak = current.streak + 1
        val multiplier = scorer.multiplierFor(streak)
        val takesLantern = gate.hasLantern && !current.lanternsTaken.contains(index)
        val gained = if (takesLantern) {
            scorer.lanternPayout(GameConfig.LANTERN_FORTUNE, multiplier)
        } else {
            0
        }
        val hoofprint = current.hoofprint + gate.stamp
        val moves = current.movesUsed + 1
        _state.update {
            it.copy(
                phase = GamePhase.WALKING,
                oxRow = gate.row,
                oxCol = gate.col,
                facingLeft = gate.col < current.oxCol,
                walked = it.walked + index,
                hoofprint = hoofprint,
                movesUsed = moves,
                streak = streak,
                bestStreak = maxOf(it.bestStreak, streak),
                multiplier = multiplier,
                fortune = it.fortune + gained,
                lanternsTaken = if (takesLantern) it.lanternsTaken + index else it.lanternsTaken,
                selected = null,
                verdict = GateVerdict.Idle,
                flashingGate = index,
                idleWarning = false
            )
        }
        armIdle()
        viewModelScope.launch {
            delay(GameConfig.MOVE_ANIMATION_MS)
            _state.update { it.copy(flashingGate = null) }
            val settled = _state.value
            when {
                settled.token == board.target -> startEnding(TrailEnding.WIN)
                moves >= board.moveBudget -> startEnding(TrailEnding.OUT_OF_MOVES)
                autoPick(settled) == null -> startEnding(TrailEnding.OUT_OF_ROUTE)
                else -> _state.update { it.copy(phase = GamePhase.PLAYING) }
            }
        }
    }

    private fun forceGate(current: GameUiState, gate: Gate, index: Int) {
        val charges = current.charges - 1
        val reason = evaluator.verdict(
            gate,
            current.token,
            current.board?.target.orEmpty(),
            GameConfig.TOKEN_WINDOW
        )
        _state.update {
            it.copy(
                phase = GamePhase.HELD,
                charges = charges,
                streak = 0,
                multiplier = 1f,
                selected = null,
                verdict = reason,
                shakingGate = index,
                idleWarning = false
            )
        }
        viewModelScope.launch {
            delay(GameConfig.HELD_ANIMATION_MS)
            _state.update { it.copy(shakingGate = null) }
            if (charges <= 0) {
                startEnding(TrailEnding.OUT_OF_CHARGES)
            } else {
                _state.update { it.copy(phase = GamePhase.PLAYING) }
            }
        }
    }

    private fun armIdle() {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(GameConfig.IDLE_WARN_MS)
            _state.update { it.copy(idleWarning = true) }
            delay(GameConfig.IDLE_DRAIN_MS)
            drainIdleCharge()
        }
    }

    private fun drainIdleCharge() {
        val current = _state.value
        if (ended) return
        val charges = current.charges - 1
        _state.update {
            it.copy(
                charges = charges,
                streak = 0,
                multiplier = 1f,
                idleWarning = false
            )
        }
        if (charges <= 0) {
            startEnding(TrailEnding.OUT_OF_CHARGES)
        } else {
            armIdle()
        }
    }

    private fun startEnding(ending: TrailEnding) {
        if (ended) return
        ended = true
        viewModelScope.launch {
            _state.update {
                it.copy(
                    phase = if (ending == TrailEnding.WIN) GamePhase.WON else GamePhase.LOST,
                    selected = null,
                    shakingGate = null,
                    idleWarning = false
                )
            }
            delay(
                if (ending == TrailEnding.WIN) GameConfig.WIN_HOLD_MS else GameConfig.LOSS_HOLD_MS
            )
            deliver(ending)
        }
        val running = idleJob
        idleJob = null
        running?.cancel()
    }

    private fun deliver(ending: TrailEnding) {
        val current = _state.value
        val board = current.board
        val target = board?.target.orEmpty()
        val budget = board?.moveBudget ?: current.settings.moveBudget
        val raw = if (ending == TrailEnding.WIN) {
            scorer.completionFortune(
                banked = current.fortune,
                movesLeft = (budget - current.movesUsed).coerceAtLeast(0),
                chargesLeft = current.charges.coerceAtLeast(0),
                multiplier = current.multiplier,
                bonus = GameConfig.COMPLETION_BONUS,
                perMoveLeft = GameConfig.FORTUNE_PER_MOVE_LEFT,
                perChargeLeft = GameConfig.FORTUNE_PER_CHARGE_LEFT
            )
        } else {
            current.fortune
        }
        val fortune = scorer.applyPreviewBonus(
            raw,
            current.settings.gatePreview,
            GameConfig.PREVIEW_OFF_BONUS
        )
        val newBest = progress.recordTrail(fortune, current.bestStreak)
        outcomeChannel.trySend(
            TrailOutcome(
                ending = ending,
                fortune = fortune,
                movesUsed = current.movesUsed,
                moveBudget = budget,
                bestStreak = current.bestStreak,
                finalToken = current.token,
                target = target,
                matched = current.token == target && target.isNotEmpty(),
                newBest = newBest,
                seed = board?.seed ?: 0L,
                trailIndex = trailIndex
            )
        )
    }

    override fun onCleared() {
        super.onCleared()
        idleJob?.cancel()
        idleJob = null
    }
}
