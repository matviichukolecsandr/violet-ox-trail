package com.Wuxxiba5.Tumraf.data.repository

import com.Wuxxiba5.Tumraf.data.local.PreferencesStore
import com.Wuxxiba5.Tumraf.domain.repository.ProgressRepository

class ProgressRepositoryImpl(
    private val store: PreferencesStore
) : ProgressRepository {

    override fun bestFortune(): Int = store.readInt(KEY_BEST_FORTUNE, 0)

    override fun trailsWalked(): Int = store.readInt(KEY_TRAILS_WALKED, 0)

    override fun bestStreak(): Int = store.readInt(KEY_BEST_STREAK, 0)

    override fun recordTrail(fortune: Int, streak: Int): Boolean {
        store.writeInt(KEY_TRAILS_WALKED, trailsWalked() + 1)
        if (streak > bestStreak()) store.writeInt(KEY_BEST_STREAK, streak)
        val improved = fortune > bestFortune()
        if (improved) store.writeInt(KEY_BEST_FORTUNE, fortune)
        return improved
    }

    private companion object {
        const val KEY_BEST_FORTUNE = "best_fortune"
        const val KEY_TRAILS_WALKED = "trails_walked"
        const val KEY_BEST_STREAK = "best_streak"
    }
}
