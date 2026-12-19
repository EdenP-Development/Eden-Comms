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


if __name__ == "__main__":
    unittest.main()
