package com.edenpractical.comms.bluetooth

import com.edenpractical.comms.transport.SessionConveniencePolicy

/** FAILED means an unexpected session failure, not proof of radio range loss.
 * The caller must also require an actual approved session and local opt-in.
 */
internal object BluetoothConvenienceEndReason {
    fun classify(reason: DebugRfcommAttemptGate.End): SessionConveniencePolicy.End =
        when (reason) {
            DebugRfcommAttemptGate.End.FAILED -> SessionConveniencePolicy.End.UNEXPECTED_LINK_LOSS
            DebugRfcommAttemptGate.End.USER -> SessionConveniencePolicy.End.USER_DISCONNECT
            DebugRfcommAttemptGate.End.BACKGROUND -> SessionConveniencePolicy.End.BACKGROUND
            DebugRfcommAttemptGate.End.PERMISSION_LOST,
            DebugRfcommAttemptGate.End.CONSENT_DECLINED -> SessionConveniencePolicy.End.REVOKED
            DebugRfcommAttemptGate.End.EXPIRED -> SessionConveniencePolicy.End.EXPIRED
            DebugRfcommAttemptGate.End.TIMEOUT,
            DebugRfcommAttemptGate.End.CONSENT_CONFIRMED,
            DebugRfcommAttemptGate.End.CHAT_ENDED -> SessionConveniencePolicy.End.OTHER
        }
}
