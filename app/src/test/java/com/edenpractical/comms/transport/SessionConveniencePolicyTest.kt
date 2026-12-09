package com.edenpractical.comms.transport

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.edenpractical.comms.transport.SessionConveniencePolicy.Option
import com.edenpractical.comms.transport.SessionConveniencePolicy.End

class SessionConveniencePolicyTest {
    @Test fun unregisteredTokenCannotAuthorize() {
        val policy = SessionConveniencePolicy()
        val token = SessionConveniencePolicy.Token()
        for (option in Option.values()) {
            assertFalse(policy.set(token, option, true))
            assertFalse(policy.isEnabled(token, option))
        }
        assertFalse(policy.end(token, End.UNEXPECTED_LINK_LOSS))
    }

    @Test fun defaultsOffAndOptionsIndependent() {
        val policy = SessionConveniencePolicy()
        val token = policy.beginVerifiedSession()
        for (option in Option.values()) assertFalse(policy.isEnabled(token, option))
        assertTrue(policy.set(token, Option.KEEP_SCREEN_AWAKE, true))
        assertTrue(policy.isEnabled(token, Option.KEEP_SCREEN_AWAKE))
        assertFalse(policy.isEnabled(token, Option.CONNECTION_LOSS_ALERT))
        assertTrue(policy.set(token, Option.CONNECTION_LOSS_ALERT, true))
        assertTrue(policy.set(token, Option.KEEP_SCREEN_AWAKE, false))
        assertFalse(policy.isEnabled(token, Option.KEEP_SCREEN_AWAKE))
        assertTrue(policy.isEnabled(token, Option.CONNECTION_LOSS_ALERT))
    }

    @Test fun optOutSuppressesLossAlert() {
        val policy = SessionConveniencePolicy()
        val token = policy.beginVerifiedSession()
        policy.set(token, Option.CONNECTION_LOSS_ALERT, true)
        policy.set(token, Option.CONNECTION_LOSS_ALERT, false)
        assertFalse(policy.end(token, End.UNEXPECTED_LINK_LOSS))
    }

    @Test fun unexpectedLossAlertsAtMostOnceAndRevokesAll() {
        val policy = SessionConveniencePolicy()
        val token = policy.beginVerifiedSession()
        for (option in Option.values()) policy.set(token, option, true)
        assertTrue(policy.end(token, End.UNEXPECTED_LINK_LOSS))
        assertFalse(policy.end(token, End.UNEXPECTED_LINK_LOSS))
        for (option in Option.values()) {
            assertFalse(policy.isEnabled(token, option))
            assertFalse(policy.set(token, option, true))
        }
    }

    @Test fun noAlertWithoutOptIn() {
        val policy = SessionConveniencePolicy()
        assertFalse(policy.end(policy.beginVerifiedSession(), End.UNEXPECTED_LINK_LOSS))
    }

    @Test fun allOtherTerminalReasonsRevokeWithoutAlert() {
        for (reason in End.values().filter { it != End.UNEXPECTED_LINK_LOSS }) {
            val policy = SessionConveniencePolicy()
            val token = policy.beginVerifiedSession()
            for (option in Option.values()) policy.set(token, option, true)
            assertFalse(reason.name, policy.end(token, reason))
            for (option in Option.values()) assertFalse(policy.isEnabled(token, option))
        }
    }

    @Test fun replacementStartsOffAndRejectsStaleCallbacks() {
        val policy = SessionConveniencePolicy()
        val old = policy.beginVerifiedSession()
        for (option in Option.values()) policy.set(old, option, true)
        val next = policy.beginVerifiedSession()
        for (option in Option.values()) {
            assertFalse(policy.isEnabled(next, option))
            assertFalse(policy.isEnabled(old, option))
            assertFalse(policy.set(old, option, true))
        }
        policy.set(next, Option.CONNECTION_LOSS_ALERT, true)
        assertFalse(policy.end(old, End.UNEXPECTED_LINK_LOSS))
        assertTrue(policy.isEnabled(next, Option.CONNECTION_LOSS_ALERT))
        assertTrue(policy.end(next, End.UNEXPECTED_LINK_LOSS))
    }

    @Test fun separatePolicyInstancesCannotShareAuthorization() {
        val a = SessionConveniencePolicy()
        val b = SessionConveniencePolicy()
        val tokenA = a.beginVerifiedSession()
        val tokenB = b.beginVerifiedSession()
        assertFalse(b.set(tokenA, Option.CONNECTION_LOSS_ALERT, true))
        assertFalse(a.end(tokenB, End.UNEXPECTED_LINK_LOSS))
        assertFalse(b.isEnabled(tokenB, Option.CONNECTION_LOSS_ALERT))
    }

    @Test fun lossAlertCanBeConsumedOnlyOnce() {
        val p = SessionConveniencePolicy()
        val t = p.beginVerifiedSession()
        p.set(t, Option.CONNECTION_LOSS_ALERT, true)
        assertFalse(p.consumeLossAlert(t))
        assertTrue(p.end(t, End.UNEXPECTED_LINK_LOSS))
        assertTrue(p.consumeLossAlert(t))
        assertFalse(p.consumeLossAlert(t))
    }

    @Test fun replacementInvalidatesQueuedAlert() {
        val p = SessionConveniencePolicy()
        val t = p.beginVerifiedSession()
        p.set(t, Option.CONNECTION_LOSS_ALERT, true)
        p.end(t, End.UNEXPECTED_LINK_LOSS)
        p.beginVerifiedSession()
        assertFalse(p.consumeLossAlert(t))
    }

    @Test fun cancellationIsScopedToEndedToken() {
        val p = SessionConveniencePolicy()
        val old = p.beginVerifiedSession()
        val t = p.beginVerifiedSession()
        p.set(t, Option.CONNECTION_LOSS_ALERT, true)
        p.end(t, End.UNEXPECTED_LINK_LOSS)
        p.cancelLossAlert(old)
        assertFalse(p.consumeLossAlert(old))
        p.cancelLossAlert(t)
        assertFalse(p.consumeLossAlert(t))
    }

    @Test fun normalEndNeverQueuesAlert() {
        val p = SessionConveniencePolicy()
        val t = p.beginVerifiedSession()
        p.set(t, Option.CONNECTION_LOSS_ALERT, true)
        p.end(t, End.USER_DISCONNECT)
        assertFalse(p.consumeLossAlert(t))
    }
}
