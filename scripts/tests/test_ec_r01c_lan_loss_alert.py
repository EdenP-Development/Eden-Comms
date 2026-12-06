"""Source contracts only; actual sound and Android scheduling require device QA."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
MAIN = ROOT / "app/src/main/java/com/edenpractical/comms"


class LanLossAlertContract(unittest.TestCase):
    def test_alert_is_admitted_and_consumed_after_teardown(self):
        screen = (MAIN / "pairing/LocalPairingTestScreen.kt").read_text()
        ended = screen.split("LanDemoSession.Phase.ENDED -> {", 1)[1].split(
            "LanDemoSession.Phase.FAILED -> {", 1)[0]
        ordered = ["DebugSessionEventAdmission.canAcceptTerminal(", "return@post",
                   'stage == "demo" && alertToken != null',
                   "convenience.end(alertToken, LanConvenienceEndReason.classify(event.endCode))",
                   "stopTest()", "Lifecycle.State.RESUMED",
                   "convenience.consumeLossAlert(alertToken)", "lossTone.play()",
                   "convenience.cancelLossAlert(alertToken)"]
        positions = [ended.index(part) for part in ordered]
        self.assertEqual(positions, sorted(positions))
        self.assertEqual(screen.count("lossTone.play()"), 1)

    def test_alert_resets_and_stops_on_lifecycle_exit(self):
        screen = (MAIN / "pairing/LocalPairingTestScreen.kt").read_text()
        reset = screen.split("fun resetConvenience() {", 1)[1].split("\n    }", 1)[0]
        self.assertIn("lossTone.stop()", reset)
        self.assertIn("lossAlertEnabled = false", reset)
        self.assertIn("Lifecycle.Event.ON_PAUSE) lossTone.stop()", screen)
        self.assertIn("removeObserver(observer)\n            resetConvenience()", screen)
        self.assertIn("convenience.set(token, SessionConveniencePolicy.Option.CONNECTION_LOSS_ALERT, value)", screen)

    def test_sound_is_bounded_and_respects_system_settings(self):
        tone = (MAIN / "pairing/LocalConnectionLossTone.kt").read_text()
        for fragment in ("RINGER_MODE_NORMAL", "getStreamVolume(AudioManager.STREAM_NOTIFICATION)",
                         "INTERRUPTION_FILTER_ALL", "TONE_PROP_BEEP2, 300",
                         "handler.postDelayed(release, 400)", "handler.removeCallbacks(release)",
                         "old?.stopTone()", "old?.release()"):
            self.assertIn(fragment, tone)
        for forbidden in ("AudioRecord", "setStreamVolume(", "setRingerMode(", "setCommunicationDevice("):
            self.assertNotIn(forbidden, tone)
