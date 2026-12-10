package com.Wuxxiba5.Tumraf.domain.usecase

import com.Wuxxiba5.Tumraf.domain.model.Stamp

class ApplyMoveUseCase {

    fun nextToken(token: List<Stamp>, stamp: Stamp, window: Int): List<Stamp> =
        (token + stamp).takeLast(window)

    fun isStep(
        fromRow: Int,
        fromCol: Int,
        toRow: Int,
        toCol: Int,
        rows: Int,
        cols: Int
    ): Boolean {
        if (toRow !in 0 until rows || toCol !in 0 until cols) return false
        if (toRow == fromRow - 1 && toCol == fromCol) return true
        if (fromRow >= rows) return false
        return toRow == fromRow && (toCol == fromCol - 1 || toCol == fromCol + 1)
    }

    fun stepsFrom(
        row: Int,
        col: Int,
        rows: Int,
        cols: Int
    ): List<Int> {
        val steps = ArrayList<Int>(3)
        if (row - 1 >= 0) steps.add((row - 1) * cols + col)
        if (row < rows) {
            if (col - 1 >= 0) steps.add(row * cols + col - 1)
            if (col + 1 < cols) steps.add(row * cols + col + 1)
        }
        return steps
    }
}
