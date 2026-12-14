package com.edenpractical.comms.transport

/**
 * Synthetic policy rehearsal only. Inputs are caller claims, not proof.
 * Test source only: cannot own a socket, service, microphone or real authority.
 */
internal class ReceiveOnlyTransitionRehearsal {
    class Token
    enum class Phase { FOREGROUND, PREPARING, RECEIVE_ONLY, RETURNING, CLOSED }
    private var current: Token? = null
    private var phase = Phase.CLOSED

    @Synchronized fun beginSyntheticVerified(): Token {
        check(current == null)
        return Token().also { current = it; phase = Phase.FOREGROUND }
    }

    @Synchronized fun request(token: Token, explicitChoice: Boolean, visible: Boolean): Boolean {
        if (current !== token || phase != Phase.FOREGROUND || !explicitChoice || !visible) return false
        phase = Phase.PREPARING
        return true
    }

    @Synchronized fun completeHandoff(
        token: Token, micReleased: Boolean, floorCanceled: Boolean,
        serviceEligible: Boolean, notificationVisible: Boolean, stillVerified: Boolean
    ): Boolean {
        if (current !== token || phase != Phase.PREPARING) return false
        if (!(micReleased && floorCanceled && serviceEligible && notificationVisible && stillVerified)) {
            terminate(token)
            return false
        }
        phase = Phase.RECEIVE_ONLY
        return true
    }

    @Synchronized fun requestReturn(token: Token, visible: Boolean): Boolean {
        if (current !== token || phase != Phase.RECEIVE_ONLY || !visible) return false
        phase = Phase.RETURNING
        return true
    }

    @Synchronized fun completeReturn(token: Token, visible: Boolean, stillVerified: Boolean): Boolean {
        if (current !== token || phase != Phase.RETURNING) return false
        if (!visible || !stillVerified) {
            terminate(token)
            return false
        }
        phase = Phase.FOREGROUND
        return true
    }

    @Synchronized fun terminate(token: Token): Boolean {
        if (current !== token) return false
        current = null
        phase = Phase.CLOSED
        return true
    }

    @Synchronized fun snapshot(): Phase = phase
    // These predicates describe proposed policy only, never hardware permission.
    @Synchronized fun mayConsiderTransmit(token: Token): Boolean =
        current === token && phase == Phase.FOREGROUND
    @Synchronized fun mayReceiveInBackground(token: Token): Boolean =
        current === token && phase == Phase.RECEIVE_ONLY
}
