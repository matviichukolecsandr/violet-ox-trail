package com.Wuxxiba5.Tumraf.domain.model

enum class TrailEnding {
    WIN,
    OUT_OF_CHARGES,
    OUT_OF_MOVES,
    OUT_OF_ROUTE
}

data class TrailOutcome(
    val ending: TrailEnding,
    val fortune: Int,
    val movesUsed: Int,
    val moveBudget: Int,
    val bestStreak: Int,
    val finalToken: List<Stamp>,
    val target: List<Stamp>,
    val matched: Boolean,
    val newBest: Boolean,
    val seed: Long,
    val trailIndex: Int
)
