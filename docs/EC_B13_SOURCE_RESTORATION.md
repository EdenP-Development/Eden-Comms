# EC-B13 — Frozen source restoration readiness

Read-only source inventory 2026-12-14. Exact controlled internal 10159 source 6da50066e62f507eae091da897ea153165f269ff; recursive Git tree returned 760 entries, truncated=false, no submodules, no tracked Gradle wrapper identified. This is not a completed Git bundle restore.

## Recovery inputs
- Repository history, refs and frozen commit; separately preserve authorized draft branch feat/ec-r01c6-session-capabilities and handoff.
- Java Temurin 17, Gradle 9.3.1, AGP 9.1.1, Kotlin Compose plugin 2.4.10, compile SDK 37.0, build-tools 36.0.0, target 36, min 26. Source: exact frozen android-debug.yml, root and app Gradle files. Preserve actual tool distributions and checksums if offline build required.
- Google Maven and Maven Central dependencies; resolved artifact inventory/notice evidence exists but not a complete offline dependency cache. Verify versions and actual bytes. No claim of reproducible signed APK.
- EPS asset pinned to Eden-Development-Standards commit ba9f28feac64d851b3b1df9d7dfd3a1e50416492, branding/eps/v1.0/runtime-transparent.png. Retain exact asset and check against app/build.gradle.kts expected SHA256. Preserve original branding provenance separately.
- Exact original signed APK and acceptance archives remain independently restored as documented in internal-10159-private-archive.md. A rebuild is never a substitute.
- Private signing material is separately owner-controlled; do not include secrets or signing keys in source backup.

## Independent restore drill (not executed)
In an authorized private environment, clone a mirror of the existing repository, record refs and run git fsck --full. Create a bundle of all refs using git bundle create eden-comms.bundle --all; verify using git bundle verify in the mirror. Hash bundle SHA256, preserve privately on independent encrypted media, restore using git clone eden-comms.bundle restored-eden-comms; run git fsck --full and git cat-file -t 6da50066e62f507eae091da897ea153165f269ff. Compare restored frozen tree ID and refs to recorded originals; checkout frozen commit detached, verify clean status. Separately check for LFS pointers and missing external content; no submodules found in frozen tree, but historical refs may differ. Confirm draft branch present if included. Do not publish archive or private content.

Install exact reviewed build environment, restore pinned asset and dependency evidence, follow exact frozen android-debug.yml commands in isolated working directory. Do not enable internal signing, modify production manifest or install over existing devices. Record actual build/test outcomes and any external network requirement. Source restore, build reproducibility, signed artifact recovery and owner key recovery are distinct gates.

## Status
Source availability and build inputs inspected; mirror/bundle creation, independent restore and clean build NOT RUN. Latest draft branch CI 49335601507 passed at 8001617aab49403dc00ff3ec4f8b6078a4a38839, including 31 synthetic receive-only policy methods; not frozen source restoration evidence. Physical 0/54, second offline copy, signing custody, independent security and final release authorization open. NO-SHIP.
