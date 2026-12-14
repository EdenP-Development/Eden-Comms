package com.edenpractical.comms.transport

import org.junit.Assert.*
import org.junit.Test

class ReceiveOnlyServiceAdmissionRehearsalTest {
    private fun bit(mask: Int, index: Int) = (mask and (1 shl index)) != 0
    private fun admission(mask: Int = 511) = ReceiveOnlyServiceAdmissionRehearsal.Admission(
        bit(mask, 0), bit(mask, 1), bit(mask, 2), bit(mask, 3), bit(mask, 4),
        bit(mask, 5), bit(mask, 6), bit(mask, 7), bit(mask, 8)
    )

    @Test fun all512AdmissionCombinations() {
        for (mask in 0 until 512) {
            val m = ReceiveOnlyServiceAdmissionRehearsal()
            val t = m.start(admission(mask))
            assertEquals("admission mask $mask", mask == 511, t != null)
            assertEquals(if (mask == 511) ReceiveOnlyServiceAdmissionRehearsal.Phase.STARTING
                else ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, m.snapshot())
            if (t != null) assertFalse(m.receiveEligible(t))
            assertNull(m.start(admission()))
        }
    }

    @Test fun all16PromotionCombinations() {
        for (mask in 0 until 16) {
            val m = ReceiveOnlyServiceAdmissionRehearsal()
            val t = checkNotNull(m.start(admission()))
            assertFalse(m.receiveEligible(t))
            assertEquals("promotion mask $mask", mask == 15,
                m.promoted(t, bit(mask, 0), bit(mask, 1), bit(mask, 2), bit(mask, 3)))
            assertEquals(mask == 15, m.receiveEligible(t))
            assertEquals(if (mask == 15) ReceiveOnlyServiceAdmissionRehearsal.Phase.RECEIVING
                else ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, m.snapshot())
            assertFalse(m.promoted(t, true, true, true, true))
            assertNull(m.start(admission()))
        }
    }

    @Test fun all64ContinuedObservationCombinations() {
        for (mask in 0 until 64) {
            val m = ReceiveOnlyServiceAdmissionRehearsal()
            val t = checkNotNull(m.start(admission()))
            assertTrue(m.promoted(t, true, true, true, true))
            assertEquals("observation mask $mask", mask == 63,
                m.observe(t, bit(mask, 0), bit(mask, 1), bit(mask, 2),
                    bit(mask, 3), bit(mask, 4), bit(mask, 5)))
            assertEquals(mask == 63, m.receiveEligible(t))
            assertEquals(if (mask == 63) ReceiveOnlyServiceAdmissionRehearsal.Phase.RECEIVING
                else ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, m.snapshot())
            assertEquals(mask == 63, m.observe(t, true, true, true, true, true, true))
        }
    }

    @Test fun stopBeforePromotionPreventsLateAdmission() {
        val m = ReceiveOnlyServiceAdmissionRehearsal()
        val t = checkNotNull(m.start(admission()))
        assertTrue(m.stop(t))
        assertFalse(m.stop(t))
        assertFalse(m.promoted(t, true, true, true, true))
        assertFalse(m.receiveEligible(t))
        assertNull(m.start(admission()))
        assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, m.snapshot())
    }

    @Test fun stopDuringReceivingIsIrreversible() {
        val m = ReceiveOnlyServiceAdmissionRehearsal()
        val t = checkNotNull(m.start(admission()))
        assertTrue(m.promoted(t, true, true, true, true))
        assertTrue(m.stop(t))
        assertFalse(m.stop(t))
        assertFalse(m.observe(t, true, true, true, true, true, true))
        assertFalse(m.receiveEligible(t))
        assertNull(m.start(admission()))
    }

    @Test fun staleAndForeignTicketsCannotAffectCurrentAttempt() {
        val previous = ReceiveOnlyServiceAdmissionRehearsal()
        val old = checkNotNull(previous.start(admission()))
        assertTrue(previous.stop(old))
        val m = ReceiveOnlyServiceAdmissionRehearsal()
        val fresh = checkNotNull(m.start(admission()))
        for (foreign in listOf(old, ReceiveOnlyServiceAdmissionRehearsal.Ticket())) {
            assertFalse(m.stop(foreign))
            assertFalse(m.promoted(foreign, true, true, true, true))
            assertFalse(m.receiveEligible(foreign))
        }
        assertTrue(m.promoted(fresh, true, true, true, true))
        assertFalse(m.observe(old, false, false, false, false, false, false))
        assertFalse(m.stop(old))
        assertTrue(m.receiveEligible(fresh))
    }

    @Test fun observationCannotBypassPromotion() {
        val m = ReceiveOnlyServiceAdmissionRehearsal()
        val t = checkNotNull(m.start(admission()))
        assertFalse(m.observe(t, true, true, true, true, true, true))
        assertFalse(m.receiveEligible(t))
        assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.STARTING, m.snapshot())
        assertTrue(m.promoted(t, true, true, true, true))
    }

    @Test fun idleRejectsUnsolicitedCallbacks() {
        val m = ReceiveOnlyServiceAdmissionRehearsal()
        val t = ReceiveOnlyServiceAdmissionRehearsal.Ticket()
        assertFalse(m.promoted(t, true, true, true, true))
        assertFalse(m.observe(t, true, true, true, true, true, true))
        assertFalse(m.stop(t))
        assertFalse(m.receiveEligible(t))
        assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.IDLE, m.snapshot())
    }
}
