"""Disposable preview-only emulator UI qualification. No real sessions or audio."""
from pathlib import Path
import re
import subprocess

PACKAGE = "com.edenpractical.comms.preview"
TEST = PACKAGE + ".test"
RUNNER = TEST + "/androidx.test.runner.AndroidJUnitRunner"
OUT = Path("qa-results/session-options")


def adb(*args, binary=False):
    result = subprocess.run(["adb", *args], check=True, capture_output=True, timeout=180)
    return result.stdout if binary else result.stdout.decode("utf-8", errors="replace")


def main():
    fingerprint = adb("shell", "getprop", "ro.build.fingerprint").lower()
    if "generic" not in fingerprint and "sdk_gphone" not in fingerprint:
        raise RuntimeError("Disposable emulator required")
    packages = adb("shell", "pm", "list", "packages").splitlines()
    if any("package:" + p in packages for p in (PACKAGE, TEST, "com.edenpractical.comms")):
        raise RuntimeError("Existing Eden Comms installation forbidden")
    OUT.mkdir(parents=True, exist_ok=True)
    original_scale = adb("shell", "settings", "get", "system", "font_scale").strip()
    try:
        adb("install", "app/build/outputs/apk/debug/app-debug.apk")
        adb("install", "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk")
        if RUNNER not in adb("shell", "pm", "list", "instrumentation"):
            raise RuntimeError("Expected isolated instrumentation runner missing")
        for scene, size, scale in (
            ("normal-dark", "1080x2340", "1.0"),
            ("compact-light", "720x1280", "1.0"),
            ("large-text-dark", "1080x2340", "1.5"),
            ("panel-bluetooth", "1080x2340", "1.0"),
            ("panel-p2p", "720x1280", "1.0"),
            ("lan-compact", "720x1280", "1.0"),
        ):
            adb("shell", "wm", "size", size)
            adb("shell", "wm", "density", "320")
            adb("shell", "settings", "put", "system", "font_scale", scale)
            adb("shell", "am", "force-stop", PACKAGE)
            result = adb("shell", "am", "instrument", "-w", "-r",
                         "-e", "class", "com.edenpractical.comms.ui.SessionOptionsVisualTest",
                         "-e", "edenDisposableQa", "true", "-e", "edenScene", scene, RUNNER)
            if not re.search(r"OK \(1 test\)", result) or "FAILURES!!!" in result:
                # Only this guarded synthetic fixture is executed. Keep its test
                # exception and stack frames, not general device logs.
                diagnostic = [line for line in result.splitlines()
                              if line.startswith(("INSTRUMENTATION_STATUS: stack=",
                                                  "INSTRUMENTATION_STATUS: Error=",
                                                  "INSTRUMENTATION_STATUS_CODE:",
                                                  "INSTRUMENTATION_CODE:",
                                                  "INSTRUMENTATION_RESULT: shortMsg="))
                              or line.lstrip().startswith(("java.lang.", "at com.edenpractical.",
                                                           "Caused by:", "FAILURES!!!", "Tests run:"))
                              or "checkable=" in line]
                print("\n".join(diagnostic)[:4000], flush=True)
                # Preserve available fixture screenshots without marking the scene passed.
                for state in ("default", "enabled", "unavailable", "failure"):
                    name = f"session-options-{scene}-{state}.png"
                    try:
                        png = adb("exec-out", "run-as", PACKAGE, "cat", "files/" + name, binary=True)
                        if png.startswith(b"\x89PNG\r\n\x1a\n"):
                            (OUT / name).write_bytes(png)
                    except subprocess.CalledProcessError:
                        pass
                raise RuntimeError("Session options instrumentation failed: " + scene)
            for state in ("default", "enabled", "unavailable"):
                name = f"session-options-{scene}-{state}.png"
                png = adb("exec-out", "run-as", PACKAGE, "cat", "files/" + name, binary=True)
                if not png.startswith(b"\x89PNG\r\n\x1a\n"):
                    raise RuntimeError("Invalid screenshot: " + name)
                (OUT / name).write_bytes(png)
            print("PASS:", scene)
    finally:
        adb("shell", "wm", "size", "reset")
        adb("shell", "wm", "density", "reset")
        if original_scale == "null":
            adb("shell", "settings", "delete", "system", "font_scale")
        else:
            adb("shell", "settings", "put", "system", "font_scale", original_scale)
        for p in (TEST, PACKAGE):
            subprocess.run(["adb", "uninstall", p], capture_output=True, timeout=60)


if __name__ == "__main__":
    main()
