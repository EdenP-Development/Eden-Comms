# EC-I17J — Engineering and reviewer preparation (2026-12-03 UTC)

Frozen internal 10143 source e5158a0cea2fc6b81f83131111dd3a6553788d07. [Exact receipt](evidence/internal-10143-receipt.json). Private QA only, NO-SHIP.

## CI resource control
Commit fe229e34efc1a6d6d543726a255cc2bd1886715f adds paths-ignore for docs/**, README.md and CONTINUE_HERE.md to protected internal signing main pushes. Manual dispatch and all actor/repository/branch/environment/certificate checks unchanged. Mixed changes outside these paths continue signing. Ordinary Android CI remains unchanged. Live skip behavior and post-change CI must be observed; no result inferred.

## Frozen source audit
Reviewed app/build.gradle.kts, main/debug manifests, scripts/audit_release_boundary.py and android-debug.yml at frozen source. Main declares INTERNET, ACCESS_NETWORK_STATE and CAMERA; debug adds Bluetooth, Wi-Fi Direct, legacy location and microphone permissions. Main manifest disables backup and cleartext. Release boundary audit checks unsigned non-debug APK identity, manifest restrictions, forbidden debug permissions/activities and selected DEX tokens; CI runs release storage stubs. This is scoped static evidence, not exhaustive security or actual OEM behavior. Keep release admission gated; do not enable capabilities to make a distributable build.

Direct declared runtime dependencies agree with rights register: Compose BOM 2026.09.00, activity-compose 1.13.0, coroutines-android 1.10.2, ZXing 3.5.4, CameraX 1.6.2; tooling debug-only, JUnit and AndroidX runner test scopes. CI exports releaseRuntimeClasspath.txt. Actual transitive inventory, artifact hashes, debug/release SBOM, notices and vulnerability triage remain open; no license or vulnerability conclusions. Rights register remains open including artwork provenance, naming clearance and owner license decision. Data register remains source-level, not packaged or network acceptance.

## Independent reviewer package index
- Exact candidate, source, signer and evidence: [receipt](evidence/internal-10143-receipt.json); [recovery ledger](DURABLE_RECOVERY_ARCHIVE.md).
- Scope and threat/security requirements: [charter](PRIVACY_SECURITY_CHARTER.md), [review brief](INDEPENDENT_SECURITY_REVIEW_BRIEF.md), [design bible](EDEN_COMMS_DESIGN_BIBLE.md).
- Data and rights: [data register](DATA_HANDLING_REGISTER.md), [rights register](ASSET_RIGHTS_REGISTER.md).
- Test protocol and limitations: [field quick-start](INTERNAL_10143_FIELD_QUICKSTART.md), [54-case matrix](TWO_PHONE_ACCEPTANCE_MATRIX.md), [encrypted upgrade acceptance](ENCRYPTED_UPGRADE_ACCEPTANCE.md).
- Release decision: [authorization](BETA_1_RELEASE_AUTHORIZATION.md), [readiness](BETA_1_READINESS_CHECKLIST.md).

Reviewer gets authorized access to exact private APK and evidence through owner-controlled channels; never signing private keys, real conversations or QR material. Review source and artifact separately; record exact revision, methodology, severity, remediation and retest. No reviewer commissioned or independent security tests executed.

## Next
Observe signing skip on documentation-only push; verify current CI and central registry. Retrieve resolved dependency evidence from an available pinned run, reconcile against exact candidate, then scope SBOM and notices. Physical 0/54, actual install-over, second independent encrypted backup, source restoration, owner signing recovery, independent security, exact release rights/data/support and owner authorization open. No runtime changes, no replacement APK nomination.
