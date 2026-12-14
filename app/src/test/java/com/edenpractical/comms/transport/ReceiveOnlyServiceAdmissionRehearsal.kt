package com.edenpractical.comms.transport

/** Test-source-only design rehearsal. Observations are not Android or peer proof. */
internal class ReceiveOnlyServiceAdmissionRehearsal {
    class Ticket
    enum class Phase { IDLE, STARTING, RECEIVING, CLOSED }
    data class Admission(
        val visible: Boolean,
        val verified: Boolean,
        val optedIn: Boolean,
        val bluetoothPermission: Boolean,
        val serviceEligible: Boolean,
        val notificationsEnabled: Boolean,
        val channelEnabled: Boolean,
        val micReleased: Boolean,
        val floorCanceled: Boolean
    ) {
        fun allowed() = visible && verified && optedIn && bluetoothPermission &&
            serviceEligible && notificationsEnabled && channelEnabled && micReleased && floorCanceled
    }
    private var ticket: Ticket? = null
    private var phase = Phase.IDLE

    @Synchronized fun start(admission: Admission): Ticket? {
        // Single-use rehearsal per verified session. No retries or resurrection.
        if (phase != Phase.IDLE) return null
        if (!admission.allowed()) {
            phase = Phase.CLOSED
            return null
        }
        return Ticket().also { ticket = it; phase = Phase.STARTING }
    }

    @Synchronized fun promoted(
        candidate: Ticket, stillEligible: Boolean, notificationPosted: Boolean,
        stillVerified: Boolean, stillVisible: Boolean
    ): Boolean {
        if (ticket !== candidate || phase != Phase.STARTING) return false
        if (!(stillEligible && notificationPosted && stillVerified && stillVisible)) {
            stop(candidate)
            return false
        }
        phase = Phase.RECEIVING
        return true
    }

    @Synchronized fun observe(
        candidate: Ticket, linkAlive: Boolean, verified: Boolean,
        bluetoothPermission: Boolean, notificationAvailable: Boolean,
        micReleased: Boolean, floorCanceled: Boolean
    ): Boolean {
        if (ticket !== candidate || phase != Phase.RECEIVING) return false
        if (!(linkAlive && verified && bluetoothPermission && notificationAvailable &&
                micReleased && floorCanceled)) {
            stop(candidate)
            return false
        }
        return true
    }

    /** A matching timeout, launch failure, Stop action or revocation is terminal. */
    @Synchronized fun stop(candidate: Ticket): Boolean {
        if (ticket !== candidate) return false
        ticket = null
        phase = Phase.CLOSED
        return true
    }

    @Synchronized fun snapshot(): Phase = phase
    @Synchronized fun receiveEligible(candidate: Ticket): Boolean =
        ticket === candidate && phase == Phase.RECEIVING
}
