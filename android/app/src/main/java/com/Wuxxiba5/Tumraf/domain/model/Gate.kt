package com.Wuxxiba5.Tumraf.domain.model

data class Gate(
    val row: Int,
    val col: Int,
    val stamp: Stamp,
    val lock: GateLock,
    val hasLantern: Boolean
)
