# Eden Comms M3b — check a candidate APK against the installed phone, without changing it

**Date:** November 6, 2026  
**Status:** Read-only developer preflight + automated mocked tests. This does **not** mean the persistent internal-test signing key is configured or an Android in-place update has passed.

## EC-I13B — Current candidate and owner execution (2026-12-01 UTC)

Current controlled debug candidate: [10119 receipt](evidence/internal-10119-receipt.json), source 30cee6e81cf8713bf5b1ad15056e0df90b8248a6. Expected original ZIP SHA-256 b518ae84bfcdb0b53947d537440233d6b648318f7db55bfe9d47a04df6b19e17, APK SHA-256 a5a39023728f67beb75153dec41d11657b4da3e63ddeb37fb22b3c0c15b76fe9, package com.edenpractical.comms, versionCode 10119, signer SHA-256 dad2159585f8bc804c47de056bf8a2c2f546ad25893cb64e0448eb0cf8676d06. Exact local ZIP and APK hashes rechecked; SDK tools unavailable in current chat execution environment. No real device queried. Private archive preserved; use the original unmodified file.

On trusted Windows PC, extract only the verified original archive into a dedicated directory. Use PowerShell Get-FileHash -Algorithm SHA256 -LiteralPath with each ZIP/APK path and compare to above. Install official Android SDK Platform Tools and Build Tools via Android Studio SDK Manager if absent. Make adb/aapt/apksigner available on PATH, open a new shell, verify their availability, and use the existing Python preflight below. On Windows invoke python rather than python3 if needed. Compare printed candidate hash, package, signer and version to the pinned receipt in addition to the installed-app comparison. Stop if any mismatch. Do not share adb devices output, serials, paths, private files or pairing material.

Start with one authorized phone at a time. If no app is installed, record fresh-install path separately (not an upgrade pass); if already on 10119 record equal-version / upgrade NOT RUN. Newer installed version or different signer blocks upgrade. Do not uninstall, clear data, root, or bypass signature checks. No installation performed or authorized by this document. With preflight and explicit owner consent, follow the existing safe install-over procedure, then C01–C07 in the [physical matrix](TWO_PHONE_ACCEPTANCE_MATRIX.md). Physical 0/54 and independent review remain open; NO-SHIP.

## Why this matters

The ordinary GitHub debug APK may carry a different disposable signing certificate on every build. **An update that fails signing validation cannot be made safe merely by matching the package name.** Uninstalling to get around the mismatch can discard the Android Keystore identity and app-local settings.

M3b adds `scripts/preflight_device_apk_update.py`, a desktop developer tool that checks the **actual installed app** against a proposed new APK before trying an update. It reads the signed public base APK using the normal Android Debug Bridge (ADB), not private app files or Keystore keys.

### Preconditions

- Trusted laptop/desktop with Python 3, Android SDK **Platform Tools** (`adb`) and Android SDK **Build Tools 36.0.0** (`aapt`, `apksigner`).
- Phone connected over USB, developer options/USB debugging explicitly enabled and ADB authorization accepted **on that phone**. Turn off USB debugging when finished testing.
- Unmodified candidate APK plus its original CI source, `apk-identity.json`, and SHA-256 metadata. **Do not use APKs from random links.**
- Prefer a candidate from the dedicated protected [internal-test workflow](../.github/workflows/android-internal-test-apk.yml) after the owner configures its real signer. Normal Actions debug artifacts are **not** promised upgrade-compatible.

### One-phone preflight

From the repository root on the trusted computer:

```sh
adb devices
python3 scripts/preflight_device_apk_update.py --apk /path/to/eden-comms-internal-test.apk --receipt docs/evidence/internal-10119-receipt.json
```

Use the trusted receipt from the repository, not a JSON supplied only alongside an untrusted APK. The optional receipt flag checks exact package, version name/code, certificate and SHA-256 before ADB access; omission is explicitly reported as NOT CHECKED. The candidate is rehashed after device inspection to detect changes during the check. This is not protection against all concurrent file replacement or a substitute for verification immediately before install.

