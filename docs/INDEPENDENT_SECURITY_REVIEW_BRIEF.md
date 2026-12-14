# EC-B09 — Independent security review brief

## EC-B17D — production adapter review entry (2026-12-14)

Draft PR #310 source 74142a9cabec7d63b976b9fe6141160f924c8f5a. Android CI 49356027558: success. ProductionSessionAuthorization now uses attempt-object identity and scoped cancellation; 20 dedicated test methods. The model remains unwired and does not authenticate a socket. See [adapter contract](EC_B17_PRODUCTION_ADAPTER_BOUNDARY.md). No production flags enabled.

Request independent review of these concrete integration questions before live production adapter work:
- Inspect actual TLS provider, peer-pin enforcement, reciprocal QR proof, RFC9266 exporter support and commitment/control binding in the current LAN debug path. Determine what can be reused without weakening the protocol; unsupported providers must fail closed.
- Verify unique connection ownership and correspondence between actual authenticated socket, current attempt, commitment and both approvals. Confirm that user-interface events, raw packet parsing, reconstructed attempts and previous owners cannot confer authorization.
- Review admission immediately before enqueue/write and incoming delivery; cancellation, terminal callbacks, blocked writes, socket closure and concurrent reconnect. Distinguish revocation of future admission from bytes already in flight.
- Review API compatibility, timeout/expiry, foreground lifecycle, actual permission handling, no unintended traffic, and failure/recovery behavior on physical devices.
- Keep LAN text as proposed first engineering lane, not a reduced-scope owner-facing release; qualify voice, other transports, optional persistence and background receiving separately. Preserve cumulative internal candidate requirements.

Independent reviewer not selected or commissioned; no assessment performed. Frozen 10159 physical acceptance remains 0/54 recorded. Further synthetic policy expansion is not a substitute for review or hardware evidence. No production activation, signing, release, or new permissions. NO-SHIP.

## EC-I17O-F — current readiness (2026-12-04 UTC)

Frozen controlled physical QA target: internal 10159, source 6da50066e62f507eae091da897ea153165f269ff. [Acceptance](evidence/internal-10159-acceptance.md), [recovery](evidence/internal-10159-private-archive.md), [field guide](INTERNAL_10159_FIELD_QUICKSTART.md). This supersedes older candidate nominations below. Guava 33.7.2-android verified in both variants; 142 resolved coordinates screened with zero OSV matches (not exhaustive security clearance). 460 regression checks, 40 exact APK visual captures, independent SDK v2/v3 signature and 38 isolated instrumentation cases passed. Four private archives independently restored as recorded in recovery receipt. Historical 10143 remains preserved; not required to install it for testing. Physical 0/54, actual private-signer upgrade, independent security review, exact shipped licenses/rights/data/support/storefront clearance, owner signing custody recovery, second offline encrypted copy and final production artifact authorization remain open. NO-SHIP. No production functionality enabled. Proceed only with owner-consented device preflight and existing physical matrix. No new runtime changes justified.

## EC-I17I — readiness reconciliation (2026-12-03 UTC)

Current controlled QA target is frozen internal 10143, source e5158a0cea2fc6b81f83131111dd3a6553788d07; [receipt](evidence/internal-10143-receipt.json), [field guide](INTERNAL_10143_FIELD_QUICKSTART.md). This dated checkpoint supersedes conflicting older candidate references below. 460 regression checks, 40 exact APK captures, independent SDK signature verification and 38 isolated instrumentation cases passed. EC-I17G records private archive restoration. GitHub comparison from frozen source to c0e06c97dbf409eed0620a844d47079c8f887f90 lists only three QA workflows and five documentation/evidence files; no runtime changes. Android run 47073844484 and signing run 47073844546 passed on that documentation head; automatically generated later APKs are NOT nominated. Nine open issues remain; no closure inferred from CI. Physical 0/54, actual upgrade, owner signing custody, second independent encrypted copy, source restoration, independent security review, release packaging, exact rights/data/support/storefront clearance and owner release authorization remain open. Controlled private QA only; NO-SHIP. Next execute existing physical matrix after device preflight; prepare independent reviewer and release-specific evidence without expanding debug scope. No new runtime changes or publication authorized.

2026-11-27. Preparation only. No reviewer commissioned, no independent tests executed, no certification. Normative requirements: [Privacy and Security Charter](PRIVACY_SECURITY_CHARTER.md). Exact development candidate: [internal 10049 receipt](evidence/internal-10049-receipt.json), source 50b506a71548be32d3c82a513f7f3bef1e7b8b45. Review final production artifact separately; debug acceptance cannot authorize production.

