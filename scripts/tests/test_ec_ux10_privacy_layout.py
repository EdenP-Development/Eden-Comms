"""LAN privacy layout source contracts; device and storage verification remain separate."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
PANEL = ROOT / "app/src/main/java/com/edenpractical/comms/pairing/DebugConversationPanel.kt"


class EcUx10PrivacyLayout(unittest.TestCase):
    def test_both_privacy_selectors_share_adaptive_layout(self):
        source = PANEL.read_text()
        self.assertEqual(source.count("PrivacyChoiceLayout("), 3)
        self.assertEqual(source.count("modifier = choiceModifier.heightIn(min = 48.dp)"), 2)
        layout = source.split("private fun PrivacyChoiceLayout(", 1)[1]
        for phrase in ("PairingTestUiCopy.useStackedActions(", "LocalDensity.current.fontScale",
                       "choice(Modifier.fillMaxWidth())", "Column(Modifier.weight(1f))",
                       "choice(Modifier)"):
            self.assertIn(phrase, layout)

    def test_existing_local_privacy_boundaries_and_confirmation_retained(self):
        source = PANEL.read_text()
        for phrase in (
            "if (!hidden && showLocalPrivacy)", "Local display timer, not remote deletion",
            "Optional • encrypted local history • future messages only",
            "onDisappearAfterChange(choice.durationMs)",
            "onHistoryDurationChange(choice.durationMs)",
            "if (showHistoryEntries) onHistoryRead()",
            "onClick = { confirmHistoryErase = true }",
            "contentColor = MaterialTheme.colorScheme.error",
            "if (!hidden && showLocalPrivacy && confirmHistoryErase)",
            "This will not erase the other phone", "onHistoryErase()",
        ):
            self.assertIn(phrase, source)


if __name__ == "__main__":
    unittest.main()
