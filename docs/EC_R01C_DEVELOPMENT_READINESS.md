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

## C21C — shared conversation panel qualification
Source 61a20a99e17509523d7efcb6031d1b10da68238b. Android CI 47876094282 and emulator 47876077925 passed. All five scenarios completed, 15 PNG entries, artifact 16084684911 (1323295 bytes), SHA-256 02372d6bdc18f3c9ecb95272c79d0bbb99c1c59b830c827d7f8ec178baafe9c3; ZIP CRC verified. Six new panel screenshots visually inspected: Bluetooth standard and Wi-Fi Direct compact show both switches, state distinction and readable wrapping. Compact panel requires scrolling; captures intentionally show the settings region rather than the full panel. Synthetic text/talk/privacy/QA children, generic outer surface and NearbyAppearance panel; no live authorization or radio exercised. Shared panel expansion/collapse, state transitions, Talk-to-Text release callback and disconnect callback passed. LAN separate UI and actual transport-owner lifecycle remain unqualified. Do not mark full integrated gate complete. Next: inspect LAN presentation extraction feasibility, then isolated LAN qualification and physical convenience supplement.

## C23 — foreground presentation checkpoint
Source 546ba7be294f6e460e5cbcf098fe5516586a7bff: Android CI 47880675485 and emulator 47880667657 passed. Six scenarios, 18 PNGs, artifact 16087039366, 1546344 bytes, SHA-256 f2fc2601479ff724b15b8185b510f7dcc41d62f7aabeda773312199a4981d74c. ZIP CRC verified and all PNGs decoded; three new LAN screenshots inspected, readable and distinct states, no visible clipping. LAN disclosure collapse and fresh synthetic identity reset passed. This qualifies presentation only; the full live LAN screen and actual transport-owner lifecycle remain open. Physical supplement docs/EC_R01C_PHYSICAL_CONVENIENCE_SUPPLEMENT.md prepared (51 primary rows, not executed). CI 48229878519 passed on supplement commit 83262aa19b77ce937b54f0dc86adef882b0e358d. Frozen 10159 unchanged. Do not merge or sign based on this checkpoint. C2 receive-only background runtime implementation remains gated by physical baseline and convenience qualification under EC_R01C_TRAVEL_MODE_ARCHITECTURE.md. Architecture-only work may proceed independently.
