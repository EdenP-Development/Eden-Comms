package com.edenpractical.comms.wifidirect

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.edenpractical.comms.pairing.DebugTextDraftPolicy
import com.edenpractical.comms.pairing.PairingTestUiCopy
import com.edenpractical.comms.ui.DebugNearbyTextUiCopy
import com.edenpractical.comms.ui.ConversationBubble
import com.edenpractical.comms.appearance.actionFill
import com.edenpractical.comms.appearance.actionContent
import androidx.compose.material3.ButtonDefaults
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** In-memory view of actual verified encrypted TEXT_WRITTEN, RECEIVED and peer ACK events. */
internal data class DebugWifiDirectChatLine(
    val outgoing: Boolean,
    val id: Long,
    val text: String,
    val acknowledged: Boolean = false
)

/**
 * Text presentation only. Parent renders this AFTER real QR, pinned TLS and
 * both human confirmations. No local button grants trust or authorizes I/O.
 * The timeline is scroll-bounded and never persists its own transcript.
 */
@Composable
internal fun DebugWifiDirectTextPanel(
    lines: List<DebugWifiDirectChatLine>,
    draft: String,
    onDraft: (String) -> Unit,
    onSend: () -> Unit,
    sendFeedback: String = ""
) {
    val density = LocalDensity.current
    val keyboardVisible = WindowInsets.ime.getBottom(density) > 0
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var followNewest by remember { mutableStateOf(true) }
    var autoScrolling by remember { mutableStateOf(false) }

    LaunchedEffect(scroll) {
        snapshotFlow { Triple(scroll.value, scroll.maxValue, scroll.isScrollInProgress) }
            .collect { (position, maximum, moving) ->
                if (moving && !autoScrolling) followNewest = maximum - position <= 64
            }
    }
    // A new observation may append after the 24-message rolling cap, so
    // watch the final ID/direction rather than just the number of lines.
    // Never steal a user's reading position while they have scrolled back.
    LaunchedEffect(lines.lastOrNull()?.id, lines.lastOrNull()?.outgoing, keyboardVisible) {
        if (lines.isNotEmpty() && followNewest) {
            withFrameNanos { }
            autoScrolling = true
            try {
                scroll.animateScrollTo(scroll.maxValue)
            } finally {
                autoScrolling = false
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(
            "WI-FI DIRECT TEXT • DEBUG",
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            "Wi-Fi Direct uses a temporary local group, without a router. Other app returned ACK means an app response, not human read receipts. Not for private or emergency use.",
            style = MaterialTheme.typography.bodySmall
        )
        if (lines.isEmpty()) {
            Text("Connected. Send a harmless short test message.")
        } else {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(max = if (keyboardVisible) 140.dp else 300.dp)
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lines.forEach { line ->
                    ConversationBubble(
                        outgoing = line.outgoing,
                        message = line.text,
                        observation = DebugNearbyTextUiCopy.lineStatus(line.outgoing, line.acknowledged)
                    )
                }
            }
            if (!followNewest) {
                OutlinedButton(
                    onClick = {
                        followNewest = true
                        scope.launch {
                            autoScrolling = true
                            try { scroll.animateScrollTo(scroll.maxValue) }
                            finally { autoScrolling = false }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("JUMP TO LATEST") }
            }
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = PairingTestUiCopy.useStackedActions(maxWidth.value, density.fontScale)
            val composer: @Composable (Modifier) -> Unit = { modifier ->
                OutlinedTextField(
                    value = draft,
                    onValueChange = { candidate ->
                        // Code points, not UTF-16 units: emoji count as one.
                        // Reject invalid paste instead of silently truncating text.
                        if (DebugNearbyTextUiCopy.acceptsDraft(candidate)) onDraft(candidate)
                    },
                    label = { Text("Wi-Fi Direct test message") },
                    placeholder = { Text("Write a harmless test message…") },
                    supportingText = {
                        Text("${DebugTextDraftPolicy.codePoints(draft)}/${DebugNearbyTextUiCopy.MAX_CODE_POINTS} code points • test only")
                    },
                    modifier = modifier,
                    minLines = 1,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (DebugNearbyTextUiCopy.canSubmit(draft)) onSend()
                    })
                )
            }
            val send: @Composable (Modifier) -> Unit = { modifier ->
                Button(
                    onClick = onSend,
                    enabled = DebugNearbyTextUiCopy.canSubmit(draft),
                    colors = ButtonDefaults.buttonColors(containerColor = actionFill(), contentColor = actionContent()),
                    modifier = modifier.heightIn(min = 52.dp)
                ) { Text("SEND TEST MESSAGE", modifier = Modifier.widthIn(max = 96.dp)) }
            }
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    composer(Modifier.fillMaxWidth())
                    send(Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    composer(Modifier.weight(1f))
                    send(Modifier)
                }
            }
        }
        if (sendFeedback.isNotEmpty()) {
            Text(
                sendFeedback,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelSmall
            )
        }
        Text(
            "Queued is not written. Written is not delivered. A peer-app ACK is not a read receipt.",
            style = MaterialTheme.typography.labelSmall
        )
    }
}
