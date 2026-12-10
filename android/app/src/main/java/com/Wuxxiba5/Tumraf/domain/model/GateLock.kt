package com.Wuxxiba5.Tumraf.domain.model

sealed interface GateLock {
    data object Open : GateLock
    data class Requires(val stamp: Stamp) : GateLock
    data class Forbids(val stamp: Stamp) : GateLock
    data class Twice(val stamp: Stamp) : GateLock
}
