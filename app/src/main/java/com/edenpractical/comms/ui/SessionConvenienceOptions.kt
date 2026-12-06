package com.edenpractical.comms.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * Presentation only. The owning verified session supplies authoritative state
 * and validates every change. No local saved state, hardware effects, permissions
 * or implicit authorization. Not mounted in a live conversation yet.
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
        Text("Session options", style = MaterialTheme.typography.titleMedium)
        Text(
            "Optional settings for this phone and conversation only.",
            style = MaterialTheme.typography.bodySmall
        )
        SessionOptionRow(
            title = "Keep screen awake",
            description = "Prevent automatic screen timeout while this conversation is visible. Uses more battery.",
            checked = sessionAvailable && keepScreenAwake,
            enabled = sessionAvailable,
            onChange = onKeepScreenAwakeChange
        )
        if (alertAvailable) SessionOptionRow(
            title = "Connection-loss alert",
            description = "Play a local tone if this connection unexpectedly ends. Sound settings may affect audibility.",
            checked = sessionAvailable && connectionLossAlert,
            enabled = sessionAvailable,
            onChange = onConnectionLossAlertChange
        )
        Text(
            if (sessionAvailable) "Both options reset when the session ends."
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
        modifier = Modifier.fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch,
                onValueChange = onChange)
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
