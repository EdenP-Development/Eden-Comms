package com.edenpractical.comms.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DebugNearbyTextUiCopyTest {
    @Test fun eachObservedEventHasItsOwnNonMisleadingStatus() {
        assertEquals(
            "Received on this phone",
            DebugNearbyTextUiCopy.lineStatus(outgoing = false, acknowledged = false)
        )
        assertEquals(
            "Received on this phone",
            DebugNearbyTextUiCopy.lineStatus(outgoing = false, acknowledged = true)
        )
        assertEquals(
            "Sent from this phone • No receipt confirmation yet",
            DebugNearbyTextUiCopy.lineStatus(outgoing = true, acknowledged = false)
        )
        assertEquals(
            "Other app confirmed receipt • not a read receipt",
            DebugNearbyTextUiCopy.lineStatus(outgoing = true, acknowledged = true)
        )
    }

    @Test fun queueResultDoesNotPretendThePeerHasReceivedOrReadAnything() {
        val queued = DebugNearbyTextUiCopy.queueFeedback(true)
        val refused = DebugNearbyTextUiCopy.queueFeedback(false)
        assertTrue(queued.contains("Waiting to send"))
        assertTrue(queued.contains("not yet sent"))
        assertTrue(refused.contains("Not queued"))
        assertTrue(refused.contains("Draft kept"))
        assertFalse(queued.contains("delivered", ignoreCase = true))
        assertFalse(refused.contains("sent successfully", ignoreCase = true))
    }

    @Test fun inputUsesCodePointsAndRejectsInvalidOrOversizeDrafts() {
        assertEquals(280, DebugNearbyTextUiCopy.MAX_CODE_POINTS)
        val emoji = "🙂".repeat(280)
        assertTrue(DebugNearbyTextUiCopy.acceptsDraft(emoji))
        assertTrue(DebugNearbyTextUiCopy.canSubmit(emoji))
        assertFalse(DebugNearbyTextUiCopy.acceptsDraft(emoji + "A"))
        assertFalse(DebugNearbyTextUiCopy.canSubmit("   "))
        assertFalse(DebugNearbyTextUiCopy.acceptsDraft("A\u0000B"))
        assertFalse(DebugNearbyTextUiCopy.canSubmit("\uD800"))
        assertTrue(DebugNearbyTextUiCopy.canSubmit("Hello\nthere"))
    }
}
