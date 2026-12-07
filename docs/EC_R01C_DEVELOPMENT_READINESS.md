# EC-R01-C20 development readiness checkpoint

## Disposition
The two initial foreground convenience capabilities (keep screen awake and local unexpected-session-ended tone) are source-integrated on all three connection methods, including both Wi-Fi Direct roles. Ordinary Android CI and isolated component instrumentation passed. This is a development checkpoint, NOT authorization to merge, sign, distribute, or claim physical acceptance. Frozen internal 10159 remains unchanged.

## Evidence
- PR 310, branch feat/ec-r01c6-session-capabilities.
- Android CI 47696201315, source 3af695fa3bcf23a2b4209026d5149cd8739a40f7.
- Corrected component emulator run 47696195147, source 007c2865f92a071eafceecdc69f2c8b4de2ecbaa.
- Nine PNGs decoded and visually inspected; see docs/evidence/EC_R01_SESSION_OPTIONS_EMULATOR_QA.md.
- Shared Compose troubleshooting LL-038 in central standards, commit 380c76b1e96f60b1bffe72428ad69064c593b148.

## Gates
- [x] Shared session-local default-off policy.
- [x] Three transport integrations and source regression coverage.
- [x] Token fencing and typed unexpected termination handling.
- [x] Isolated component display and accessibility-node state verification.
- [ ] Actual integrated conversation panel visual/lifecycle qualification (LAN, Bluetooth, P2P host/join).
- [ ] Physical baseline two-phone acceptance of frozen 10159; do not substitute emulator evidence.
- [ ] Separate future candidate authorization, build identity and compatible upgrade verification.
- [ ] Physical optional screen wake, intentional/background/expiration silence, one-shot unexpected failure tone, silent/vibrate/DND suppression and reconnect reset for each transport.
- [ ] Independent security/release gates already tracked for Beta 1.

## Next increment
Qualify the actual integrated panel and prepare the physical convenience test supplement without changing the frozen candidate. Background receive-only architecture may be reviewed independently; no foreground service or background microphone permission implementation is authorized by this checkpoint. No private signing or production release changes.
