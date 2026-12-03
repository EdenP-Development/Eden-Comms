# Internal 10143 — field quick-start (EC-I17H, 2026-12-03 UTC)

Private debug QA only; not a reviewed secure messenger or emergency tool. This guide is for the original-package internal candidate, NOT Preview. The [two-phone matrix](TWO_PHONE_ACCEPTANCE_MATRIX.md) is the authoritative 54-case worksheet.

## 1. Obtain and verify
Use the [original signed archive](https://github.com/EdenP-Development/Eden-Comms/actions/runs/46774374252/artifacts/15554830106) or the verified private QA copy. Actions expiry 2026-12-08 23:58:20 UTC. Do not rebuild as a substitute. Compare against [receipt](evidence/internal-10143-receipt.json):
- Source e5158a0cea2fc6b81f83131111dd3a6553788d07
- Package com.edenpractical.comms; versionCode 10143; versionName 0.2.12-internal-10143
- ZIP SHA-256 4babe52136757208579e396c0ce402aeef1624cd743020fa25317d9025af5438
- APK SHA-256 52551c21a0dff6856932de3a73a7f4ad9055d7e8eebb7c00cc6f39eb35c57bb6
- Certificate SHA-256 dad2159585f8bc804c47de056bf8a2c2f546ad25893cb64e0448eb0cf8676d06

On Windows use Get-FileHash -Algorithm SHA256 -LiteralPath 'path-to-file' for both ZIP and extracted APK. Use Android SDK apksigner verify --verbose --print-certs and aapt dump badging for certificate/package/version. Stop on mismatch. Keep files private.

## 2. Device preflight
Label devices A and B; record Android version and actual installed package/version. Use [read-only ADB preflight](M3B_READ_ONLY_DEVICE_UPGRADE_PREFLIGHT.md). Obtain explicit owner consent before installation. If eligible older original-package build is installed, preserve harmless test settings, local identity and opted-in synthetic history; update normally and check continuity. If already 10143, leave upgrade NOT RUN; if absent, fresh install is a separate result. Do not install an old build just to manufacture a trial. Preview has a different package/signer. Stop on unexpected installer mismatch, newer version or unknown identity; never uninstall, downgrade, clear data or bypass checks. Do not capture private keys, QR, identifiers or real content.

## 3. One consolidated session
Both phones on exact 10143. Use harmless text and speech only.
1. Same Wi-Fi first (same non-guest local network, internet unnecessary). C01–C07: permissions, fresh QR, negative attempts, independent approvals, two-way text and app ACK.
2. C08–C12: audible PTT both ways, contention, cancelled requests, tab change and interruptions. Stop immediately on unauthorized admission or unexpected mic activity.
3. C13–C18 and existing addenda: retention, remembered peers, expiry, lifecycle, accessibility, cleanup and redacted counts.
4. Repeat on Bluetooth Classic and Wi-Fi Direct, with no shared router required. Observe actual Android group cleanup. Swap host/join roles where practical.
Record each case separately using PASS/FAIL/BLOCKED/NOT RUN/NOT APPLICABLE as defined in the matrix; no fabricated pass. Do not count app ACK as human read or playback counters as audible proof. Report failures with build, case, transport, role, Android version and sanitized observations.

## 4. Decision
460 regressions, 40 exact APK captures, 38 isolated instrumentation cases and private archive restoration are documented. Physical 0/54; owner approval, second independent encrypted copy, signing-key custody recovery, independent security and release authorization remain open. No runtime change. NO-SHIP.
