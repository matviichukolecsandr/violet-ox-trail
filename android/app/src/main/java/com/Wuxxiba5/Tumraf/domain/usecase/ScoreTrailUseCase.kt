package com.Wuxxiba5.Tumraf.domain.usecase

import kotlin.math.floor

class ScoreTrailUseCase {

    fun multiplierFor(streak: Int): Float = when {
        streak >= 5 -> 2f
        streak >= 3 -> 1.5f
        else -> 1f
    }

    fun lanternPayout(base: Int, multiplier: Float): Int = floor(base * multiplier).toInt()

    fun completionFortune(
        banked: Int,
        movesLeft: Int,
        chargesLeft: Int,
        multiplier: Float,
        bonus: Int,
        perMoveLeft: Int,
        perChargeLeft: Int
    ): Int {
        val core = bonus + perMoveLeft * movesLeft + perChargeLeft * chargesLeft
        return banked + floor(core * multiplier).toInt()
    }

    fun applyPreviewBonus(fortune: Int, previewOn: Boolean, factor: Float): Int =
        if (previewOn) fortune else floor(fortune * factor).toInt()
}