| Workstream | Required independent evidence | Status |
|---|---|---|
| Cryptographic architecture | Review actual TLS 1.3 provider, bilateral QR pin binding, proof of possession, approvals, confirmation, replay, session/key lifecycle and downgrade resistance on all three transports; document deviations and dependency maintenance | NOT RUN |
| Transport and network | Controlled two-device spoofing/MITM, tamper/replay and stale-session negative tests; authorized packet capture for LAN/Bluetooth/P2P, app-attributed DNS/socket checks with WAN on/off; distinguish OS traffic and observable metadata | NOT RUN |
| Text and voice | Verify bounded framing, ACK semantics, queue teardown, floor ownership, permission revocation and cancellation; no unexpected capture/transmit or plaintext fallback | NOT RUN |
| Storage and retention | Verify default session-only behavior, opt-in encrypted history and separate peer memory, max 30 days/no renewal, expiry before display, reset/deletion and clock behavior; no chat/keys in logs or backup/device transfer; test actual OEM restore | NOT RUN |
| Display and permissions | Inspect notifications, recents, screen capture, clipboard, keyboard learning requests and contextual permissions; document residual OS/recipient risks and accessible controls | NOT RUN |
| Build and supply chain | Exact artifact hashes/package/cert, source provenance, dependency SBOM and licenses, vulnerability review, signing custody and release manifest/flags; verify no debug admission paths in final production package | NOT RUN |
| Claims and release | Compare actual findings with unpublished privacy draft, charter and storefront copy; explicit residual risks, no anonymity/guaranteed erasure claims, no critical/high unresolved findings | NOT RUN |

## EC-I12 — Automated evidence baseline (2026-12-01 UTC)

This supplements the historical candidate reference above; it does not change the independent review status. Exact tested source 30cee6e81cf8713bf5b1ad15056e0df90b8248a6, [38-case receipt](evidence/encrypted-authorization-replay-run-46538001442.json), evidence merged at b0b1cad64ff91441c0b14e5dfb48e14ef7b9d8ef. Android CI 46538001423, signing 46538001514, instrumentation 46538001442 job 142268956803 succeeded; all 38 expected distinct PASS lines checked. Artifact metadata only; independent archive inspection pending. See [full acceptance history](ENCRYPTED_UPGRADE_ACCEPTANCE.md).

| Area | Automated evidence | Remaining acceptance |
|---|---|---|
| Identity and storage | Android Keystore restart/upgrade continuity, encrypted history/peer retention, expiry, corruption and missing-key fixtures, explicit retention selection | Physical OEM/backup/restore behavior, actual UI retention and consent, clock and residual data review |
| Authentication | Actual Android TLS loopback, QR challenge, exporter, bilateral programmatic consent and confirmation | Real radios, human QR and decisions, independent architecture/provider assessment and network capture |
| Replay | Component tests for stale decisions, wrong roles and duplicates; actual old TLS ciphertext substituted into fresh connections, rejected before application admission; fresh approved recovery | Authenticated malicious-peer re-encryption, broader same-session/adversarial cases and independent review; no exhaustive replay claim |
| Text | Bidirectional exact synthetic payloads and peer ACKs; admission closed after disconnect | Real radio/UI delivery, no plaintext fallback, ACK not read receipt |
| Voice | Synthetic PCM bidirectional up to 150 frames per direction; bounded floor, delayed grant cancellation, interrupted voice, fresh authorization | Actual capture/playback, simultaneous requests, permissions, latency/dropout, background and radio teardown |
| Memory | Owned assembler buffer zeroing on explicit clear and malformed sequence; invalidated assembler rejection | Whole-process/OS/flash erasure not established; inspect real teardown and recipient risks |
| Release | Debug/Preview instrumentation and internal signing workflow success | Exact production artifact, release exclusions, independent review, custody, physical acceptance and explicit owner authorization |

Priority: move to controlled functional integration and the existing [two-phone matrix](TWO_PHONE_ACCEPTANCE_MATRIX.md), not an unbounded synthetic test expansion. Add targeted automated tests for actual defects, material gaps or reviewer findings. No production trust or release flags may be enabled based on these results. Independent workstreams above remain NOT RUN.

## Reviewer handoff
Provide authorized reviewer with exact source, private test artifact and independent expected receipt, threat model, data handling register, architecture/design decisions, test matrix, CI evidence, known limitations and archive guide. Use dedicated test devices, synthetic content and isolated controlled networks; do not request owner credentials, private keys, real conversations or raw peer identifiers. Keep sensitive findings/evidence in restricted channels; public tracking only sanitized issue/status. Scope, reviewer independence, authorization, methods, versions, observed results, severity, remediation and retest must be recorded. Separate source review, automated tests, physical acceptance and independent acceptance.

## Acceptance
Independent reviewer findings must identify exact tested source/artifact and conditions. Unknown or blocked checks remain open, not PASS. Stop distribution for charter NO-SHIP findings, including plaintext fallback, failed authentication, hidden traffic, unprotected backup or missing security evidence. Remediate in focused PRs, retest exact replacement artifact and update receipts; no public functional beta or production flag change based on this document. Physical matrix 0/54, archive and signer recovery pending. Appearance wrong-type preference gap remains a separate proposed runtime fix. No professional storefront selected or publication approved.
