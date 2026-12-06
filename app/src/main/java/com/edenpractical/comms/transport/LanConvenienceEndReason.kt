package com.edenpractical.comms.transport

/** Only explicit unexpected link-loss classifications qualify for a tone.
 * Security, consent, normal expiry and unknown endings are not link-loss claims.
 * This mapping does not authorize or dispatch an alert.
 */
internal object LanConvenienceEndReason {
    fun classify(code: LanDemoStatus.EndCode?): SessionConveniencePolicy.End =
        when (code) {
            LanDemoStatus.EndCode.WIFI_CHANGED,
            LanDemoStatus.EndCode.PEER_SILENT,
            LanDemoStatus.EndCode.LINK_INTERRUPTED -> SessionConveniencePolicy.End.UNEXPECTED_LINK_LOSS
            LanDemoStatus.EndCode.PEER_ENDED -> SessionConveniencePolicy.End.PEER_DISCONNECT
            LanDemoStatus.EndCode.SESSION_LIMIT -> SessionConveniencePolicy.End.EXPIRED
            LanDemoStatus.EndCode.PEER_DECLINED -> SessionConveniencePolicy.End.REVOKED
            LanDemoStatus.EndCode.APPROVAL_TIMED_OUT,
            LanDemoStatus.EndCode.CLOCK_INVALID,
            LanDemoStatus.EndCode.PROTOCOL_REJECTED,
            LanDemoStatus.EndCode.MONITOR_FAILED,
            null -> SessionConveniencePolicy.End.OTHER
        }
}
