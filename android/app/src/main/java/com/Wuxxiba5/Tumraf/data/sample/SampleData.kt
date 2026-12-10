package com.Wuxxiba5.Tumraf.data.sample

import com.Wuxxiba5.Tumraf.core.config.GameConfig
import com.Wuxxiba5.Tumraf.domain.model.Gate
import com.Wuxxiba5.Tumraf.domain.model.GateLock
import com.Wuxxiba5.Tumraf.domain.model.Stamp
import com.Wuxxiba5.Tumraf.domain.model.TrailBoard
import com.Wuxxiba5.Tumraf.domain.model.TrailEnding
import com.Wuxxiba5.Tumraf.domain.model.TrailOutcome

object SampleData {

    private val fallbackGates: List<Gate> = listOf(
        Gate(0, 0, Stamp.SUN, GateLock.Forbids(Stamp.BELL), false),
        Gate(0, 1, Stamp.LEAF, GateLock.Requires(Stamp.SUN), false),
        Gate(0, 2, Stamp.MOON, GateLock.Open, false),
        Gate(0, 3, Stamp.BELL, GateLock.Twice(Stamp.LEAF), false),
        Gate(1, 0, Stamp.MOON, GateLock.Forbids(Stamp.SUN), false),
        Gate(1, 1, Stamp.BELL, GateLock.Open, false),
        Gate(1, 2, Stamp.SUN, GateLock.Requires(Stamp.MOON), false),
        Gate(1, 3, Stamp.LEAF, GateLock.Forbids(Stamp.MOON), false),
        Gate(2, 0, Stamp.BELL, GateLock.Requires(Stamp.LEAF), false),
        Gate(2, 1, Stamp.LEAF, GateLock.Open, false),
        Gate(2, 2, Stamp.SUN, GateLock.Open, true),
        Gate(2, 3, Stamp.MOON, GateLock.Twice(Stamp.SUN), false),
        Gate(3, 0, Stamp.LEAF, GateLock.Forbids(Stamp.LEAF), false),
        Gate(3, 1, Stamp.MOON, GateLock.Open, true),
        Gate(3, 2, Stamp.BELL, GateLock.Requires(Stamp.SUN), false),
        Gate(3, 3, Stamp.SUN, GateLock.Twice(Stamp.MOON), false),
        Gate(4, 0, Stamp.MOON, GateLock.Requires(Stamp.BELL), false),
        Gate(4, 1, Stamp.SUN, GateLock.Open, false),
        Gate(4, 2, Stamp.LEAF, GateLock.Forbids(Stamp.BELL), false),
        Gate(4, 3, Stamp.BELL, GateLock.Twice(Stamp.LEAF), false)
    )

    fun fallbackTrail(budget: Int): TrailBoard = TrailBoard(
        gates = fallbackGates,
        target = listOf(Stamp.MOON, Stamp.LEAF, Stamp.BELL),
        startColumn = GameConfig.START_COLUMN,
        seed = 104729L,
        moveBudget = budget,
        rows = GameConfig.ROWS,
        cols = GameConfig.COLS
    )

    val ruleHoofprint: List<Stamp> = listOf(Stamp.MOON, Stamp.SUN, Stamp.LEAF)

    val ruleTarget: List<Stamp> = listOf(Stamp.SUN, Stamp.LEAF, Stamp.BELL)

    val ruleGates: List<Gate> = listOf(
        Gate(0, 0, Stamp.MOON, GateLock.Open, false),
        Gate(0, 1, Stamp.SUN, GateLock.Requires(Stamp.SUN), false),
        Gate(0, 2, Stamp.LEAF, GateLock.Forbids(Stamp.MOON), false),
        Gate(0, 3, Stamp.BELL, GateLock.Twice(Stamp.LEAF), true)
    )

    val emptyOutcome: TrailOutcome = TrailOutcome(
        ending = TrailEnding.OUT_OF_MOVES,
        fortune = 0,
        movesUsed = 0,
        moveBudget = GameConfig.BUDGET_STANDARD,
        bestStreak = 0,
        finalToken = emptyList(),
        target = listOf(Stamp.MOON, Stamp.LEAF, Stamp.BELL),
        matched = false,
        newBest = false,
        seed = 0L,
        trailIndex = 0
    )
}
