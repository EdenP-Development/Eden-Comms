package com.edenpractical.comms.transport

import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Test

/** Test-only serialization rehearsal. No Android service, real peer or hardware. */
class ReceiveOnlySerializedOwnershipTest {
    private class Owner {
        private val session = ReceiveOnlyTransitionRehearsal()
        private val service = ReceiveOnlyServiceAdmissionRehearsal()
        private val token = session.beginSyntheticVerified()
        private val ticket: ReceiveOnlyServiceAdmissionRehearsal.Ticket

        init {
            check(session.request(token, true, true))
            ticket = checkNotNull(service.start(ReceiveOnlyServiceAdmissionRehearsal.Admission(
                true, true, true, true, true, true, true, true, true
            )))
        }

        @Synchronized fun promote(): Boolean {
            val ok = service.promoted(ticket, true, true, true, true) &&
                session.completeHandoff(token, true, true, true, true, true)
            if (!ok) stop()
            return ok
        }

        @Synchronized fun stop() {
            session.terminate(token)
            service.stop(ticket)
        }

        @Synchronized fun revoke() = stop()

        @Synchronized fun returnForeground(): Boolean {
            if (!session.requestReturn(token, true)) return false
            if (!service.stop(ticket)) {
                stop()
                return false
            }
            return session.completeReturn(token, true, true)
        }

        @Synchronized fun observe(): Boolean {
            if (!service.observe(ticket, true, true, true, true, true, true) ||
                !session.mayReceiveInBackground(token)) {
                stop()
                return false
            }
            return true
        }

        @Synchronized fun assertClosed() {
            assertEquals(ReceiveOnlyTransitionRehearsal.Phase.CLOSED, session.snapshot())
            assertEquals(ReceiveOnlyServiceAdmissionRehearsal.Phase.CLOSED, service.snapshot())
            assertFalse(session.mayConsiderTransmit(token))
            assertFalse(session.mayReceiveInBackground(token))
            assertFalse(service.receiveEligible(ticket))
        }
    }

    private fun race(first: () -> Unit, second: () -> Unit) {
        val pool = Executors.newFixedThreadPool(2)
        val ready = CountDownLatch(2)
        val go = CountDownLatch(1)
        try {
            val tasks = listOf(first, second).map { action ->
                pool.submit {
                    ready.countDown()
                    check(go.await(5, TimeUnit.SECONDS))
                    action()
                }
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS))
            go.countDown()
            tasks.forEach { it.get(5, TimeUnit.SECONDS) }
        } finally {
            go.countDown()
            pool.shutdownNow()
            assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS))
        }
    }

    @Test fun stopAndPromotionBothOrderings() {
        for (stopFirst in listOf(false, true)) {
            val o = Owner()
            if (stopFirst) {
                o.stop()
                assertFalse(o.promote())
            } else {
                assertTrue(o.promote())
                o.stop()
            }
            o.assertClosed()
        }
    }

    @Test fun simultaneousStopAndPromotion() {
        repeat(32) {
            val o = Owner()
            race({ o.stop() }, { o.promote() })
            o.assertClosed()
        }
    }

    @Test fun simultaneousRevocationAndPromotion() {
        repeat(32) {
            val o = Owner()
            race({ o.revoke() }, { o.promote() })
            o.assertClosed()
        }
    }

    @Test fun simultaneousConnectionLossAndForegroundReturn() {
        repeat(32) {
            val o = Owner()
            assertTrue(o.promote())
            race({ o.stop() }, { o.returnForeground() })
            o.assertClosed()
        }
    }

    @Test fun simultaneousStopAndHealthyObservation() {
        repeat(32) {
            val o = Owner()
            assertTrue(o.promote())
            race({ o.stop() }, { o.observe() })
            o.assertClosed()
        }
    }

    @Test fun concurrentRepeatedStopIsIdempotent() {
        repeat(32) {
            val o = Owner()
            assertTrue(o.promote())
            race({ o.stop() }, { o.stop() })
            o.assertClosed()
        }
    }
}
