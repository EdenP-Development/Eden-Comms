"""Shared PTT presentation regression contracts; physical gesture/AT QA remains separate."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
CONTROL = ROOT / "app/src/main/java/com/edenpractical/comms/pairing/DebugHoldToTalkControl.kt"


class EcUx09PttControl(unittest.TestCase):
    def test_clear_ready_active_and_unavailable_presentation(self):
        source = CONTROL.read_text()
        for phrase in (
            "TALK UNAVAILABLE", "HOLD TO TALK", "RELEASE TO STOP",
            "Up to 3 seconds", "Check the status above",
            'stateDescription = when', 'recording -> "Active"',
            '!enabled -> "Unavailable"', "TextAlign.Center",
            ".heightIn(min = 100.dp)",
        ):
            self.assertIn(phrase, source)

    def test_presentation_does_not_change_gesture_or_accessibility_gate(self):
        source = CONTROL.read_text()
        for phrase in (
            ".pointerInput(enabled)", "if (enabled && currentStart())",
            "tryAwaitRelease()", "if (released) currentRelease() else currentCancel()",
            "if (!finished) currentCancel()", "if (!enabled) disabled()",
            "currentAccessibility()", "role = Role.Button",
        ):
            self.assertIn(phrase, source)
        self.assertNotIn("pointerInput(enabled, recording)", source)
        self.assertNotIn("Manifest.permission.RECORD_AUDIO", source)

    def test_status_and_warning_remain_visible_above_hold_control(self):
        nearby = (ROOT / "app/src/debug/java/com/edenpractical/comms/audio/DebugNearbyVoicePanel.kt").read_text()
        lan = (ROOT / "app/src/main/java/com/edenpractical/comms/pairing/LocalPairingTestScreen.kt").read_text()
        lan = lan.split('Text("WALKIE-TALKIE • DEVELOPMENT TEST"', 1)[1].split('End chat and disconnect', 1)[0]
        for source in (nearby, lan):
            with self.subTest(panel=source[:70]):
                control = source.index("DebugHoldToTalkControl(")
                warning = source.index("Experimental test only. Not for private or emergency conversations.")
                status = source.index("WAITING FOR YOUR TURN • MIC OFF")
                help_panel = source.index('question = "How does hold-to-talk work?"')
                self.assertLess(warning, status)
                self.assertLess(status, control)
                self.assertLess(control, help_panel)
                self.assertIn("MICROPHONE PERMISSION NEEDED", source[:control])
                self.assertIn("liveRegion = LiveRegionMode.Polite", source[:control])
                self.assertIn("ALLOW MICROPHONE FOR THIS TEST", source[:control])
                self.assertIn("onCancel =", source)
                self.assertIn("onAccessibilityClick =", source)
        self.assertIn("Already-transmitted sound cannot be recalled.", lan)
        self.assertIn("Backgrounding or disconnecting stops local audio.", lan)
        self.assertIn("Disconnect immediately stops microphone and playback.", nearby)


if __name__ == "__main__":
    unittest.main()
