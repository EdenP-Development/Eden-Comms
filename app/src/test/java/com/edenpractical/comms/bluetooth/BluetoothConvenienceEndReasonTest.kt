package com.edenpractical.comms.bluetooth

import com.edenpractical.comms.transport.SessionConveniencePolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class BluetoothConvenienceEndReasonTest {
    @Test fun onlyFailedActiveOptedInSessionQualifies() {
        for (reason in DebugRfcommAttemptGate.End.values()) {
            val policy = SessionConveniencePolicy()
            val token = policy.beginVerifiedSession()
            policy.set(token, SessionConveniencePolicy.Option.CONNECTION_LOSS_ALERT, true)
            val expected = reason == DebugRfcommAttemptGate.End.FAILED
            assertEquals(reason.name, expected,
                policy.end(token, BluetoothConvenienceEndReason.classify(reason)))
            assertEquals(reason.name, expected, policy.consumeLossAlert(token))
            assertFalse(policy.consumeLossAlert(token))
        }
    }

    @Test fun failureWithoutOptInIsSilent() {
        val policy = SessionConveniencePolicy()
        val token = policy.beginVerifiedSession()
        assertFalse(policy.end(token,
            BluetoothConvenienceEndReason.classify(DebugRfcommAttemptGate.End.FAILED)))
        assertFalse(policy.consumeLossAlert(token))
    }
}
