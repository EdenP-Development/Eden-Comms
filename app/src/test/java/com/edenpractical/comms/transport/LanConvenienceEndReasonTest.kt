package com.edenpractical.comms.transport

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LanConvenienceEndReasonTest {
    @Test fun onlyExplicitUnexpectedLinkLossQualifies() {
        val expected = setOf(LanDemoStatus.EndCode.WIFI_CHANGED,
            LanDemoStatus.EndCode.PEER_SILENT, LanDemoStatus.EndCode.LINK_INTERRUPTED)
        for (code in LanDemoStatus.EndCode.values()) {
            val policy = SessionConveniencePolicy()
            val token = policy.beginVerifiedSession()
            policy.set(token, SessionConveniencePolicy.Option.CONNECTION_LOSS_ALERT, true)
            assertEquals(code.name, code in expected,
                policy.end(token, LanConvenienceEndReason.classify(code)))
            assertEquals(code.name, code in expected, policy.consumeLossAlert(token))
        }
    }

    @Test fun unknownOrUnauthorizedLossNeverQueuesTone() {
        val policy = SessionConveniencePolicy()
        val token = policy.beginVerifiedSession()
        policy.set(token, SessionConveniencePolicy.Option.CONNECTION_LOSS_ALERT, true)
        assertFalse(policy.end(token, LanConvenienceEndReason.classify(null)))
        assertFalse(policy.consumeLossAlert(token))
        val next = policy.beginVerifiedSession()
        assertFalse(policy.end(next,
            LanConvenienceEndReason.classify(LanDemoStatus.EndCode.LINK_INTERRUPTED)))
        assertFalse(policy.consumeLossAlert(next))
    }
}
