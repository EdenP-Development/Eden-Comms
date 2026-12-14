package com.edenpractical.comms.transport

/**
 * Local, in-memory convenience authorization only. Does not establish peer
 * verification, grant microphone access, own sockets or authorize background work.
 * Callers must begin only after actual mutual session verification.
 * No runtime integration in this increment.
 */
internal class SessionConveniencePolicy {
    internal class Token
    internal enum class Option { KEEP_SCREEN_AWAKE, CONNECTION_LOSS_ALERT }
    internal enum class End { UNEXPECTED_LINK_LOSS, USER_DISCONNECT, PEER_DISCONNECT,
        REVOKED, BACKGROUND, EXPIRED, OTHER }
    private var current: Token? = null
    private var pendingAlert: Token? = null
    private val enabled = mutableSetOf<Option>()

    @Synchronized
    fun beginVerifiedSession(): Token {
        enabled.clear()
        pendingAlert = null
        return Token().also { current = it }
    }

    @Synchronized
    fun set(token: Token, option: Option, value: Boolean): Boolean {
        if (current !== token) return false
        if (value) enabled.add(option) else enabled.remove(option)
        return true
    }

    @Synchronized
    fun isEnabled(token: Token, option: Option): Boolean =
        current === token && option in enabled

    /** Queues a one-shot alert decision; never play based on this return alone. */
    @Synchronized
    fun end(token: Token, reason: End): Boolean {
        if (current !== token) return false
        val alert = reason == End.UNEXPECTED_LINK_LOSS &&
            Option.CONNECTION_LOSS_ALERT in enabled
        current = null
        enabled.clear()
        pendingAlert = if (alert) token else null
        return alert
    }
    /** Consume immediately before dispatch on the serialized UI/effect owner.
     * Does not authorize delayed playback after consumption.
     */
    @Synchronized
    fun consumeLossAlert(token: Token): Boolean {
        if (current != null || pendingAlert !== token) return false
        pendingAlert = null
        return true
    }

    /** UI exit or explicit cancellation invalidates only this session's alert. */
    @Synchronized
    fun cancelLossAlert(token: Token) {
        if (pendingAlert === token) pendingAlert = null
    }
}
