package com.Wuxxiba5.Tumraf.domain.usecase

import com.Wuxxiba5.Tumraf.domain.model.Gate
import com.Wuxxiba5.Tumraf.domain.model.Stamp
import com.Wuxxiba5.Tumraf.domain.model.TrailBoard

class SolveTrailUseCase(
    private val evaluate: EvaluateGateUseCase = EvaluateGateUseCase(),
    private val moves: ApplyMoveUseCase = ApplyMoveUseCase()
) {

    fun reachableTokens(
        gates: List<Gate>,
        rows: Int,
        cols: Int,
        startColumn: Int,
        budget: Int,
        window: Int
    ): Map<List<Stamp>, Int> {
        val shortest = HashMap<List<Stamp>, Int>()
        val visited = HashSet<Int>()

        fun walk(row: Int, col: Int, token: List<Stamp>, used: Int) {
            if (used > 0 && token.size == window) {
                val known = shortest[token]
                if (known == null || used < known) shortest[token] = used
            }
            if (used >= budget) return
            for (index in moves.stepsFrom(row, col, rows, cols)) {
                if (!visited.add(index)) continue
                val gate = gates[index]
                if (evaluate.isOpen(gate.lock, token)) {
                    walk(gate.row, gate.col, moves.nextToken(token, gate.stamp, window), used + 1)
                }
                visited.remove(index)
            }
        }

        walk(rows, startColumn, emptyList(), 0)
        return shortest
    }

    fun isSolvable(board: TrailBoard, window: Int): Boolean {
        val reachable = reachableTokens(
            board.gates,
            board.rows,
            board.cols,
            board.startColumn,
            board.moveBudget,
            window
        )
        val cost = reachable[board.target] ?: return false
        return cost >= 3 && cost <= board.moveBudget - 1
    }
}
