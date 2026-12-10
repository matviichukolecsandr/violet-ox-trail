package com.Wuxxiba5.Tumraf.domain.usecase

import com.Wuxxiba5.Tumraf.domain.model.Gate
import com.Wuxxiba5.Tumraf.domain.model.GateLock
import com.Wuxxiba5.Tumraf.domain.model.GateVerdict
import com.Wuxxiba5.Tumraf.domain.model.Stamp

class EvaluateGateUseCase {

    fun isOpen(lock: GateLock, token: List<Stamp>): Boolean = when (lock) {
        is GateLock.Open -> true
        is GateLock.Requires -> token.contains(lock.stamp)
        is GateLock.Forbids -> !token.contains(lock.stamp)
        is GateLock.Twice -> token.count { it == lock.stamp } >= 2
    }

    fun verdict(
        gate: Gate,
        token: List<Stamp>,
        target: List<Stamp>,
        window: Int
    ): GateVerdict {
        if (!isOpen(gate.lock, token)) {
            return when (val lock = gate.lock) {
                is GateLock.Requires -> GateVerdict.NeedsStamp(lock.stamp)
                is GateLock.Forbids -> GateVerdict.ForbidsStamp(lock.stamp)
                is GateLock.Twice -> GateVerdict.NeedsTwice(lock.stamp)
                is GateLock.Open -> GateVerdict.Opens(gate.stamp)
            }
        }
        val next = (token + gate.stamp).takeLast(window)
        return if (next == target) {
            GateVerdict.CompletesTarget(gate.stamp)
        } else {
            GateVerdict.Opens(gate.stamp)
        }
    }
}
