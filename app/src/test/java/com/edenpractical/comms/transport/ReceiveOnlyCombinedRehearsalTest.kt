package com.edenpractical.comms.transport

import org.junit.Assert.*
import org.junit.Test

/** Synthetic composition of the two policies, not a runtime coordinator. */
class ReceiveOnlyCombinedRehearsalTest {
    private class Fixture {
        val session = ReceiveOnlyTransitionRehearsal()
        val service = ReceiveOnlyServiceAdmissionRehearsal()
        val token = session.beginSyntheticVerified()
        var ticket: ReceiveOnlyServiceAdmissionRehearsal.Ticket? = null
        fun prepare(admission: ReceiveOnlyServiceAdmissionRehearsal.Admission): Boolean {
            if (!session.request(token, admission.optedIn, admission.visible)) return false
            ticket = service.start(admission)
            if (ticket == null) session.terminate(token)
            return ticket != null
        }
        fun promote(serviceOk: Boolean, handoffOk: Boolean): Boolean {
            val t = ticket ?: return false
            val promoted = service.promoted(t, serviceOk, true, true, true)
            val transferred = promoted && session.completeHandoff(token, handoffOk, true, true, true, true)
            if (!transferred) stop()
            return transferred && receiving()
        }
        fun receiving(): Boolean = ticket?.let {
            service.receiveEligible(it) && session.mayReceiveInBackground(token)
        } == true
        fun observe(valid: Boolean): Boolean {
            val t = ticket ?: return false
            if (!service.observe(t, valid, true, true, true, true, true)) {
                stop()
                return false
            }
            if (!session.mayReceiveInBackground(token)) {
                stop()
                return false
            }
            return receiving()
        }
        fun stop() {
            session.terminate(token)
            ticket?.let { service.stop(it) }
        }
        fun returnForeground(valid: Boolean): Boolean {
            if (!session.requestReturn(token, true)) return false
            ticket?.let { service.stop(it) }
            return session.completeReturn(token, true, valid)
        }
    }
    private fun allowed() = ReceiveOnlyServiceAdmissionRehearsal.Admission(
        true, true, true, true, true, true, true, true, true
    )

    @Test fun bothPoliciesMustApprove() {
        for (serviceOk in listOf(false, true)) for (handoffOk in listOf(false, true)) {
            val f = Fixture()
            assertTrue(f.prepare(allowed()))
            assertFalse(f.receiving())
            assertFalse(f.session.mayConsiderTransmit(f.token))
            assertEquals(serviceOk && handoffOk, f.promote(serviceOk, handoffOk))
            assertEquals(serviceOk && handoffOk, f.receiving())
            assertFalse(f.session.mayConsiderTransmit(f.token))
            if (!serviceOk || !handoffOk) {
                assertEquals(ReceiveOnlyTransitionRehearsal.Phase.CLOSED, f.session.snapshot())
                assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, f.service.snapshot())
            }
        }
    }

    @Test fun notificationDenialClosesPreparation() {
        val f = Fixture()
        assertFalse(f.prepare(allowed().copy(notificationsEnabled = false)))
        assertFalse(f.receiving())
        assertFalse(f.session.mayConsiderTransmit(f.token))
    }

    @Test fun noOptInLeavesOrdinaryForegroundPolicy() {
        val f = Fixture()
        assertFalse(f.prepare(allowed().copy(optedIn = false)))
        assertTrue(f.session.mayConsiderTransmit(f.token))
        assertFalse(f.receiving())
        assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.IDLE, f.service.snapshot())
    }

    @Test fun stopWhileStartingRejectsLatePromotion() {
        val f = Fixture()
        assertTrue(f.prepare(allowed()))
        f.stop()
        assertFalse(f.promote(true, true))
        assertFalse(f.receiving())
    }

    @Test fun serviceLossTerminatesSession() {
        val f = Fixture()
        assertTrue(f.prepare(allowed()))
        assertTrue(f.promote(true, true))
        assertFalse(f.observe(false))
        assertFalse(f.receiving())
        assertFalse(f.session.mayConsiderTransmit(f.token))
    }

    @Test fun sessionLossTerminatesServiceOnObservation() {
        val f = Fixture()
        assertTrue(f.prepare(allowed()))
        assertTrue(f.promote(true, true))
        assertTrue(f.session.terminate(f.token))
        assertFalse(f.receiving())
        assertFalse(f.observe(true))
        assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, f.service.snapshot())
    }

    @Test fun returnStopsServiceBeforeRestoringForegroundEligibility() {
        for (valid in listOf(false, true)) {
            val f = Fixture()
            assertTrue(f.prepare(allowed()))
            assertTrue(f.promote(true, true))
            assertEquals(valid, f.returnForeground(valid))
            assertFalse(f.receiving())
            assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, f.service.snapshot())
            assertEquals(valid, f.session.mayConsiderTransmit(f.token))
        }
    }

    @Test fun staleServiceStopCannotAffectSeparateSession() {
        val old = Fixture()
        assertTrue(old.prepare(allowed()))
        val stale = checkNotNull(old.ticket)
        old.stop()
        val fresh = Fixture()
        assertTrue(fresh.prepare(allowed()))
        assertTrue(fresh.promote(true, true))
        assertFalse(fresh.service.stop(stale))
        assertFalse(fresh.session.terminate(old.token))
        assertTrue(fresh.receiving())
    }
}
