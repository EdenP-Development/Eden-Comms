package com.edenpractical.comms.wifidirect

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.foundation.shape.CutCornerShape
import com.edenpractical.comms.ui.FieldHelp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Debug-only Wi-Fi Direct readiness check and explicit permission prompt.
 * No WifiP2pManager initialize/discover/connect, peers, QR, sockets or data.
 */
class DebugWifiDirectPreflightActivity : ComponentActivity() {
    private val permissionGate = DebugWifiDirectPermissionAttemptGate()
    private var foreground = false
    private var report by mutableStateOf<DebugWifiDirectReadinessPolicy.Report?>(null)
    private var requestOutstanding by mutableStateOf(false)
    private var permissionOutcome by mutableStateOf("No permission request started.")

    private fun requiredPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.NEARBY_WIFI_DEVICES
        else Manifest.permission.ACCESS_FINE_LOCATION

    private val permissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val result = permissionGate.complete(granted, foreground)
        requestOutstanding = permissionGate.outstanding
        permissionOutcome = when (result) {
            DebugWifiDirectPermissionAttemptGate.Outcome.GRANTED ->
                "Permission granted. No Wi-Fi Direct search or connection started."
            DebugWifiDirectPermissionAttemptGate.Outcome.DENIED ->
                "Permission declined. Nothing was scanned or connected."
            DebugWifiDirectPermissionAttemptGate.Outcome.IGNORED ->
                "Cancelled or stale permission result ignored."
        }
        refresh()
    }

    private fun readWifiEnabled(): Boolean? = try {
        (getSystemService(Context.WIFI_SERVICE) as? WifiManager)?.isWifiEnabled
    } catch (_: SecurityException) { null }
      catch (_: RuntimeException) { null }

    private fun readLocationMode(): Boolean? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            (getSystemService(Context.LOCATION_SERVICE) as? LocationManager)?.isLocationEnabled
        } else {
            // API 26–27 checks global Location Mode; NO position is requested.
            Settings.Secure.getInt(
                contentResolver,
                Settings.Secure.LOCATION_MODE,
                Settings.Secure.LOCATION_MODE_OFF
            ) != Settings.Secure.LOCATION_MODE_OFF
        }
    } catch (_: SecurityException) { null }
      catch (_: RuntimeException) { null }

    private fun refresh() {
        val feature = packageManager.hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)
        val service = getSystemService(Context.WIFI_P2P_SERVICE) is WifiP2pManager
        val granted = ContextCompat.checkSelfPermission(this, requiredPermission()) ==
            PackageManager.PERMISSION_GRANTED
        report = DebugWifiDirectReadinessPolicy.evaluate(
            DebugWifiDirectReadinessPolicy.Observation(
                apiLevel = Build.VERSION.SDK_INT,
                featureAdvertised = feature,
                managerPresent = service,
                wifiEnabled = readWifiEnabled(),
                locationModeEnabled = readLocationMode(),
                permissionGranted = granted
            )
        )
        requestOutstanding = permissionGate.outstanding
    }

    private fun askPermission() {
        val current = report ?: return
        if (!permissionGate.begin(
                foreground = foreground,
                featureAdvertised = current.observation.featureAdvertised,
                managerPresent = current.observation.managerPresent,
                permissionAlreadyGranted = current.observation.permissionGranted
            )
        ) {
            permissionOutcome = "No new request started; recheck this device."
            return
        }
        requestOutstanding = true
        permissionOutcome = "Android permission dialog requested. No scanning is running."
        try {
            permissionRequest.launch(requiredPermission())
        } catch (_: RuntimeException) {
            permissionGate.cancel()
            requestOutstanding = permissionGate.outstanding
            permissionOutcome = "Android permission prompt unavailable. No operation started."
        }
    }

    private fun openSettings(action: String) {
        try {
            startActivity(Intent(action))
        } catch (_: ActivityNotFoundException) {
            permissionOutcome = "Android settings screen unavailable."
        } catch (_: SecurityException) {
            permissionOutcome = "Android blocked opening settings."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if ((applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
            finish()
            return
        }
        refresh()
        setContent {
            com.edenpractical.comms.appearance.NearbyAppearance {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        com.edenpractical.comms.ui.FieldHeaderRule()
                        Text("Wi-Fi Direct",
                            style = MaterialTheme.typography.titleLarge)
                        Text("Connect without a router. Choose Host on one device and Join on the other.")
                        val observation = report?.observation
                        val state = report?.state
                        Text(when (state) {
                            DebugWifiDirectReadinessPolicy.State.NOT_SUPPORTED ->
                                "This device does not report Wi-Fi Direct support."
                            DebugWifiDirectReadinessPolicy.State.SERVICE_MISSING ->
                                "Wi-Fi Direct service unavailable."
                            DebugWifiDirectReadinessPolicy.State.WIFI_UNKNOWN ->
                                "Cannot confirm Wi-Fi radio status."
                            DebugWifiDirectReadinessPolicy.State.WIFI_OFF ->
                                "Turn on Wi-Fi."
                            DebugWifiDirectReadinessPolicy.State.LOCATION_UNKNOWN ->
                                "Cannot confirm Android Location Mode."
                            DebugWifiDirectReadinessPolicy.State.LOCATION_OFF ->
                                "Turn on Android Location Mode to find devices."
                            DebugWifiDirectReadinessPolicy.State.PERMISSION_MISSING ->
                                "Permission needed to find nearby devices."
                            DebugWifiDirectReadinessPolicy.State.PREREQUISITES_OBSERVED ->
                                "Ready for setup — not connected."
                            null -> "Not checked."
                        })
                        if (observation?.permissionGranted != true) {
                            Text(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                                "Android needs Nearby devices permission."
                            else
                                "Android needs precise location permission to find devices. No coordinates are read here.",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(
                            shape = CutCornerShape(7.dp),
                            onClick = { askPermission() },
                            enabled = foreground && report?.permissionRequestAllowed == true &&
                                !requestOutstanding,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) { Text("Allow nearby access") }
                        if (requestOutstanding) {
                            OutlinedButton(
                                shape = CutCornerShape(7.dp),
                                onClick = {
                                    permissionGate.cancel()
                                    permissionOutcome = "Cancelled. A late result is ignored."
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) { Text("Cancel request") }
                        }
                        OutlinedButton(
                            shape = CutCornerShape(7.dp),
                            onClick = { refresh() },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) { Text("Recheck settings") }
                        Button(
                            shape = CutCornerShape(7.dp),
                            onClick = {
                                if (foreground && !requestOutstanding &&
                                    report?.state ==
                                        DebugWifiDirectReadinessPolicy.State.PREREQUISITES_OBSERVED
                                ) {
                                    startActivity(
                                        Intent(this@DebugWifiDirectPreflightActivity,
                                            DebugWifiDirectDiscoveryActivity::class.java)
                                    )
                                }
                            },
                            enabled = foreground && !requestOutstanding &&
                                report?.state ==
                                    DebugWifiDirectReadinessPolicy.State.PREREQUISITES_OBSERVED,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) { Text("Join • Find host device") }
                        Button(
                            shape = CutCornerShape(7.dp),
                            onClick = {
                                if (foreground && !requestOutstanding &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                    report?.state ==
                                        DebugWifiDirectReadinessPolicy.State.PREREQUISITES_OBSERVED
                                ) {
                                    startActivity(
                                        Intent(this@DebugWifiDirectPreflightActivity,
                                            DebugWifiDirectGroupHostActivity::class.java)
                                    )
                                }
                            },
                            enabled = foreground && !requestOutstanding &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                report?.state ==
                                    DebugWifiDirectReadinessPolicy.State.PREREQUISITES_OBSERVED,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) { Text("Host • Start setup") }
                        Text("Both users must verify and approve before communicating. Development test only; avoid sensitive information.", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(
                            shape = CutCornerShape(7.dp),
                            onClick = {
                                if (foreground && !requestOutstanding) {
                                    startActivity(
                                        Intent(this@DebugWifiDirectPreflightActivity,
                                            DebugWifiDirectQrActivity::class.java)
                                    )
                                }
                            },
                            enabled = foreground && !requestOutstanding,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) { Text("Advanced: QR check without radio") }
                        Text("QR identity preparation works without using the Wi-Fi radio. " +
                            "It does NOT identify or select an Android P2P device.")
                        if (observation?.wifiEnabled != true) {
                            OutlinedButton(
                                shape = CutCornerShape(7.dp),
                                onClick = { openSettings(Settings.ACTION_WIFI_SETTINGS) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) { Text("Open Wi-Fi settings") }
                        }
                        if (observation?.locationModeEnabled != true) {
                            OutlinedButton(
                                shape = CutCornerShape(7.dp),
                                onClick = {
                                    openSettings(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) { Text("Open Location settings") }
                        }
                        FieldHelp(
                            "Device setup details",
                            "Android API: ${Build.VERSION.SDK_INT}\n" +
                                "Wi-Fi: ${observation?.wifiEnabled.readable()}\n" +
                                "Location Mode: ${observation?.locationModeEnabled.readable()}\n" +
                                "Permission: ${if (observation?.permissionGranted == true) "Granted" else "Not granted"}\n" +
                                permissionOutcome
                        )
                        FieldHelp("How does verification work?", "Permission and radio setup do not establish trust. Fresh QR verification and both users’ approval are required. Not independently security reviewed; do not rely on this for emergencies.")
                    }
                }
            }
        }
    }

    private fun Boolean?.readable(): String = when (this) {
        true -> "On"
        false -> "Off"
        null -> "Unknown"
    }

    override fun onStart() {
        super.onStart()
        foreground = true
        refresh()
    }
    override fun onResume() {
        super.onResume()
        refresh()
    }
    override fun onStop() {
        foreground = false
        if (permissionGate.outstanding) {
            permissionGate.cancel()
            permissionOutcome = "Left the screen; pending permission request cancelled."
        }
        super.onStop()
    }
}
