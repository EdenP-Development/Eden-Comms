package com.edenpractical.comms.security

import android.content.pm.ApplicationInfo
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import com.edenpractical.comms.privacy.DebugLocalHistoryStore
import com.edenpractical.comms.privacy.LocalHistoryPolicy
import com.edenpractical.comms.privacy.SessionHistorySelection
import com.edenpractical.comms.privacy.DebugPeerMemoryStore
import com.edenpractical.comms.privacy.PeerMemoryPolicy
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import java.security.Signature

/** Separate test APK only. Never invoke against a personal installation. */
class IdentityContinuityTest {
    private fun guardedContext(): android.content.Context {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        check(context.packageName == "com.edenpractical.comms.preview")
        check(context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
        check(Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
              Build.FINGERPRINT.contains("sdk_gphone", ignoreCase = true))
        check(InstrumentationRegistry.getArguments().getString("edenDisposableQa") == "true")
        return context
    }

    private fun proveSigning(identity: LocalTlsIdentity) {
        val challenge = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val signed = Signature.getInstance("SHA256withECDSA").run {
            initSign(identity.privateKey)
            update(challenge)
            sign()
        }
        check(Signature.getInstance("SHA256withECDSA").run {
            initVerify(identity.certificate.publicKey)
            update(challenge)
            verify(signed)
        }) { "Synthetic challenge verification failed" }
    }

    // Synthetic store-level fixture only: no live peer or session consent claim.
    private val peer = ByteArray(32) { (it + 1).toByte() }
    private val epoch = 1_800_000_000_000L
    private val fixture = "Eden synthetic history QA"
    @Test fun seedHistory() {
        val context = guardedContext()
        val history = DebugLocalHistoryStore(context)
        val path = File(context.noBackupFilesDir, "eden_comms_local_history_debug_v1/encrypted.ec1")
        check(!path.exists())
        check(history.read(peer, epoch).isEmpty())
        check(!path.exists())
        check(history.save(peer, LocalHistoryPolicy.Direction.WRITTEN_HERE,
            71L, fixture, LocalHistoryPolicy.ONE_DAY, epoch))
        check(history.save(peer, LocalHistoryPolicy.Direction.RECEIVED_HERE,
            72L, fixture, LocalHistoryPolicy.ONE_HOUR, epoch))
        check(path.isFile)
        check(!path.readBytes().toString(Charsets.ISO_8859_1).contains(fixture))
    }

    @Test fun verifyHistory() {
        val context = guardedContext()
        val history = DebugLocalHistoryStore(context)
        val rows = history.read(peer, epoch + 60_000L)
        check(rows.size == 2)
        check(rows[0] == LocalHistoryPolicy.SavedMessage(
            LocalHistoryPolicy.Direction.WRITTEN_HERE, 71L, fixture, epoch,
            epoch + LocalHistoryPolicy.ONE_DAY))
        check(rows[1] == LocalHistoryPolicy.SavedMessage(
            LocalHistoryPolicy.Direction.RECEIVED_HERE, 72L, fixture, epoch,
            epoch + LocalHistoryPolicy.ONE_HOUR))
        check(history.read(ByteArray(32) { 99 }, epoch + 60_000L).isEmpty())
    }

    @Test fun verifyHistoryExpiry() {
        val context = guardedContext()
        val history = DebugLocalHistoryStore(context)
        val rows = history.read(peer, epoch + LocalHistoryPolicy.ONE_HOUR)
        check(rows.size == 1 && rows[0].sourceId == 71L)
        check(rows[0].expiresAtMs == epoch + LocalHistoryPolicy.ONE_DAY)
        check(history.read(peer, epoch + LocalHistoryPolicy.ONE_DAY).isEmpty())
        check(!File(context.noBackupFilesDir,
            "eden_comms_local_history_debug_v1/encrypted.ec1").exists())
    }

    private fun ownPin(): ByteArray =
        checkNotNull(AndroidKeystoreIdentity().existing()).publicFingerprint()

    private val day = PeerMemoryPolicy.ONE_DAY_MS
    private val secondPeer = ByteArray(32) { (it + 65).toByte() }
    private fun memoryPath(context: android.content.Context) =
        File(context.noBackupFilesDir, "eden_comms_peer_memory_debug_v1/peers.ec1")

    @Test fun seedPeerMemory() {
        val context = guardedContext()
        val memory = DebugPeerMemoryStore(context)
        val own = ownPin()
        check(!memoryPath(context).exists())
        check(memory.rememberedUntil(own, peer, epoch) == null)
        check(!memoryPath(context).exists())
        check(memory.remember(own, own, 1, epoch) == null)
        check(!memoryPath(context).exists())
        check(memory.remember(own, peer, 1, epoch) == epoch + day)
        check(memory.remember(own, secondPeer, 2, epoch) == epoch + 2 * day)
        val file = memoryPath(context)
        check(file.isFile)
        val bytes = file.readBytes().toString(Charsets.ISO_8859_1)
        check(!bytes.contains(peer.toString(Charsets.ISO_8859_1)))
        check(!bytes.contains(secondPeer.toString(Charsets.ISO_8859_1)))
    }

    @Test fun verifyPeerMemory() {
        val context = guardedContext()
        val memory = DebugPeerMemoryStore(context)
        val own = ownPin()
        val now = epoch + 60_000L
        check(memory.rememberedUntil(own, peer, now) == epoch + day)
        check(memory.rememberedUntil(own, secondPeer, now) == epoch + 2 * day)
        check(memory.rememberedUntil(own, ByteArray(32) { 99 }, now) == null)
        // A longer explicit choice must not extend an existing record.
        check(memory.remember(own, peer, 30, now) == epoch + day)
    }

    @Test fun verifyPeerMemoryExpiry() {
        val context = guardedContext()
        val memory = DebugPeerMemoryStore(context)
        val own = ownPin()
        check(memory.rememberedUntil(own, peer, epoch + day) == null)
        check(memory.rememberedUntil(own, secondPeer, epoch + day) == epoch + 2 * day)
        check(memory.rememberedUntil(own, secondPeer, epoch + 2 * day) == null)
        check(!memoryPath(context).exists())
    }

    @Test fun verifyPeerMemoryWrongIdentity() {
        val context = guardedContext()
        val memory = DebugPeerMemoryStore(context)
        val own = ownPin()
        // Independent fixture after expiry; wrong identity intentionally purges.
        val now = epoch + 3 * day
        check(!memoryPath(context).exists())
        check(memory.remember(own, peer, 1, now) == now + day)
        val other = own.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        check(memory.rememberedUntil(other, peer, now) == null)
        check(!memoryPath(context).exists())
        check(memory.rememberedUntil(own, peer, now) == null)
    }

    private fun historyPath(context: android.content.Context) =
        File(context.noBackupFilesDir, "eden_comms_local_history_debug_v1/encrypted.ec1")

    private fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private val historyAlias = "eden_comms_debug_history_aes_1"
    private val memoryAlias = "eden_comms_debug_peer_memory_aes_1"

    private fun corrupt(file: File) {
        val bytes = file.readBytes()
        check(bytes.size > 16)
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
        file.writeBytes(bytes)
    }

    // Each negative case seeds a fresh synthetic fixture after prior expiry/purge.
    // Never delete the identity alias or touch a personal installation.
    @Test fun verifyHistoryCorruption() {
        val context = guardedContext()
        val store = DebugLocalHistoryStore(context)
        val file = historyPath(context)
        val now = epoch + 4 * day
        check(!file.exists())
        check(store.save(peer, LocalHistoryPolicy.Direction.WRITTEN_HERE,
            81L, fixture, LocalHistoryPolicy.ONE_DAY, now))
        check(store.read(peer, now).size == 1)
        corrupt(file)
        check(store.read(peer, now).isEmpty())
        check(!file.exists())
        check(store.read(peer, now).isEmpty())
    }

    @Test fun verifyHistoryMissingKey() {
        val context = guardedContext()
        val store = DebugLocalHistoryStore(context)
        val file = historyPath(context)
        val now = epoch + 5 * day
        check(!file.exists())
        check(store.save(peer, LocalHistoryPolicy.Direction.WRITTEN_HERE,
            82L, fixture, LocalHistoryPolicy.ONE_DAY, now))
        check(store.read(peer, now).size == 1)
        check(keyStore().containsAlias(historyAlias))
        keyStore().deleteEntry(historyAlias)
        check(file.isFile && !keyStore().containsAlias(historyAlias))
        check(store.read(peer, now).isEmpty())
        check(!file.exists() && !keyStore().containsAlias(historyAlias))
        check(store.save(peer, LocalHistoryPolicy.Direction.WRITTEN_HERE,
            83L, fixture, LocalHistoryPolicy.ONE_DAY, now))
        check(store.read(peer, now).single().sourceId == 83L)
        check(store.eraseAll())
    }

    @Test fun verifyPeerCorruption() {
        val context = guardedContext()
        val store = DebugPeerMemoryStore(context)
        val file = memoryPath(context)
        val own = ownPin()
        val now = epoch + 4 * day
        check(!file.exists())
        check(store.remember(own, peer, 1, now) == now + day)
        check(store.rememberedUntil(own, peer, now) == now + day)
        corrupt(file)
        check(store.rememberedUntil(own, peer, now) == null)
        check(!file.exists())
        check(store.rememberedUntil(own, peer, now) == null)
    }

    @Test fun verifyPeerMissingKey() {
        val context = guardedContext()
        val store = DebugPeerMemoryStore(context)
        val file = memoryPath(context)
        val own = ownPin()
        val now = epoch + 5 * day
        check(!file.exists())
        check(store.remember(own, peer, 1, now) == now + day)
        check(store.rememberedUntil(own, peer, now) == now + day)
        check(keyStore().containsAlias(memoryAlias))
        keyStore().deleteEntry(memoryAlias)
        check(file.isFile && !keyStore().containsAlias(memoryAlias))
        check(store.rememberedUntil(own, peer, now) == null)
        check(!file.exists() && !keyStore().containsAlias(memoryAlias))
        check(store.remember(own, secondPeer, 1, now) == now + day)
        check(store.rememberedUntil(own, peer, now) == null)
        check(store.rememberedUntil(own, secondPeer, now) == now + day)
        check(store.forgetAll())
    }


    // Existing encrypted records are deliberately present. These tests exercise
    // independent in-memory models, not a live TLS adapter or consent UI.
    private fun retainedFixture(): ByteArray {
        val ctx = guardedContext()
        val own = ownPin()
        val now = epoch + 60_000L
        check(DebugLocalHistoryStore(ctx).read(peer, now).size == 2)
        check(DebugPeerMemoryStore(ctx).rememberedUntil(own, peer, now) == epoch + day)
        return own
    }

    @Test fun verifyRetainedDataDoesNotAuthorizeModel() {
        val own = retainedFixture()
        val gate = com.edenpractical.comms.transport.DebugApprovalGate()
        val policy = ProductionSessionAuthorization()
        val phase = ProductionSessionAuthorization.Phase.AWAITING_AUTHENTICATED_CHANNEL
        check(!gate.maySendPreset() && !gate.mayWriteConfirmation())
        check(!policy.approvalModelComplete)
        checkNotNull(policy.begin(own, peer))
        check(policy.phase == phase)
        check(!policy.approvalModelComplete)
        check(!policy.maySendProductionText && !policy.mayTransmitProductionVoice)
    }

    @Test fun verifyFreshAttemptRejectsOldModelApproval() {
        val own = retainedFixture()
        val policy = ProductionSessionAuthorization()
        val transcript = ByteArray(32) { 41 }
        val first = checkNotNull(policy.begin(own, peer))
        check(policy.onAuthenticatedChannel(first, peer, transcript))
        check(policy.localApproved(first, transcript))
        check(policy.onAuthenticatedRemoteApproval(first, transcript))
        check(policy.approvalModelComplete)
        check(!policy.maySendProductionText && !policy.mayTransmitProductionVoice)
        policy.transportLost(first)
        val next = checkNotNull(policy.begin(own, peer))
        check(first != next)
        check(!policy.onAuthenticatedChannel(first, peer, transcript))
        check(!policy.localApproved(first, transcript))
        check(!policy.onAuthenticatedRemoteApproval(first, transcript))
        policy.transportLost(first)
        val freshTranscript = ByteArray(32) { 42 }
        check(policy.onAuthenticatedChannel(next, peer, freshTranscript))
        check(policy.localApproved(next, freshTranscript))
        check(!policy.approvalModelComplete)
        check(!policy.onAuthenticatedRemoteApproval(first, transcript))
        check(!policy.approvalModelComplete)
        check(policy.onAuthenticatedRemoteApproval(next, freshTranscript))
        check(policy.approvalModelComplete)
        check(!policy.maySendProductionText && !policy.mayTransmitProductionVoice)
        policy.endSession()
        check(!policy.approvalModelComplete)
    }

    @Test fun verifyDeclineAndDifferentPeerModel() {
        val own = retainedFixture()
        val gate = com.edenpractical.comms.transport.DebugApprovalGate()
        gate.localWritten()
        gate.decline()
        gate.peerObserved()
        gate.localConfirmationWritten()
        gate.peerConfirmationObserved()
        check(!gate.maySendPreset())
        gate.close()
        check(!gate.maySendPreset())
        val fresh = com.edenpractical.comms.transport.DebugApprovalGate()
        check(!fresh.maySendPreset())
        val policy = ProductionSessionAuthorization()
        val attempt = checkNotNull(policy.begin(own, secondPeer))
        check(!policy.onAuthenticatedChannel(attempt, peer, ByteArray(32) { 43 }))
        check(policy.phase == ProductionSessionAuthorization.Phase.BLOCKED)
        check(!policy.approvalModelComplete)
        check(!policy.maySendProductionText && !policy.mayTransmitProductionVoice)
    }


    // Isolated fixture after the original storage failure cases: no changes
    // to the earlier upgrade/expiry fixtures and no live consent UI claim.
    @Test fun verifyRetentionSelectionWithEncryptedStore() {
        val context = guardedContext()
        val store = DebugLocalHistoryStore(context)
        val now = epoch + 6 * day
        check(!historyPath(context).exists())
        val direction = LocalHistoryPolicy.Direction.WRITTEN_HERE
        check(store.save(peer, direction, 91L, fixture, LocalHistoryPolicy.ONE_DAY, now))
        val original = store.read(peer, now).single()
        var selection = SessionHistorySelection.fresh().activate(peer)
        check(selection.durationMs == LocalHistoryPolicy.SESSION_ONLY)
        // Mirror the pairing callback's selection gate, not the callback itself.
        fun persistIfAllowed(id: Long, disappearing: Boolean): Boolean {
            val pin = selection.peerPin() ?: return false
            if (!selection.maySave(disappearing)) return false
            return store.save(pin, direction, id, fixture, selection.durationMs, now)
        }
        check(!persistIfAllowed(92L, false))
        check(!store.save(peer, direction, 92L, fixture, selection.durationMs, now))
        check(store.read(peer, now) == listOf(original))
        check(store.changeRetention(peer, LocalHistoryPolicy.THIRTY_DAYS, now))
        selection = selection.choose(LocalHistoryPolicy.THIRTY_DAYS)
        check(persistIfAllowed(93L, false))
        check(!persistIfAllowed(94L, true))
        val retained = store.read(peer, now)
        check(retained.size == 2 && retained[0] == original)
        check(retained[1].sourceId == 93L)
        check(retained[1].expiresAtMs == now + LocalHistoryPolicy.THIRTY_DAYS)
        selection = selection.reset()
        check(selection.peerPin() == null && !persistIfAllowed(95L, false))
        selection = selection.activate(peer)
        check(selection.durationMs == LocalHistoryPolicy.SESSION_ONLY)
        check(!persistIfAllowed(96L, false))
        check(store.read(peer, now) == retained)
        selection = selection.activate(secondPeer)
        check(selection.durationMs == LocalHistoryPolicy.SESSION_ONLY)
        check(!persistIfAllowed(97L, false))
        check(store.read(secondPeer, now).isEmpty())
        check(store.read(peer, now) == retained)
        // Explicit off is different from a fresh session's default: it purges.
        selection = selection.activate(peer)
        check(store.changeRetention(peer, LocalHistoryPolicy.SESSION_ONLY, now))
        selection = selection.choose(LocalHistoryPolicy.SESSION_ONLY)
        check(!persistIfAllowed(98L, false))
        check(store.read(peer, now).isEmpty())
        check(!historyPath(context).exists())
    }


    // Real Android provider and shared protocol over loopback TCP only.
    // Synthetic decisions, not physical radio or human consent acceptance.
    @Test fun verifySharedStreamConsent() = verifySharedStream(false)

    @Test fun verifySharedStreamText() = verifySharedStream(true)

    @Test fun verifySharedStreamVoice() = verifySharedStream(false, true)

    @Test fun verifySharedStreamVoiceReliability() = verifySharedStream(false, true, true)

    @Test fun verifySharedStreamFloorContention() = verifySharedStream(false, true, true, true)

    @Test fun verifySharedStreamCanceledFloor() = verifySharedStream(false, true, true, canceledFloor = true)

    @Test fun verifySharedStreamPacedVoice() = verifySharedStream(false, true, true, pacedVoice = true)

    @Test fun verifySharedStreamOneSecondVoice() = verifySharedStream(false, true, true, pacedVoice = true, pacedFrames = 50)

    @Test fun verifySharedStreamMaxVoice() = verifySharedStream(false, true, true, pacedVoice = true, pacedFrames = 150)

    @Test fun verifySharedStreamInterruptedVoice() = verifySharedStream(false, true, interruptedVoice = true)

    @Test fun verifySharedStreamFreshReconnect() = verifySharedStream(false, freshReconnect = true)

    @Test fun verifyEncryptedAuthorizationReplay() = verifySharedStream(false, encryptedReplay = true)

    private fun verifySharedStream(exerciseText: Boolean, exerciseVoice: Boolean = false, reliability: Boolean = false, contention: Boolean = false, canceledFloor: Boolean = false, pacedVoice: Boolean = false, pacedFrames: Int = 25, interruptedVoice: Boolean = false, freshReconnect: Boolean = false, encryptedReplay: Boolean = false) {
        guardedContext()
        var qaPhase = "identity"
        val host = checkNotNull(AndroidKeystoreIdentity().existing())
        val alias = "eden_qa_disposable_stream_peer"
        val ks = keyStore()
        check(!ks.containsAlias(alias))
        val now = System.currentTimeMillis()
        try {
            java.security.KeyPairGenerator.getInstance("EC", "AndroidKeyStore").apply {
                initialize(android.security.keystore.KeyGenParameterSpec.Builder(
                    alias, android.security.keystore.KeyProperties.PURPOSE_SIGN or
                        android.security.keystore.KeyProperties.PURPOSE_VERIFY)
                    .setAlgorithmParameterSpec(java.security.spec.ECGenParameterSpec("secp256r1"))
                    .setDigests("SHA-256", "NONE")
                    .setCertificateSubject(javax.security.auth.x500.X500Principal("CN=Disposable QA peer"))
                    .setCertificateSerialNumber(java.math.BigInteger.ONE)
                    .setCertificateNotBefore(java.util.Date(now - 86_400_000L))
                    .setCertificateNotAfter(java.util.Date(now + 86_400_000L))
                    .build())
                generateKeyPair()
            }
            qaPhase = "peer_identity"
            val entry = keyStore().getEntry(alias, null) as KeyStore.PrivateKeyEntry
            val join = LocalTlsIdentity(entry.certificate as java.security.cert.X509Certificate, entry.privateKey)
            check(!host.publicFingerprint().contentEquals(join.publicFingerprint()))
            // Instrumentation-only capture/replacement of the first encrypted
            // consent record, armed by the actual consent callback. Neither
            // the production probe nor its TLS engine is modified.
            val recorded = arrayOfNulls<ByteArray>(2)
            fun runPair(decline: Boolean, interrupt: Boolean = interruptedVoice, text: Boolean = exerciseText, replayMode: Int = 0) {
                qaPhase = when (replayMode) { 1 -> "capture_approval"; 2 -> "replay_approval"; else -> if (decline) "decline_pair" else "approve_pair" }
                val binding = SessionProofBinding(host.publicFingerprint(), join.publicFingerprint(),
                    ByteArray(16).also { SecureRandom().nextBytes(it) },
                    ByteArray(16).also { SecureRandom().nextBytes(it) })
                val expires = System.currentTimeMillis() / 1000 + 180
                val left = com.edenpractical.comms.bluetooth.DebugBluetoothTlsProbeInput(
                    host, join.publicFingerprint(), true, binding, expires)
                val right = com.edenpractical.comms.bluetooth.DebugBluetoothTlsProbeInput(
                    join, host.publicFingerprint(), false, binding, expires)
                val admitted = java.util.concurrent.atomic.AtomicInteger()
                val textCompleted = java.util.concurrent.CountDownLatch(2)
                val hostFloorHeld = java.util.concurrent.CountDownLatch(1)
                val joinerDenied = java.util.concurrent.CountDownLatch(1)
                val hostFloorReleased = java.util.concurrent.CountDownLatch(1)
                val joinerCanceled = java.util.concurrent.CountDownLatch(1)
                val hostStage = java.util.concurrent.atomic.AtomicReference("START")
                val joinStage = java.util.concurrent.atomic.AtomicReference("START")
                val requested = java.util.concurrent.CountDownLatch(2)
                val bothDecided = java.util.concurrent.CountDownLatch(2)
                val loop = java.net.InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))
                val pool = java.util.concurrent.Executors.newFixedThreadPool(2)
                try {
                    java.net.ServerSocket(0, 1, loop).use { listener ->
                        java.net.Socket(loop, listener.localPort).use { client ->
                            listener.accept().use { server ->
                                server.soTimeout = 15_000
                                client.soTimeout = 15_000
                                val replaced = java.util.concurrent.atomic.AtomicInteger()
                                val tlsRejected = java.util.concurrent.atomic.AtomicInteger()
                                fun worker(socket: java.net.Socket,
                                           input: com.edenpractical.comms.bluetooth.DebugBluetoothTlsProbeInput,
                                           reject: Boolean): Boolean {
                                    val side = if (input.hostRole) 0 else 1
                                    var armed = false
                                    val raw = socket.getOutputStream()
                                    val wire = object : java.io.OutputStream() {
                                        override fun write(b: Int) {
                                            check(!armed)
                                            raw.write(b)
                                        }
                                        override fun write(bytes: ByteArray, off: Int, len: Int) {
                                            if (!armed) {
                                                raw.write(bytes, off, len)
                                                return
                                            }
                                            armed = false
                                            val record = bytes.copyOfRange(off, off + len)
                                            try {
                                                // The control transport emits a single complete
                                                // ciphertext record for the first APPROVE.
                                                com.edenpractical.comms.bluetooth.DebugTlsRecordBoundary.requireSingleCiphertext(record)
                                                if (replayMode == 1) {
                                                    check(recorded[side] == null)
                                                    recorded[side] = record.copyOf()
                                                    raw.write(record)
                                                } else {
                                                    val stale = checkNotNull(recorded[side])
                                                    check(!record.contentEquals(stale))
                                                    replaced.incrementAndGet()
                                                    raw.write(stale)
                                                }
                                            } finally { record.fill(0) }
                                        }
                                        override fun flush() = raw.flush()
                                    }
                                    return try {
                                        com.edenpractical.comms.bluetooth.DebugRfcommTlsProbe.runStreams(
                                            socket.getInputStream(), wire, input,
                                            onVerifiedStage = { stage ->
                                                (if (input.hostRole) hostStage else joinStage).set(stage.name)
                                            },
                                            onApprovedChannel = { engine, wireIn, wireOut ->
                                                check(engine.session.protocol == "TLSv1.3")
                                                check(bothDecided.count == 0L)
                                                admitted.incrementAndGet()
                                                if (text) verifyApprovedText(engine, wireIn, wireOut, socket, input.hostRole, textCompleted)
                                                if (interrupt) verifyInterruptedVoice(engine, wireIn, wireOut, socket, input.hostRole, textCompleted)
                                                else if (exerciseVoice) verifyApprovedVoice(engine, wireIn, wireOut, socket, input.hostRole, textCompleted, reliability, contention, hostFloorHeld, joinerDenied, hostFloorReleased, canceledFloor, joinerCanceled, pacedVoice, pacedFrames)
                                            }
                                        ) { decision ->
                                            requested.countDown()
                                            check(requested.await(10, java.util.concurrent.TimeUnit.SECONDS))
                                            check(admitted.get() == 0)
                                            if (replayMode != 0) armed = true
                                            check(if (reject) decision.decline() else decision.approve())
                                            bothDecided.countDown()
                                            check(bothDecided.await(10, java.util.concurrent.TimeUnit.SECONDS))
                                        }.close()
                                        true
                                    } catch (_: com.edenpractical.comms.bluetooth.DebugBluetoothConsentDenied) {
                                        false
                                    } catch (error: javax.net.ssl.SSLException) {
                                        if (replayMode != 2) throw error
                                        check(!armed)
                                        check((if (input.hostRole) hostStage else joinStage).get() == "COMMITMENT")
                                        tlsRejected.incrementAndGet()
                                        false
                                    }
                                }
                                val a = pool.submit(java.util.concurrent.Callable { worker(server, left, false) })
                                val b = pool.submit(java.util.concurrent.Callable { worker(client, right, decline) })
                                try {
                                    val allowed = !decline && replayMode != 2
                                    check(a.get(35, java.util.concurrent.TimeUnit.SECONDS) == allowed)
                                    check(b.get(35, java.util.concurrent.TimeUnit.SECONDS) == allowed)
                                    check(admitted.get() == if (allowed) 2 else 0)
                                    if (replayMode == 1) check(recorded.all { it != null })
                                    if (replayMode == 2) {
                                        check(replaced.get() == 2 && tlsRejected.get() == 2)
                                        check(bothDecided.count == 0L)
                                    }
                                } catch (error: Exception) {
                                    val cause = if (error is java.util.concurrent.ExecutionException) error.cause ?: error else error
                                    val kind = when (cause) {
                                        is javax.net.ssl.SSLException -> when (cause.message) {
                                            "Unexpected TLS handshake wrap" -> "HANDSHAKE_WRAP"
                                            "Unexpected TLS handshake unwrap" -> "HANDSHAKE_UNWRAP"
                                            "No completed initial TLS handshake" -> "HANDSHAKE_INCOMPLETE"
                                            "TLS handshake exceeded bounded diagnostic steps" -> "HANDSHAKE_LIMIT"
                                            "Unsupported Bluetooth TLS control provider state" -> "PROVIDER_STATE"
                                            "TLS engine exporter requires Android 12 or newer",
                                            "TLS provider does not support channel exporter" -> "EXPORTER_UNSUPPORTED"
                                            else -> if (cause is javax.net.ssl.SSLPeerUnverifiedException)
                                                "PIN_VERIFICATION" else if (cause is javax.net.ssl.SSLHandshakeException)
                                                "HANDSHAKE_PROVIDER" else "SSL"
                                        }
                                        is java.net.SocketTimeoutException -> "SOCKET_TIMEOUT"
                                        is java.util.concurrent.TimeoutException -> "WORKER_TIMEOUT"
                                        is java.io.IOException -> "IO"
                                        is IllegalStateException -> "STATE"
                                        is IllegalArgumentException -> "ARGUMENT"
                                        else -> "OTHER"
                                    }
                                    throw AssertionError("EC_QA_STREAM ${qaPhase} ${hostStage.get()} ${joinStage.get()} ${kind}")
                                }
                            }
                        }
                    }
                } finally {
                    pool.shutdownNow()
                    left.close()
                    right.close()
                }
            }
            if (encryptedReplay) {
                try {
                    runPair(false, text = false, replayMode = 1)
                    runPair(false, text = false, replayMode = 2)
                    runPair(false, text = true)
                } finally { recorded.forEach { it?.fill(0) } }
            } else if (freshReconnect) {
                // Same keystore identities, new sockets, binding nonces and decision gates.
                runPair(false, interrupt = true, text = false)
                runPair(true, interrupt = false, text = false)
                runPair(false, interrupt = false, text = true)
            } else {
                runPair(false)
                if (!exerciseText && !exerciseVoice) runPair(true)
            }
        } catch (error: Exception) {
            val kind = when (error) {
                is java.security.GeneralSecurityException -> "SECURITY"
                is IllegalArgumentException -> "ARGUMENT"
                is IllegalStateException -> "STATE"
                is java.io.IOException -> "IO"
                else -> "OTHER"
            }
            throw AssertionError("EC_QA_STREAM ${qaPhase} START START ${kind}")
        } finally {
            keyStore().deleteEntry(alias)
        }
        proveSigning(host)
    }

    private fun verifyApprovedText(
        engine: javax.net.ssl.SSLEngine,
        wireIn: java.io.InputStream,
        wireOut: java.io.OutputStream,
        socket: java.net.Socket,
        hostRole: Boolean,
        bothCompleted: java.util.concurrent.CountDownLatch
    ) {
        val mine = if (hostRole) "QA host text" else "QA join text"
        val theirs = if (hostRole) "QA join text" else "QA host text"
        val events = java.util.concurrent.LinkedBlockingQueue<com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event>(16)
        val channel = com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel(
            engine, wireIn, wireOut, hostRole
        ) { event -> check(events.offer(event)) }
        val reader = java.util.concurrent.Executors.newSingleThreadExecutor()
        val closing = java.util.concurrent.atomic.AtomicBoolean(false)
        val task = reader.submit {
            try {
                channel.runUntilClosed()
                check(closing.get())
            } catch (error: java.io.IOException) {
                if (!closing.get() && bothCompleted.count != 0L) throw error
            }
        }
        try {
            check(events.poll(10, java.util.concurrent.TimeUnit.SECONDS) ===
                com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Ready)
            check(!channel.beginLiveVoice())
            check(!channel.offerVoiceClip(ByteArray(com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.PCM_BYTES)))
            check(channel.offerText(mine))
            var written: Long? = null
            var ack: Long? = null
            var received = false
            val deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10)
            while (written == null || ack == null || !received) {
                val remaining = deadline - System.nanoTime()
                check(remaining > 0)
                when (val event = checkNotNull(events.poll(remaining, java.util.concurrent.TimeUnit.NANOSECONDS))) {
                    is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Written -> {
                        check(written == null && event.text == mine)
                        written = event.id
                    }
                    is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Received -> {
                        check(!received && event.text == theirs && event.id > 0)
                        received = true
                    }
                    is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Acknowledged -> {
                        check(ack == null)
                        ack = event.id
                    }
                    else -> error("Unexpected synthetic channel event")
                }
            }
            check(written == ack && checkNotNull(written) > 0)
            bothCompleted.countDown()
            check(bothCompleted.await(10, java.util.concurrent.TimeUnit.SECONDS))
        } finally {
            closing.set(true)
            channel.close()
            socket.close()
            reader.shutdown()
            try { task.get(5, java.util.concurrent.TimeUnit.SECONDS) }
            finally { reader.shutdownNow() }
        }
        check(!channel.offerText(mine))
        check(!channel.beginLiveVoice())
    }

    @Test fun verifyAuthorizationReplayRejection() {
        guardedContext()
        val codec = com.edenpractical.comms.bluetooth.DebugBluetoothConsentFrame
        val gateType = com.edenpractical.comms.transport.DebugApprovalGate.State.WAITING
        val oldBinding = SessionProofBinding(ByteArray(32) { 1 }, ByteArray(32) { 2 },
            ByteArray(16) { 3 }, ByteArray(16) { 4 })
        val newBinding = SessionProofBinding(ByteArray(32) { 1 }, ByteArray(32) { 2 },
            ByteArray(16) { 8 }, ByteArray(16) { 9 })
        val oldChallenges = SessionProofChallenges(ByteArray(16) { 5 }, ByteArray(16) { 6 })
        val newChallenges = SessionProofChallenges(ByteArray(16) { 10 }, ByteArray(16) { 11 })
        val oldExporter = ByteArray(32) { 7 }
        val newExporter = ByteArray(32) { 12 }
        val old = DebugApprovalCommitment.derive(oldBinding, oldChallenges, oldExporter)
        val current = DebugApprovalCommitment.derive(newBinding, newChallenges, newExporter)
        fun read(bytes: ByteArray, host: Boolean, digest: ByteArray) =
            codec.read(java.io.ByteArrayInputStream(bytes), host, digest)
        fun reject(bytes: ByteArray, host: Boolean, digest: ByteArray) {
            try {
                read(bytes, host, digest)
                error("Unexpected consent frame acceptance")
            } catch (_: com.edenpractical.comms.bluetooth.DebugBluetoothConsentFrameException) {
                // Exact protocol rejection, not an arbitrary exception.
            }
        }
        try {
            check(!DebugApprovalCommitment.matches(old, current))
            for (host in listOf(true, false)) {
                for (kind in com.edenpractical.comms.bluetooth.DebugBluetoothConsentFrame.Type.entries) {
                    val stale = codec.encode(host, kind, old)
                    val fresh = codec.encode(host, kind, current)
                    try {
                        check(read(stale, host, old) == kind)
                        reject(stale, host, current)
                        reject(fresh, !host, current)
                        check(read(fresh, host, current) == kind)
                    } finally { stale.fill(0); fresh.fill(0) }
                }
            }
            // Gate checks are deliberately separate from frame decoding:
            // a validly encoded duplicate is not a new authorization event.
            val duplicate = com.edenpractical.comms.transport.DebugApprovalGate()
            val early = com.edenpractical.comms.transport.DebugApprovalGate()
            val fresh = com.edenpractical.comms.transport.DebugApprovalGate()
            val repeatedConfirm = com.edenpractical.comms.transport.DebugApprovalGate()
            try {
                check(duplicate.snapshot() == gateType)
                duplicate.localWritten()
                duplicate.peerObserved()
                check(duplicate.peerObserved() == com.edenpractical.comms.transport.DebugApprovalGate.State.INVALID)
                check(!duplicate.mayWriteConfirmation() && !duplicate.maySendPreset())
                duplicate.localConfirmationWritten()
                duplicate.peerConfirmationObserved()
                check(!duplicate.maySendPreset())

                early.localWritten()
                check(early.peerConfirmationObserved() == com.edenpractical.comms.transport.DebugApprovalGate.State.INVALID)
                check(!early.maySendPreset())

                for (g in listOf(fresh, repeatedConfirm)) {
                    check(!g.maySendPreset())
                    g.localWritten()
                    g.peerObserved()
                    check(g.mayWriteConfirmation() && !g.maySendPreset())
                    g.localConfirmationWritten()
                    check(!g.maySendPreset())
                    check(g.peerConfirmationObserved() == com.edenpractical.comms.transport.DebugApprovalGate.State.CONFIRMED)
                    check(g.maySendPreset())
                }
                check(repeatedConfirm.peerConfirmationObserved() == com.edenpractical.comms.transport.DebugApprovalGate.State.INVALID)
                check(!repeatedConfirm.maySendPreset())
                fresh.close()
                check(!fresh.maySendPreset())
            } finally {
                duplicate.close(); early.close(); fresh.close(); repeatedConfirm.close()
            }
        } finally {
            old.fill(0); current.fill(0)
            oldExporter.fill(0); newExporter.fill(0)
            oldChallenges.clear(); newChallenges.clear()
        }
    }

    @Test fun verifyIncompleteVoiceDisposal() {
        guardedContext()
        val codec = com.edenpractical.comms.protocol.DebugLanVoiceWireCodec
        val partial = ByteArray(codec.PCM_BYTES) { 0x55.toByte() }
        val fresh = ByteArray(codec.PCM_BYTES) { 0x23.toByte() }
        val interrupted = com.edenpractical.comms.protocol.DebugLanVoiceAssembler()
        val malformed = com.edenpractical.comms.protocol.DebugLanVoiceAssembler()
        val replacement = com.edenpractical.comms.protocol.DebugLanVoiceAssembler()
        // Test APK only: inspect the exact owned array, not a copied snapshot.
        // This is a scoped JVM array check, not a whole-process erasure claim.
        val field = com.edenpractical.comms.protocol.DebugLanVoiceAssembler::class.java
            .getDeclaredField("data").apply { isAccessible = true }
        fun buffer(a: com.edenpractical.comms.protocol.DebugLanVoiceAssembler) =
            field.get(a) as ByteArray
        fun accept(a: com.edenpractical.comms.protocol.DebugLanVoiceAssembler,
                   f: com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Frame): ByteArray? =
            try { a.accept(f) } finally { f.clear() }
        fun reject(a: com.edenpractical.comms.protocol.DebugLanVoiceAssembler,
                   f: com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Frame) {
            try {
                val unexpected = accept(a, f)
                unexpected?.fill(0)
                error("Unexpected assembler acceptance")
            } catch (_: com.edenpractical.comms.protocol.TestPacketException) {
                check(buffer(a).all { it == 0.toByte() })
            }
        }
        try {
            for (a in listOf(interrupted, malformed)) {
                check(accept(a, codec.start(1L)) == null)
                check(accept(a, codec.data(1L, 0, partial)) == null)
                val owned = buffer(a)
                check(owned.size == codec.MAX_PCM_BYTES)
                check(owned.take(codec.PCM_BYTES).all { it == 0x55.toByte() })
                check(owned.drop(codec.PCM_BYTES).all { it == 0.toByte() })
                if (a === interrupted) a.clear()
                else reject(a, codec.data(1L, 2, partial)) // Missing sequence 1.
                check(buffer(a) === owned && owned.all { it == 0.toByte() })
                reject(a, codec.end(1L, 1))
                reject(a, codec.start(2L))
                reject(a, codec.data(1L, 1, partial))
            }
            // A new assembler has independent state; old continuation cannot
            // complete on the invalidated objects, and a fresh turn is exact.
            check(buffer(replacement).all { it == 0.toByte() })
            check(buffer(replacement) !== buffer(interrupted))
            check(accept(replacement, codec.start(1L)) == null)
            check(accept(replacement, codec.data(1L, 0, fresh)) == null)
            val clip = checkNotNull(accept(replacement, codec.end(1L, 1)))
            try { check(clip.contentEquals(fresh)) } finally { clip.fill(0) }
            check(buffer(replacement).all { it == 0.toByte() })
        } finally {
            interrupted.clear()
            malformed.clear()
            replacement.clear()
            partial.fill(0)
            fresh.fill(0)
        }
    }

    private fun verifyInterruptedVoice(
        engine: javax.net.ssl.SSLEngine,
        wireIn: java.io.InputStream,
        wireOut: java.io.OutputStream,
        socket: java.net.Socket,
        hostRole: Boolean,
        bothCompleted: java.util.concurrent.CountDownLatch
    ) {
        val pcm = ByteArray(com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.PCM_BYTES) { (it % 127).toByte() }
        val events = java.util.concurrent.LinkedBlockingQueue<com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event>(16)
        val channel = com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel(
            engine, wireIn, wireOut, hostRole
        ) { event -> check(events.offer(event)) }
        val reader = java.util.concurrent.Executors.newSingleThreadExecutor()
        val task = reader.submit {
            try {
                channel.runUntilClosed()
            } catch (e: java.io.IOException) {
                // Socket loss is expected; a read timeout is not.
                check(e !is java.net.SocketTimeoutException)
            }
        }
        fun next() = checkNotNull(events.poll(5, java.util.concurrent.TimeUnit.SECONDS))
        try {
            check(next() === com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Ready)
            if (hostRole) {
                val start = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.LiveVoiceFrame
                check(start.kind == com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Kind.START && start.pcm.isEmpty())
                val data = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.LiveVoiceFrame
                try {
                    check(data.kind == com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Kind.DATA && data.pcm.contentEquals(pcm))
                } finally { data.pcm.fill(0) }
                // Abort the actual socket after receiving DATA, before END.
                socket.close()
            } else {
                check(channel.requestVoiceFloor() == com.edenpractical.comms.transport.DebugLanVoiceFloor.Ask.PENDING)
                check(next() === com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.FloorGranted)
                check(channel.beginLiveVoice())
                check(channel.offerLiveVoiceFrame(pcm))
                // Deliberately never submit END; peer closes after receiving DATA.
            }
            task.get(5, java.util.concurrent.TimeUnit.SECONDS)
            check(channel.requestVoiceFloor() == com.edenpractical.comms.transport.DebugLanVoiceFloor.Ask.BUSY)
            check(!channel.beginLiveVoice())
            check(!channel.offerLiveVoiceFrame(pcm))
            check(!channel.finishLiveVoice())
            check(!channel.offerVoiceClip(pcm))
            check(!channel.offerText("QA disconnected"))
            // Neither endpoint may report a completed turn after this partial exchange.
            check(events.all { it === com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Failed })
            bothCompleted.countDown()
            check(bothCompleted.await(10, java.util.concurrent.TimeUnit.SECONDS))
        } finally {
            channel.close()
            socket.close()
            reader.shutdownNow()
            pcm.fill(0)
            events.forEach { event ->
                when (event) {
                    is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.LiveVoiceFrame -> event.pcm.fill(0)
                    is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.VoiceReceived -> event.pcm.fill(0)
                    else -> Unit
                }
            }
            events.clear()
        }
    }

    private fun verifyApprovedVoice(
        engine: javax.net.ssl.SSLEngine,
        wireIn: java.io.InputStream,
        wireOut: java.io.OutputStream,
        socket: java.net.Socket,
        hostRole: Boolean,
        bothCompleted: java.util.concurrent.CountDownLatch,
        reliability: Boolean,
        contention: Boolean,
        hostFloorHeld: java.util.concurrent.CountDownLatch,
        joinerDenied: java.util.concurrent.CountDownLatch,
        hostFloorReleased: java.util.concurrent.CountDownLatch,
        canceledFloor: Boolean,
        joinerCanceled: java.util.concurrent.CountDownLatch,
        pacedVoice: Boolean,
        pacedFrames: Int
    ) {
        val pcm = ByteArray(com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.PCM_BYTES) {
            (it % 127).toByte()
        }
        require(pacedFrames in 1..com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.MAX_FRAMES)
        val frames = if (pacedVoice) pacedFrames else if (reliability) 3 else 1
        fun frame(index: Int) = ByteArray(pcm.size) { (pcm[it].toInt() xor index).toByte() }
        fun assembled() = ByteArray(pcm.size * frames) { (pcm[it % pcm.size].toInt() xor (it / pcm.size)).toByte() }
        val events = java.util.concurrent.LinkedBlockingQueue<com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event>(16)
        val channel = com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel(
            engine, wireIn, wireOut, hostRole
        ) { event -> check(events.offer(event)) }
        val reader = java.util.concurrent.Executors.newSingleThreadExecutor()
        val closing = java.util.concurrent.atomic.AtomicBoolean(false)
        val task = reader.submit {
            try {
                // Only delay the host application reader, after bilateral TLS consent.
                // This guarantees cancellation precedes delivery of the first GRANT.
                if (canceledFloor && hostRole)
                    check(joinerCanceled.await(5, java.util.concurrent.TimeUnit.SECONDS))
                channel.runUntilClosed()
                check(closing.get())
            } catch (error: java.io.IOException) {
                if (!closing.get() && bothCompleted.count != 0L) throw error
            }
        }
        fun next() = checkNotNull(events.poll(5, java.util.concurrent.TimeUnit.SECONDS))
        fun receiveTurn() {
            val codecKinds = listOf(com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Kind.START) +
                List(frames) { com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Kind.DATA } +
                listOf(com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Kind.END)
            var index = 0
            for (kind in codecKinds) {
                val event = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.LiveVoiceFrame
                try {
                    check(event.kind == kind)
                    if (kind == com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.Kind.DATA) {
                        val expected = frame(index++)
                        try { check(event.pcm.contentEquals(expected)) } finally { expected.fill(0) }
                    } else check(event.pcm.isEmpty())
                } finally { event.pcm.fill(0) }
            }
            val clip = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.VoiceReceived
            val expected = assembled()
            try { check(clip.pcm.contentEquals(expected)) } finally { clip.pcm.fill(0); expected.fill(0) }
        }
        try {
            check(next() === com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Ready)
            check(!channel.beginLiveVoice())
            if (canceledFloor) {
                if (hostRole) {
                    val barrier = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Received
                    check(barrier.text == "QA canceled floor")
                    // REQUEST, CANCEL and text have been processed in wire order.
                    // Do not acquire the floor here: the retry can arrive immediately.
                } else {
                    check(channel.requestVoiceFloor() == com.edenpractical.comms.transport.DebugLanVoiceFloor.Ask.PENDING)
                    channel.cancelUnstartedVoiceFloor()
                    check(!channel.beginLiveVoice())
                    check(!channel.offerLiveVoiceFrame(pcm))
                    check(!channel.offerVoiceClip(pcm))
                    joinerCanceled.countDown()
                    check(channel.offerText("QA canceled floor"))
                    val written = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Written
                    val ack = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Acknowledged
                    check(written.text == "QA canceled floor" && written.id == ack.id)
                    // Host's GRANT precedes this ACK on the same encrypted stream.
                    // An erroneous FloorGranted callback would fail the event assertions.
                    check(!channel.beginLiveVoice())
                    check(!channel.offerLiveVoiceFrame(pcm))
                    check(!channel.offerVoiceClip(pcm))
                }
            }
            if (contention) {
                if (hostRole) {
                    check(channel.requestVoiceFloor() == com.edenpractical.comms.transport.DebugLanVoiceFloor.Ask.GRANTED)
                    hostFloorHeld.countDown()
                    check(joinerDenied.await(5, java.util.concurrent.TimeUnit.SECONDS))
                    channel.cancelUnstartedVoiceFloor()
                    check(!channel.beginLiveVoice())
                    hostFloorReleased.countDown()
                } else {
                    check(hostFloorHeld.await(5, java.util.concurrent.TimeUnit.SECONDS))
                    check(channel.requestVoiceFloor() == com.edenpractical.comms.transport.DebugLanVoiceFloor.Ask.PENDING)
                    check(next() === com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.FloorDenied)
                    check(!channel.beginLiveVoice())
                    check(!channel.offerLiveVoiceFrame(pcm))
                    check(!channel.offerVoiceClip(pcm))
                    joinerDenied.countDown()
                    check(hostFloorReleased.await(5, java.util.concurrent.TimeUnit.SECONDS))
                }
            }
            if (!hostRole) {
                check(channel.requestVoiceFloor() == com.edenpractical.comms.transport.DebugLanVoiceFloor.Ask.PENDING)
                check(next() === com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.FloorGranted)
                check(channel.beginLiveVoice())
                repeat(frames) { index ->
                    val data = frame(index)
                    try { check(channel.offerLiveVoiceFrame(data)) } finally { data.fill(0) }
                    // Pace synthetic capture; no retry or silent dropping on queue pressure.
                    if (pacedVoice) Thread.sleep(20)
                }
                // Reject overflow while the current turn is still active.
                if (frames == com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.MAX_FRAMES)
                    check(!channel.offerLiveVoiceFrame(pcm))
                check(channel.finishLiveVoice())
                check(!channel.offerLiveVoiceFrame(pcm))
                check(!channel.beginLiveVoice())
                check(!channel.offerVoiceClip(pcm))
                val written = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.VoiceWritten
                check(written.frames == frames)
                // Ordered text acts as a barrier after the encrypted RELEASE.
                check(channel.offerText("QA voice released"))
                val deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5)
                var writtenId: Long? = null
                var ackId: Long? = null
                while (writtenId == null || ackId == null) {
                    val remaining = deadline - System.nanoTime()
                    check(remaining > 0)
                    when (val event = checkNotNull(events.poll(remaining, java.util.concurrent.TimeUnit.NANOSECONDS))) {
                        is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Written -> {
                            check(writtenId == null && event.text == "QA voice released")
                            writtenId = event.id
                        }
                        is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Acknowledged -> {
                            check(ackId == null)
                            ackId = event.id
                        }
                        else -> error("Unexpected synthetic voice event")
                    }
                }
                check(writtenId == ackId)
                if (reliability) {
                    receiveTurn()
                    check(channel.offerText("QA host voice received"))
                    val sent = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Written
                    val ack = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Acknowledged
                    check(sent.id == ack.id && sent.text == "QA host voice received")
                }
            } else {
                receiveTurn()
                val released = next() as com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Received
                check(released.text == "QA voice released")
                check(channel.requestVoiceFloor() == com.edenpractical.comms.transport.DebugLanVoiceFloor.Ask.GRANTED)
                if (reliability) {
                    check(channel.beginLiveVoice())
                    repeat(frames) { index ->
                        val data = frame(index)
                        try { check(channel.offerLiveVoiceFrame(data)) } finally { data.fill(0) }
                        // Pace synthetic capture; no retry or silent dropping on queue pressure.
                        if (pacedVoice) Thread.sleep(20)
                    }
                    // Reject overflow while the current turn is still active.
                    if (frames == com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.MAX_FRAMES)
                        check(!channel.offerLiveVoiceFrame(pcm))
                    check(channel.finishLiveVoice())
                    var wrote = false
                    var confirmed = false
                    repeat(2) {
                        when (val event = next()) {
                            is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.VoiceWritten -> { check(!wrote && event.frames == frames); wrote = true }
                            is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.Received -> { check(!confirmed && event.text == "QA host voice received"); confirmed = true }
                            else -> error("Unexpected host voice event")
                        }
                    }
                    check(wrote && confirmed)
                } else channel.cancelUnstartedVoiceFloor()
                check(!channel.beginLiveVoice())
            }
            bothCompleted.countDown()
            check(bothCompleted.await(10, java.util.concurrent.TimeUnit.SECONDS))
        } finally {
            closing.set(true)
            channel.close()
            socket.close()
            reader.shutdown()
            pcm.fill(0)
            try { task.get(5, java.util.concurrent.TimeUnit.SECONDS) }
            finally {
                reader.shutdownNow()
                events.forEach { event ->
                    when (event) {
                        is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.LiveVoiceFrame -> event.pcm.fill(0)
                        is com.edenpractical.comms.bluetooth.DebugBluetoothApprovedTextChannel.Event.VoiceReceived -> event.pcm.fill(0)
                        else -> Unit
                    }
                }
                events.clear()
            }
        }
        check(!channel.beginLiveVoice())
        check(!channel.offerVoiceClip(ByteArray(com.edenpractical.comms.protocol.DebugLanVoiceWireCodec.PCM_BYTES)))
    }

    @Test fun seedIdentity() {
        val context = guardedContext()
        val marker = File(context.noBackupFilesDir, "eden-qa-identity-fingerprint")
        check(!marker.exists())
        val store = AndroidKeystoreIdentity()
        check(store.existing() == null) { "Expected fresh disposable identity" }
        // Explicit test consent only, not proof of the production consent UI.
        val identity = store.createWithConsent()
        proveSigning(identity)
        marker.writeBytes(identity.publicFingerprint())
        check(marker.length() == 32L)
    }

    @Test fun verifyIdentity() {
        val context = guardedContext()
        val marker = File(context.noBackupFilesDir, "eden-qa-identity-fingerprint")
        check(marker.isFile && marker.length() == 32L)
        val identity = checkNotNull(AndroidKeystoreIdentity().existing()) {
            "Identity missing after transition"
        }
        check(identity.publicFingerprint().contentEquals(marker.readBytes())) {
            "Identity changed after transition"
        }
        proveSigning(identity)
    }
}
