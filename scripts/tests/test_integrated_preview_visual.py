"""Integrated Preview: one real APK, current navigation and safe emulator evidence."""
from pathlib import Path
import unittest
import importlib.util
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[2]
APP = ROOT / "app/src/main/java/com/edenpractical/comms/MainActivity.kt"
DRIVER = ROOT / "scripts/emulator_visual_qa.py"
WORKFLOW = ROOT / ".github/workflows/offline-preview-apk.yml"
OLD_MANUAL = ROOT / ".github/workflows/m4-ui07-manual-emulator.yml"
GUIDE = ROOT / "docs/TEST_BUILD_QUICKSTART.md"
FLAGS = ROOT / "app/src/main/java/com/edenpractical/comms/model/ReleaseCapabilities.kt"


class IntegratedPreviewVisual(unittest.TestCase):
    def test_one_preview_artifact_is_same_apk_installed_in_emulator(self):
        w = WORKFLOW.read_text()
        self.assertIn("build-preview:", w)
        self.assertIn("integrated-visual:", w)
        self.assertIn("- 'scripts/emulator_visual_qa.py'", w)
        self.assertIn("needs: build-preview", w)
        self.assertIn("actions/download-artifact@v4", w)
        self.assertIn("pattern: eden-comms-offline-preview-*-", w)
        self.assertIn("merge-multiple: true", w)
        self.assertIn("eden-comms-preview-*.apk", w)
        self.assertIn("scripts/emulator_visual_qa.py --apk", w)
        self.assertIn('script: python3 scripts/emulator_visual_qa.py --apk "$(find visual-preview', w)
        self.assertNotIn('script: |\\n            apk="$(find visual-preview', w)
        self.assertIn("--package com.edenpractical.comms.preview", w)
        self.assertIn("reactivecircus/android-emulator-runner@v2", w)
        self.assertIn("qa-results/integrated-preview/summary.json", w)
        self.assertIn("qa-results/integrated-preview/*.png", w)
        self.assertIn("refs/heads/main", w)
        self.assertNotIn("${{ secrets.", w)
        self.assertNotIn("pull_request_target", w)
        self.assertNotIn("app:assembleRelease", w)

    def test_driver_checks_actual_chooser_not_retired_routes(self):
        s = DRIVER.read_text()
        for required in (
            'tap("CONNECT NEARBY")',
            'capture(output, "02-method-chooser"',
            '["Choose a connection"]',
            'tap("Use same Wi-Fi", scroll=True)',
            'report["idle_wifi_modes"]["normal"] = inspect_idle_choice()',
            'tap("Voice / PTT", scroll=True)',
            '"12-voice-connect-chooser"',
            '["Connect. Text or talk. Disconnect."]',
            'tap("Text layout sandbox", scroll=True)',
            'keyboard_visible()',
            '"large-font", "720x1280", 320, "2.0"',
            '["No usable Wi-Fi connection found"]' if False else
                'if find(root, "No usable Wi-Fi connection found")',
            'ro.kernel.qemu',
            'choices=(\n        "com.edenpractical.comms", "com.edenpractical.comms.preview"',
        'ACTIVITY = PACKAGE + "/com.edenpractical.comms.MainActivity"',
        'report["result"] = "FAILED"',
        'report["failure_type"] = type(exc).__name__',
        'png_evidence(png)',
        'report["screens"]',
        ):
            self.assertIn(required, s, required)
        # applicationIdSuffix changes the APK identity, not Kotlin class name.
        # The original .MainActivity shortcut points to a non-existent
        # com.edenpractical.comms.preview.MainActivity at runtime.
        self.assertEqual(
            s.count('ACTIVITY = PACKAGE + "/com.edenpractical.comms.MainActivity"'),
            2,
        )
        self.assertNotIn('ACTIVITY = PACKAGE + "/.MainActivity"', s)
        gradle = (ROOT / "app/build.gradle.kts").read_text()
        manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text()
        self.assertIn('namespace = "com.edenpractical.comms"', gradle)
        self.assertIn('applicationIdSuffix = ".preview"', gradle)
        self.assertIn('android:name=".MainActivity"', manifest)
        self.assertNotIn('["COMING SOON"]', s)
        for forbidden in (
            'tap("Show a code")', 'tap("Scan a code")',
            'tap("Approve this debug test")', 'adb("connect"',
            'adb("tcpip"', 'sendDebugText(', 'approveForTest(',
        ):
            self.assertNotIn(forbidden, s, forbidden)

    def test_chooser_guidance_captures_all_methods_without_tapping(self):
        from unittest.mock import patch
        spec = importlib.util.spec_from_file_location("chooser_driver", DRIVER)
        driver = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(driver)
        for layout in ("compact", "large-font"):
            report = {"screens": []}
            with patch.object(driver, "seek") as seek, patch.object(
                driver, "capture", side_effect=lambda folder, name, required:
                {"scene": name, "labels": required}
            ), patch.object(driver, "tap") as tap:
                driver.capture_chooser_guidance(Path("."), report, layout)
            tap.assert_not_called()
            self.assertEqual(6, seek.call_count)
            self.assertEqual(6, len(report["screens"]))
            self.assertEqual(6, len({screen["scene"] for screen in report["screens"]}))
            for label in ("Use same Wi-Fi", "Use Bluetooth", "Use Wi-Fi Direct"):
                self.assertTrue(any(label in screen["labels"] for screen in report["screens"]))
            self.assertTrue(all(call.kwargs.get("scroll") is True for call in seek.call_args_list))
        s = DRIVER.read_text()
        self.assertIn('capture_chooser_guidance(output, report, "compact")', s)
        self.assertIn('capture_chooser_guidance(output, report, "large-font")', s)

    def test_method_card_status_adapts_without_removing_test_only_cue(self):
        app = APP.read_text()
        card = app.split("private fun NearbyMethodCard(", 1)[1].split("private fun PushToTalkScreen(", 1)[0]
        self.assertIn("LocalDensity.current.fontScale", card)
        self.assertIn("fontScale >= 1.3f || maxWidth < 280.dp", card)
        self.assertIn("if (!stackStatus) NearbyMethodStatus(enabled)", card)
        self.assertIn("if (stackStatus) NearbyMethodStatus(enabled)", card)
        self.assertIn('if (enabled) "TEST ONLY" else "UNAVAILABLE"', card)
        self.assertNotIn("method.setupHint", card)
        self.assertIn("avoid guest networks", app)
        self.assertIn("Both devices on the same Wi-Fi", app)
        self.assertIn("enabled = enabled", card)
        self.assertIn("onClick = onAction", card)

    def test_multiline_disclosure_uses_bounded_corner_radius(self):
        source = (APP.parent / "ui/FieldDisclosures.kt").read_text()
        card = source.split("internal fun FieldDisclosureCard(", 1)[1]
        self.assertIn("shape = RoundedCornerShape(6.dp)", card)
        self.assertIn("heightIn(min = 48.dp)", card)
        self.assertIn('stateDescription = if (expanded) "Expanded" else "Collapsed"', card)
        self.assertIn("onClick = { expanded = !expanded }", card)
        self.assertIn("Text(fullText,", card)

    def test_appearance_matrix_uses_public_controls(self):
        s = DRIVER.read_text()
        for token in ('("EPS Signature", "eps"), ("Field Green", "field")',
                      "for dark in (True, False)", "set_dark_appearance(dark)",
                      "capture_appearance_matrix(output, report)",
                      "13-settings-", "14-home-", "15-chooser-",
                      "16-settings-large-font", "17-privacy-large-font",
                      'seek("Conversation privacy", scroll=True)'):
            self.assertIn(token, s)
        self.assertNotIn("run-as", s)

    def test_visible_appearance_toggle_is_not_scrolled_away(self):
        from unittest.mock import patch
        spec = importlib.util.spec_from_file_location("appearance_driver", DRIVER)
        driver = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(driver)
        root = ET.fromstring('<hierarchy><node content-desc="Dark appearance" checkable="true" checked="true" bounds="[10,10][60,60]"/></hierarchy>')
        with patch.object(driver, "seek"), patch.object(driver, "dump_ui", return_value=root), patch.object(driver, "swipe_up") as swipe, patch.object(driver, "adb") as adb:
            driver.set_dark_appearance(True)
            swipe.assert_not_called()
            adb.assert_not_called()

    def test_appearance_switch_accepts_compose_semantics_not_widget_class(self):
        spec = importlib.util.spec_from_file_location("visual_driver", DRIVER)
        driver = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(driver)
        root = ET.fromstring('<hierarchy><node class="android.view.View" content-desc="Dark appearance" checkable="true" checked="false" bounds="[10,10][60,60]"/><node class="android.widget.Switch" content-desc="Unrelated" checkable="true" checked="true" bounds="[10,70][60,120]"/></hierarchy>')
        self.assertEqual("false", driver.appearance_switch(root).attrib["checked"])
        nested = ET.fromstring('<hierarchy><node class="android.view.View" checkable="true" checked="true" clickable="true" bounds="[55,254][1025,376]"><node content-desc="Dark appearance" checkable="false" bounds="[55,320][1025,376]"/></node></hierarchy>')
        self.assertEqual("true", driver.appearance_switch(nested).attrib["checked"])
        with self.assertRaises(AssertionError):
            driver.appearance_switch(ET.fromstring('<hierarchy><node text="Dark appearance" checkable="false" bounds="[10,10][60,60]"/></hierarchy>'))

    def test_all_three_real_connection_routes_are_used_without_test_fakes(self):
        s = APP.read_text()
        for required in (
            '"home" -> HomeScreen(',
            'onConnect = { navigate("connect") }',
            '"connect" -> NearbyScreen(',
            'onLocalWifi = { navigate("pairing-test") }',
            'onBluetooth = { launchDebugMethod(ConnectionMethod.BLUETOOTH) }',
            'onWifiDirect = { launchDebugMethod(ConnectionMethod.WIFI_DIRECT) }',
            'actionLabel = "Use same Wi-Fi"',
            'actionLabel = "Use Bluetooth"',
            'actionLabel = "Use Wi-Fi Direct"',
            'ConnectionStatus("Not connected"',
        ):
            self.assertIn(required, s, required)
        for key in ("CAN_CONNECT", "CAN_SEND_MESSAGES", "CAN_TRANSMIT_VOICE"):
            self.assertIn("const val " + key + " = false", FLAGS.read_text())
        self.assertNotIn("\n  push:", OLD_MANUAL.read_text())  # Preserve the manual-only workflow.

    def test_included_install_guide_has_current_connect_communicate_disconnect(self):
        g = GUIDE.read_text()
        for required in (
            "Home → CONNECT NEARBY",
            "Use same Wi-Fi",
            "Use Bluetooth",
            "Use Wi-Fi Direct",
            "independently approve",
            "real connected conversation",
            "DISCONNECT THIS TEST SESSION",
            "cannot prove",
            "actual debug-only encrypted text/ACK",
        ):
            self.assertIn(required, g, required)
        self.assertNotIn("The Bluetooth diagnostic still CLOSES", WORKFLOW.read_text())


if __name__ == "__main__":
    unittest.main()
