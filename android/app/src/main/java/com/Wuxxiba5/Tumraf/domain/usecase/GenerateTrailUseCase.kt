package com.Wuxxiba5.Tumraf.domain.usecase

import com.Wuxxiba5.Tumraf.domain.model.Gate
import com.Wuxxiba5.Tumraf.domain.model.GateLock
import com.Wuxxiba5.Tumraf.domain.model.Stamp
import com.Wuxxiba5.Tumraf.domain.model.TrailBoard
import kotlin.random.Random

class GenerateTrailUseCase(
    private val solver: SolveTrailUseCase = SolveTrailUseCase()
) {

    fun generateOrNull(
        trailIndex: Int,
        budget: Int,
        rows: Int,
        cols: Int,
        startColumn: Int,
        window: Int,
        lanterns: Int,
        attempts: Int
    ): TrailBoard? {
        for (attempt in 0 until attempts) {
            val seed = (trailIndex.toLong() * 7919L) xor (attempt.toLong() * 104729L)
            val rng = Random(seed)
            val gates = layGates(rng, rows, cols, lanterns)
            val reachable = solver.reachableTokens(gates, rows, cols, startColumn, budget, window)
            val candidates = reachable
                .filter { it.value >= 3 && it.value <= budget - 1 }
                .keys
                .sortedBy { token -> token.joinToString(separator = "") { it.name } }
            if (candidates.isEmpty()) continue
            val target = candidates[rng.nextInt(candidates.size)]
            return TrailBoard(
                gates = gates,
                target = target,
                startColumn = startColumn,
                seed = seed,
                moveBudget = budget,
                rows = rows,
                cols = cols
            )
        }
        return null
    }

    private fun layGates(rng: Random, rows: Int, cols: Int, lanterns: Int): List<Gate> {
        val total = rows * cols
        val stamps = Stamp.entries
        val locks = ArrayList<GateLock>(total)
        val openCount = total / 4
        val forbidCount = total / 4
        val twiceCount = total / 5
        val requireCount = total - openCount - forbidCount - twiceCount
        repeat(openCount) { locks.add(GateLock.Open) }
        repeat(requireCount) { locks.add(GateLock.Requires(stamps[rng.nextInt(stamps.size)])) }
        repeat(forbidCount) { locks.add(GateLock.Forbids(stamps[rng.nextInt(stamps.size)])) }
        repeat(twiceCount) { locks.add(GateLock.Twice(stamps[rng.nextInt(stamps.size)])) }
        locks.shuffle(rng)
        val lanternCells = (0 until total).shuffled(rng).take(lanterns).toSet()
        return (0 until total).map { index ->
            Gate(
                row = index / cols,
                col = index % cols,
                stamp = stamps[rng.nextInt(stamps.size)],
                lock = locks[index],
                hasLantern = lanternCells.contains(index)
            )
        }
    }
}
