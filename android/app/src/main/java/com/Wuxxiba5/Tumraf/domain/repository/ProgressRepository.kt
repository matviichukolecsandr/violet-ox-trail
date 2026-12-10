package com.Wuxxiba5.Tumraf.domain.repository

interface ProgressRepository {
    fun bestFortune(): Int
    fun trailsWalked(): Int
    fun bestStreak(): Int
    fun recordTrail(fortune: Int, streak: Int): Boolean
}
