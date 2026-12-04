# Internal 10159 — field quick-start (EC-I17O-E, 2026-12-04 UTC)

Private debug QA only; not a reviewed secure messenger or emergency tool. This guide is for the original-package internal candidate, NOT Preview. The [two-phone matrix](TWO_PHONE_ACCEPTANCE_MATRIX.md) is the authoritative 54-case worksheet.

## 1. Obtain and verify
Use the [original signed archive](https://github.com/EdenP-Development/Eden-Comms/actions/runs/47282388593/artifacts/15815323964) or the [verified private QA copy](https://drive.google.com/file/d/11LrO9mVY_FopBd5wJVayj58gti16avuc/view). Actions expiry 2026-12-11 06:36:23 UTC. Do not rebuild as a substitute. Compare against [receipt](evidence/internal-10159-acceptance.md):
- Source 6da50066e62f507eae091da897ea153165f269ff
- Package com.edenpractical.comms; versionCode 10159; versionName 0.2.12-internal-10159
- ZIP SHA-256 9779a685b4eb73de0caf623d5b5caefe73394c3c9c79b5db0e7eb9538448ba23
- APK SHA-256 bba590a24fa11de2848f554a820eceff5981d0c6fd99fe9178df45fe380eeeb5
- Certificate SHA-256 dad2159585f8bc804c47de056bf8a2c2f546ad25893cb64e0448eb0cf8676d06

On Windows use Get-FileHash -Algorithm SHA256 -LiteralPath 'path-to-file' for both ZIP and extracted APK. Use Android SDK apksigner verify --verbose --print-certs and aapt dump badging for certificate/package/version. Stop on mismatch. Keep files private.

## 2. Device preflight
Label devices A and B; record Android version and actual installed package/version. Use [read-only ADB preflight](M3B_READ_ONLY_DEVICE_UPGRADE_PREFLIGHT.md). Obtain explicit owner consent before installation. If 10143 or another eligible older original-package build is already installed, preserve harmless test settings, local identity and opted-in synthetic history; update normally and check continuity. If already 10159, leave upgrade NOT RUN; if absent, fresh install is a separate result. Do not install an old build just to manufacture a trial. Preview has a different package/signer. Stop on unexpected installer mismatch, newer version or unknown identity; never uninstall, downgrade, clear data or bypass checks. Do not capture private keys, QR, identifiers or real content.

## 3. One consolidated session
Both phones on exact 10159. Use harmless text and speech only.
1. Same Wi-Fi first (same non-guest local network, internet unnecessary). C01–C07: permissions, fresh QR, negative attempts, independent approvals, two-way text and app ACK.
2. C08–C12: audible PTT both ways, contention, cancelled requests, tab change and interruptions. Stop immediately on unauthorized admission or unexpected mic activity.
3. C13–C18 and existing addenda: retention, remembered peers, expiry, lifecycle, accessibility, cleanup and redacted counts.
4. Repeat on Bluetooth Classic and Wi-Fi Direct, with no shared router required. Observe actual Android group cleanup. Swap host/join roles where practical.
Record each case separately using PASS/FAIL/BLOCKED/NOT RUN/NOT APPLICABLE as defined in the matrix; no fabricated pass. Do not count app ACK as human read or playback counters as audible proof. Report failures with build, case, transport, role, Android version and sanitized observations.

## 4. Decision
460 regressions, 40 exact APK captures, 38 isolated instrumentation cases and private archive restoration are documented; patched 142-coordinate OSV screening returned zero matches (not security certification). Physical 0/54; owner approval, second independent encrypted copy, signing-key custody recovery, independent security and release authorization remain open. No runtime change. NO-SHIP.
