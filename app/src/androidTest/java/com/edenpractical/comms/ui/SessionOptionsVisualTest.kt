package com.edenpractical.comms.ui

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.os.Build
import android.view.WindowManager
import android.view.accessibility.AccessibilityNodeInfo
import android.accessibilityservice.AccessibilityServiceInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.core.view.WindowCompat
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.edenpractical.comms.appearance.NearbyAppearance
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.edenpractical.comms.MainActivity
import java.io.File
import org.junit.Test

/** Synthetic presentation only: no peer, transport, microphone or real consent. */
class SessionOptionsVisualTest {
    @Test fun renderAndToggleOptions() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val args = InstrumentationRegistry.getArguments()
        check(context.packageName == "com.edenpractical.comms.preview")
        check(context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
        check(Build.FINGERPRINT.contains("generic", true) ||
            Build.FINGERPRINT.contains("sdk_gphone", true))
        check(args.getString("edenDisposableQa") == "true")
        val scene = args.getString("edenScene") ?: error("Scene required")
        check(scene in setOf("normal-dark", "compact-light", "large-text-dark", "panel-bluetooth", "panel-p2p", "lan-compact"))
        val panel = scene.startsWith("panel-")
        val lan = scene == "lan-compact"
        val identity = mutableStateOf(1)
        val disconnected = mutableStateOf(false)
        val leaveTalk = java.util.concurrent.atomic.AtomicInteger(0)
        val awake = mutableStateOf(false)
        val alert = mutableStateOf(false)
        val available = mutableStateOf(true)
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as MainActivity
        try {
            instrumentation.runOnMainSync {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                activity.setShowWhenLocked(true)
                activity.setTurnScreenOn(true)
                WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    .isAppearanceLightStatusBars = scene == "compact-light"
                activity.setContent {
                    MaterialTheme(colorScheme = if (scene == "compact-light")
                        lightColorScheme() else darkColorScheme()) {
                        Surface(Modifier.fillMaxSize()) {
                            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp)) {
                                val options: @androidx.compose.runtime.Composable () -> Unit = { SessionConvenienceOptions(
                                    sessionAvailable = available.value,
                                    keepScreenAwake = awake.value,
                                    connectionLossAlert = alert.value,
                                    onKeepScreenAwakeChange = { awake.value = it },
                                    onConnectionLossAlertChange = { alert.value = it },
                                    alertAvailable = true
                                ) }
                                if (panel) {
                                    NearbyAppearance {
                                        if (!disconnected.value) DebugVerifiedConversationPanel(
                                            method = if (scene == "panel-bluetooth") "Bluetooth" else "Wi-Fi Direct",
                                            onDisconnect = { disconnected.value = true },
                                            onLeaveTalk = { leaveTalk.incrementAndGet() },
                                            textContent = { Text("Synthetic text fixture") },
                                            talkContent = { Text("Synthetic talk fixture") },
                                            privacyContent = { Text("Synthetic privacy fixture") },
                                            qaContent = { Text("Synthetic QA fixture") },
                                            sessionOptionsContent = options
                                        ) else Text("Synthetic session ended")
                                    }
                                } else if (lan) {
                                    NearbyAppearance {
                                        Text("Synthetic LAN conversation fixture")
                                        LanSessionOptionsDisclosure(sessionIdentity = identity.value, content = options)
                                    }
                                } else options()
                            }
                        }
                    }
                }
            }
            val automation = instrumentation.uiAutomation
            val serviceInfo = automation.serviceInfo
            serviceInfo.flags = serviceInfo.flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            automation.serviceInfo = serviceInfo
            fun fixtureRoots(): List<AccessibilityNodeInfo> =
                (listOfNotNull(automation.rootInActiveWindow) + automation.windows.mapNotNull { it.root })
                    .filter { it.packageName?.toString() == context.packageName }
            // Compose exposes the checkable row and its label as separate nodes.
            // Match the exact label inside that row, never an unrelated sibling.
            fun containsLabel(node: AccessibilityNodeInfo?, title: String): Boolean {
                if (node == null) return false
                if (node.text?.toString() == title ||
                    node.contentDescription?.toString() == title) return true
                return (0 until node.childCount).any { containsLabel(node.getChild(it), title) }
            }
            fun find(node: AccessibilityNodeInfo?, title: String): AccessibilityNodeInfo? {
                if (node == null) return null
                if (node.isCheckable && containsLabel(node, title)) return node
                for (i in 0 until node.childCount) {
                    val result = find(node.getChild(i), title)
                    if (result != null) return result
                }
                return null
            }
            fun describe(node: AccessibilityNodeInfo?, depth: Int = 0): String {
                if (node == null || depth > 12) return ""
                // Fixture-only hierarchy; never inspect an actual conversation.
                val line = " ".repeat(depth) + node.className +
                    " checkable=" + node.isCheckable + " enabled=" + node.isEnabled +
                    " text=" + node.text + " description=" + node.contentDescription
                return (listOf(line) + (0 until node.childCount).map {
                    describe(node.getChild(it), depth + 1)
                }).joinToString("\n")
            }
            fun capture(suffix: String) {
                instrumentation.waitForIdleSync()
                Thread.sleep(500)
                val bitmap = checkNotNull(automation.takeScreenshot())
                val output = File(context.filesDir, "session-options-" + scene + "-" + suffix + ".png")
                output.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                bitmap.recycle()
            }
            fun scrollContainer(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
                if (node == null) return null
                if (node.isScrollable && node.className?.toString() == "android.widget.ScrollView") return node
                for (i in 0 until node.childCount) {
                    scrollContainer(node.getChild(i))?.let { return it }
                }
                return null
            }
            fun scrollFixture(forward: Boolean): Boolean {
                val action = if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                    else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
                return fixtureRoots().any { scrollContainer(it)?.performAction(action) == true }
            }
            fun revealAfterMiss(attempt: Int) {
                // Search both directions, bounded; never bypass the actual UI.
                if ((panel || lan) && attempt >= 5 && attempt % 5 == 0) {
                    scrollFixture((attempt / 25) % 2 == 0)
                }
            }
            fun option(title: String, expected: Boolean? = null, enabled: Boolean? = null): AccessibilityNodeInfo {
                repeat(100) { attempt ->
                    instrumentation.waitForIdleSync()
                    fixtureRoots().forEach { root ->
                        val found = find(root, title)
                        if (found != null && (expected == null || found.isChecked == expected) &&
                            (enabled == null || found.isEnabled == enabled)) return found
                    }
                    revealAfterMiss(attempt)
                    Thread.sleep(100)
                }
                capture("failure")
                val roots = fixtureRoots()
                error("Expected accessible switch state: " + title + "; checked=" + expected + "; enabled=" + enabled +
                    "; fixture roots=" + roots.size + "; windows=" + automation.windows.size +
                    "\n" + roots.joinToString("\n") { describe(it) }.take(3000))
            }
            fun actionable(node: AccessibilityNodeInfo?, title: String): AccessibilityNodeInfo? {
                if (node == null) return null
                if (node.isClickable && containsLabel(node, title)) return node
                for (i in 0 until node.childCount) {
                    actionable(node.getChild(i), title)?.let { return it }
                }
                return null
            }
            fun awaitLabel(title: String) {
                repeat(100) { attempt ->
                    instrumentation.waitForIdleSync()
                    if (fixtureRoots().any { actionable(it, title) != null }) return
                    revealAfterMiss(attempt)
                    Thread.sleep(100)
                }
                capture("failure")
                error("Missing disclosure label: " + title)
            }
            fun clickLabel(title: String) {
                repeat(100) { attempt ->
                    instrumentation.waitForIdleSync()
                    for (root in fixtureRoots()) {
                        val target = actionable(root, title)
                        if (target != null && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                    }
                    revealAfterMiss(attempt)
                    Thread.sleep(100)
                }
                capture("failure")
                error("Missing actionable fixture label: " + title)
            }
            if (panel) {
                check(fixtureRoots().none { find(it, "Keep screen awake") != null })
                clickLabel("SHOW SESSION OPTIONS")
            }
            if (lan) {
                awaitLabel("Show session options")
                check(fixtureRoots().none { find(it, "Keep screen awake") != null })
                clickLabel("Show session options")
            }
            val wake = option("Keep screen awake", false, true)
            val loss = option("Connection-loss alert", false, true)
            check(wake.isEnabled && !wake.isChecked)
            check(loss.isEnabled && !loss.isChecked)
            capture("default")
            check(option("Keep screen awake", false, true).performAction(AccessibilityNodeInfo.ACTION_CLICK))
            check(option("Keep screen awake", true).isChecked)
            check(option("Connection-loss alert").performAction(AccessibilityNodeInfo.ACTION_CLICK))
            check(option("Connection-loss alert", true).isChecked)
            capture("enabled")
            instrumentation.runOnMainSync { available.value = false }
            val disabledWake = option("Keep screen awake", false, false)
            val disabledLoss = option("Connection-loss alert", false, false)
            check(!disabledWake.isEnabled && !disabledWake.isChecked)
            check(!disabledLoss.isEnabled && !disabledLoss.isChecked)
            capture("unavailable")
            if (lan) {
                clickLabel("Hide session options")
                awaitLabel("Show session options")
                check(fixtureRoots().none { find(it, "Keep screen awake") != null })
                clickLabel("Show session options")
                option("Keep screen awake", false, false)
                instrumentation.runOnMainSync {
                    identity.value += 1
                    awake.value = false
                    alert.value = false
                    available.value = true
                }
                awaitLabel("Show session options")
                check(fixtureRoots().none { find(it, "Keep screen awake") != null })
                clickLabel("Show session options")
                option("Keep screen awake", false, true)
                option("Connection-loss alert", false, true)
            }
            if (panel) {
                clickLabel("HIDE SESSION OPTIONS")
                clickLabel("TALK")
                clickLabel("TEXT")
                check(leaveTalk.get() > 0)
                clickLabel("DISCONNECT THIS TEST SESSION")
                instrumentation.waitForIdleSync()
                check(disconnected.value)
            }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
