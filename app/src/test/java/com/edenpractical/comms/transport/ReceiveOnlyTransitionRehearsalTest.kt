package com.edenpractical.comms.transport

import org.junit.Assert.*
import org.junit.Test

class ReceiveOnlyTransitionRehearsalTest {
    private val model = ReceiveOnlyTransitionRehearsal()
    private val token = model.beginSyntheticVerified()
    private fun prepare() = assertTrue(model.request(token, true, true))
    private fun handoff() = model.completeHandoff(token, true, true, true, true, true)

    @Test fun foregroundDefault() {
        assertEquals(ReceiveOnlyTransitionRehearsal.Phase.FOREGROUND, model.snapshot())
        assertTrue(model.mayConsiderTransmit(token))
        assertFalse(model.mayReceiveInBackground(token))
    }

    @Test fun explicitChoiceAndVisibilityRequired() {
        for (choice in listOf(false, true)) for (visible in listOf(false, true)) {
            if (choice && visible) continue
            assertFalse(model.request(token, choice, visible))
            assertTrue(model.mayConsiderTransmit(token))
            assertFalse(model.mayReceiveInBackground(token))
        }
    }

    @Test fun all32HandoffEvidenceCombinations() {
        for (mask in 0 until 32) {
            val m = ReceiveOnlyTransitionRehearsal()
            val t = m.beginSyntheticVerified()
            assertTrue(m.request(t, true, true))
            assertFalse(m.mayConsiderTransmit(t))
            assertFalse(m.mayReceiveInBackground(t))
            val admitted = m.completeHandoff(t, mask and 1 != 0, mask and 2 != 0,
                mask and 4 != 0, mask and 8 != 0, mask and 16 != 0)
            assertEquals("mask $mask", mask == 31, admitted)
            assertFalse(m.mayConsiderTransmit(t))
            assertEquals(mask == 31, m.mayReceiveInBackground(t))
            assertEquals(if (mask == 31) ReceiveOnlyTransitionRehearsal.Phase.RECEIVE_ONLY
                else ReceiveOnlyTransitionRehearsal.Phase.CLOSED, m.snapshot())
        }
    }

    @Test fun successfulReturnRequiresExplicitTransition() {
        prepare()
        assertTrue(handoff())
        assertFalse(model.mayConsiderTransmit(token))
        assertFalse(model.completeReturn(token, true, true))
        assertFalse(model.requestReturn(token, false))
        assertTrue(model.requestReturn(token, true))
        assertFalse(model.mayConsiderTransmit(token))
        assertFalse(model.mayReceiveInBackground(token))
        assertTrue(model.completeReturn(token, true, true))
        assertTrue(model.mayConsiderTransmit(token))
        assertFalse(model.mayReceiveInBackground(token))
    }

    @Test fun allReturnEvidenceCombinations() {
        for (visible in listOf(false, true)) for (verified in listOf(false, true)) {
            val m = ReceiveOnlyTransitionRehearsal()
            val t = m.beginSyntheticVerified()
            assertTrue(m.request(t, true, true))
            assertTrue(m.completeHandoff(t, true, true, true, true, true))
            assertTrue(m.requestReturn(t, true))
            assertEquals(visible && verified, m.completeReturn(t, visible, verified))
            assertEquals(visible && verified, m.mayConsiderTransmit(t))
            assertFalse(m.mayReceiveInBackground(t))
        }
    }

    @Test fun stopInEveryActivePhase() {
        for (step in 0..3) {
            val m = ReceiveOnlyTransitionRehearsal()
            val t = m.beginSyntheticVerified()
            if (step >= 1) assertTrue(m.request(t, true, true))
            if (step >= 2) assertTrue(m.completeHandoff(t, true, true, true, true, true))
            if (step >= 3) assertTrue(m.requestReturn(t, true))
            assertTrue(m.terminate(t))
            assertFalse(m.terminate(t))
            assertFalse(m.mayConsiderTransmit(t))
            assertFalse(m.mayReceiveInBackground(t))
            assertFalse(m.completeHandoff(t, true, true, true, true, true))
            assertFalse(m.completeReturn(t, true, true))
            assertEquals(ReceiveOnlyTransitionRehearsal.Phase.CLOSED, m.snapshot())
        }
    }

    @Test fun staleAndForeignTokensCannotModifyNewSession() {
        assertTrue(model.terminate(token))
        val fresh = model.beginSyntheticVerified()
        for (old in listOf(token, ReceiveOnlyTransitionRehearsal.Token())) {
            assertFalse(model.request(old, true, true))
            assertFalse(model.terminate(old))
            assertFalse(model.mayConsiderTransmit(old))
            assertFalse(model.mayReceiveInBackground(old))
        }
        assertTrue(model.request(fresh, true, true))
        assertFalse(model.completeHandoff(token, true, true, true, true, true))
        assertTrue(model.completeHandoff(fresh, true, true, true, true, true))
        assertFalse(model.requestReturn(token, true))
        assertTrue(model.requestReturn(fresh, true))
        assertFalse(model.completeReturn(token, true, true))
        assertTrue(model.completeReturn(fresh, true, true))
    }

    @Test fun wrongPhaseAndDuplicateCallsCannotAdvance() {
        assertFalse(handoff())
        assertFalse(model.requestReturn(token, true))
        prepare()
        assertFalse(model.request(token, true, true))
        assertFalse(model.completeReturn(token, true, true))
        assertTrue(handoff())
        assertFalse(handoff())
        assertFalse(model.request(token, true, true))
        assertTrue(model.requestReturn(token, true))
        assertFalse(model.requestReturn(token, true))
        assertTrue(model.completeReturn(token, true, true))
        assertFalse(model.completeReturn(token, true, true))
    }

    @Test(expected = IllegalStateException::class)
    fun secondOwnerCannotStartWhileActive() {
        model.beginSyntheticVerified()
    }
}