If multiple devices are connected, explicitly select one with `--serial <serial-from-adb-devices>` and run it **separately for A and B**. Do not paste device serials or temporary app paths into public issues or chat. This script never silently chooses among two phones, nor does it install anything.

The script:

1. Verifies the proposed APK's reported application ID is **exactly** `com.edenpractical.comms`, and its signing certificate is readable.
2. Selects one authorized ADB device, then queries `pm path com.edenpractical.comms` for the installed application's base APK. Missing/unreadable/multiple bases **fail closed**.
3. Copies only that **public installed APK binary** into a temporary local directory. The copy is automatically deleted after inspection.
4. Uses `aapt` and `apksigner` to verify **both** APK package IDs, signer certificate SHA-256 fingerprints and versionCodes. The candidate must have the **same signer** and a **strictly higher versionCode**.
5. If those preflight conditions pass, prints public package/version/certificate hashes and the candidate APK SHA-256. It prints **no device serial, QR, peer identity, private key or installed filesystem path**. It produces no public file or persistent report.

A matching certificate/version is a **static preflight**, not proof Android accepted an update or preserved its identity. The tool intentionally does not execute `adb install`, `adb uninstall`, `pm clear`, any app IPC, or any command to read private app data.

### If the preflight fails

**Do not uninstall automatically.** Investigate whether (a) you downloaded the wrong APK; (b) a disposable CI signer differs from the chosen long-lived internal signer; (c) the new code is not greater; (d) you selected the wrong phone/profile; or (e) that device cannot expose the APK to ADB without elevated access. Never root a phone or disable Android signature checks to satisfy this test. A legitimate unavoidable signer transition needs a **separate informed clean-install decision**, acknowledging identity reset.

### Optional F6-U1 owner-approved install-over helper (newer source only)

After this **read-only** preflight passes, the owner may instead use [F6-U1's separate explicit-consent installation script](F6_U1_EXPLICIT_SAFE_INSTALL_OVER.md). That script repeats the signer/version/hash preflight after a full literal confirmation, then runs a single `adb install -r` and reads back installed **public** APK metadata. It **never uninstalls** or clears data. The original preflight stays read-only. Identity/preferences preservation, durable signer setup and physical device acceptance remain manual gates.

### After PASS (manual hardware acceptance remains required)

Keep the previous APK and its evidence. Confirm the same phone is still selected. Then, with explicit tester approval, use Android Studio's normal install-over-existing process or:

```sh
adb -s <selected-device-serial> install -r /path/to/eden-comms-internal-test.apk
```

**This command is an example for the human tester, not a command run by the script.** Validate the existing opt-in Android Keystore identity, retained settings, newly installed version, and new peer QR flow. Repeat **independently on the second phone**. If the install fails, record only a redacted categorical error; do not try uninstalling as an automatic fix.

For a freshly installed app, the preflight will fail because there is no installed base APK to compare. That is expected and does not prove a new installation would succeed.

## Automated tests and nonclaims

`scripts/tests/test_preflight_device_apk_update.py` checks strict one-device selection, offline/unauthorized/multiple-device rejection, abnormal installed paths, wrong package, signer changes, downgrade/equal version rejection, and a mocked ADB pull → inspect → temporary cleanup path. No real USB devices are accessed in CI. It runs through the existing `python3 -m unittest discover -s scripts/tests -p 'test_*.py'` CI test stage.

**OPEN / not claimed:** Configuration of a persistent protected test signer; two successive signed APKs with the same certificate; actual `adb install -r`; preservation of local identity/settings on both real devices; all T01–T36 two-phone network/protocol tests; independent protocol review; normal user text and voice.

Keep [issue #27](https://github.com/PlayerEden/Eden-Comms/issues/27), [issue #26](https://github.com/PlayerEden/Eden-Comms/issues/26) and [issue #42](https://github.com/PlayerEden/Eden-Comms/issues/42) OPEN until their own actual acceptance criteria are met.
