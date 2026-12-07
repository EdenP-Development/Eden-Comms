# EC-R01 session options emulator QA

## Verified checkpoint
Source: 973cd8e309d2c32f2638d15c3eb71f2aea608686.
Ordinary Android CI: 47694418824 (success).
Emulator QA: 47694414686 (success), Android API 35, disposable preview package.
Artifact 16007465212, 572808 bytes, SHA-256:
80f49f321758deca513bef17549bcb481326f4dc433ab115eedfb34e883e6e0f.
ZIP integrity and all nine PNG entries independently checked. GitHub artifact retention is three days.

All three scenes (standard dark, compact light, 150% font dark) passed default-off, independent enable and unavailable/unchecked assertions. Nine screenshots inspected. Text wraps without visible truncation; switches visibly distinguish states. Synthetic fixture uses generic Material colors and shows status bar overlap/contrast issues. Fixture inset and icon correction follows this checkpoint and needs a rerun. This is not an integrated conversation screenshot, TalkBack certification, hardware test or release approval.

## Reusable troubleshooting lessons
- Capture bounded synthetic accessibility hierarchy on failure. Do not silently discard its lines in runner diagnostics.
- Compose checkable parent nodes may expose labels in descendants. Match the exact label within the checkable subtree.
- Search the target application's windows, not an arbitrary active window; keep disposable test activity visible.
- Await the exact expected checked AND enabled state rather than a fixed recomposition delay. Preserve assertions.
- Export partial synthetic screenshots on failure; inspect screenshots separately from automated pass status.
- Apply system insets and status-bar contrast to isolated edge-to-edge fixtures.
Evidence: runs 47685675793 (hierarchy), 47692071853 (two scenes passed), 47694414686 (three scenes passed). These are combined corrections; no controlled isolation of each individual cause.

## Boundaries
Internal 10159 unchanged. No live peers, real consent, microphone or connection loss tone exercised. Physical two-phone acceptance and independent review remain open. Draft PR 310; no release authorization.

## Corrected visual checkpoint — 2026-12-07
Source 007c2865f92a071eafceecdc69f2c8b4de2ecbaa; emulator run 47696195147 success. Ordinary Android checks run 47696201315 at documentation-only successor 3af695fa3bcf23a2b4209026d5149cd8739a40f7 success. Artifact 16007032272, 574732 bytes, SHA-256 246b80ea223c4c33070035d17beb1d8138b32392b83279b8d10644eb5d2dd264. ZIP CRC verified, nine PNGs decoded and contact sheet visually inspected. System bar overlap and light status icon contrast corrected; all three configurations show distinguishable switch states and no visible truncation. Generic Material synthetic component fixture only, not integrated screens or physical acceptance. Central lessons index LL-038 committed at Eden-Development-Standards 380c76b1e96f60b1bffe72428ad69064c593b148.
