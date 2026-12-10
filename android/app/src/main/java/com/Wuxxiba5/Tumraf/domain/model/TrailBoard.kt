package com.Wuxxiba5.Tumraf.domain.model

data class TrailBoard(
    val gates: List<Gate>,
    val target: List<Stamp>,
    val startColumn: Int,
    val seed: Long,
    val moveBudget: Int,
    val rows: Int,
    val cols: Int
) {
    fun indexOf(row: Int, col: Int): Int = row * cols + col

    fun gateAt(row: Int, col: Int): Gate? =
        if (row in 0 until rows && col in 0 until cols) gates[indexOf(row, col)] else null
}
