package com.edenpractical.comms.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

/**
 * Presentation only. The owning verified session supplies authoritative state
 * and validates every change. No local saved state, hardware effects, permissions
 * or implicit authorization. Used by verified foreground conversation owners.
 */
@Composable
internal fun SessionConvenienceOptions(
    sessionAvailable: Boolean,
    keepScreenAwake: Boolean,
    connectionLossAlert: Boolean,
    onKeepScreenAwakeChange: (Boolean) -> Unit,
    onConnectionLossAlertChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    alertAvailable: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Session options", modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium)
        Text(
            "Settings apply to this phone and this conversation only.",
            style = MaterialTheme.typography.bodySmall
        )
        SessionOptionRow(
            title = "Keep screen awake",
            description = "Keep the display on while this conversation is open. Uses more battery.",
            checked = sessionAvailable && keepScreenAwake,
            enabled = sessionAvailable,
            onChange = onKeepScreenAwakeChange
        )
        if (alertAvailable) SessionOptionRow(
            title = "Connection-loss alert",
            description = "Play a short tone if the active connection unexpectedly ends. Silent, vibrate and Do Not Disturb modes suppress the tone.",
            checked = sessionAvailable && connectionLossAlert,
            enabled = sessionAvailable,
            onChange = onConnectionLossAlertChange
        )
        Text(
            if (sessionAvailable) "Settings reset to off when the session ends."
            else "Connect and verify both phones to enable session options.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SessionOptionRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch,
                onValueChange = onChange)
            .semantics { contentDescription = title }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** LAN disclosure only. Owner controls session identity and every capability change. */
@Composable
internal fun LanSessionOptionsDisclosure(
    sessionIdentity: Any,
    content: @Composable () -> Unit
) {
    var expanded by remember(sessionIdentity) { mutableStateOf(false) }
    OutlinedButton(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
    ) {
        Text(if (expanded) "Hide session options" else "Show session options")
    }
    if (expanded) content()
}
