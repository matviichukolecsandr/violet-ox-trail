package com.Wuxxiba5.Tumraf.domain.model

sealed interface GateVerdict {
    data object Idle : GateVerdict
    data object Unreachable : GateVerdict
    data object AlreadyWalked : GateVerdict
    data class Opens(val stamp: Stamp) : GateVerdict
    data class CompletesTarget(val stamp: Stamp) : GateVerdict
    data class NeedsStamp(val stamp: Stamp) : GateVerdict
    data class ForbidsStamp(val stamp: Stamp) : GateVerdict
    data class NeedsTwice(val stamp: Stamp) : GateVerdict
}
