"""Source contracts for session convenience; not a substitute for Android device QA."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
MAIN = ROOT / "app/src/main/java/com/edenpractical/comms"
DEBUG = ROOT / "app/src/debug/java/com/edenpractical/comms"
OWNERS = (
    DEBUG / "bluetooth/DebugBluetoothDiscoveryActivity.kt",
    DEBUG / "wifidirect/DebugWifiDirectDiscoveryActivity.kt",
    DEBUG / "wifidirect/DebugWifiDirectGroupHostActivity.kt",
)


class CrossTransportConvenience(unittest.TestCase):
    def test_lan_callbacks_capture_rendered_token(self):
        source = (MAIN / "pairing/LocalPairingTestScreen.kt").read_text()
        self.assertIn("val renderedToken = convenienceToken", source)
        self.assertEqual(source.count("val token = renderedToken"), 2)

    def test_nearby_callbacks_capture_and_validate_rendered_token(self):
        for path in OWNERS:
            with self.subTest(owner=path.name):
                source = path.read_text()
                self.assertIn("val renderedToken = convenienceToken", source)
                self.assertIn("changeConversationWake(renderedToken, it)", source)
                self.assertIn("changeLossAlert(renderedToken, it)", source)
                self.assertEqual(source.count("val token = renderedToken ?: return") +
                                 source.count("val current = renderedToken ?: return"), 2)
                self.assertEqual(source.count("if (convenienceToken !== token) return") +
                                 source.count("if (convenienceToken !== current) return"), 2)

    def test_nearby_defaults_and_lifecycle_cleanup(self):
        for path in OWNERS:
            with self.subTest(owner=path.name):
                source = path.read_text()
                self.assertIn("var conversationAwake by mutableStateOf(false)", source)
                self.assertIn("var lossAlertEnabled by mutableStateOf(false)", source)
                reset = source.split("private fun resetConvenience() {", 1)[1].split("\n    }", 1)[0]
                for expected in ("lossTone.stop()", "convenienceToken = null",
                                 "conversationAwake = false", "lossAlertEnabled = false",
                                 "window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)"):
                    self.assertIn(expected, reset)
                self.assertIn("override fun onPause() {\n        lossTone.stop()", source)
                self.assertIn("override fun onDestroy() {\n        resetConvenience()", source)
                self.assertEqual(source.count("convenience.beginVerifiedSession()"), 1)

    def test_radio_loss_is_typed_not_inferred_from_display_text(self):
        join = (DEBUG / "wifidirect/DebugWifiDirectTargetLinkController.kt").read_text()
        host = OWNERS[2].read_text()
        self.assertIn("reason == DebugWifiDirectTargetLinkGate.End.RADIO_LOST", join)
        self.assertIn("reason == DebugWifiDirectTargetLinkGate.End.CHANNEL_LOST", join)
        self.assertIn("why == DebugWifiDirectGroupHostGate.End.RADIO_LOST", host)
        self.assertIn("why == DebugWifiDirectGroupHostGate.End.CHANNEL_LOST", host)
        self.assertIn("queueTerminalAlert(SessionConveniencePolicy.End.UNEXPECTED_LINK_LOSS)", host)
