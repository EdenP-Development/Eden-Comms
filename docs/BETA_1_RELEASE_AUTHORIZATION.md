# EC-B11 — Beta 1 exact-artifact authorization

## EC-I17O-F — current readiness (2026-12-04 UTC)

Frozen controlled physical QA target: internal 10159, source 6da50066e62f507eae091da897ea153165f269ff. [Acceptance](evidence/internal-10159-acceptance.md), [recovery](evidence/internal-10159-private-archive.md), [field guide](INTERNAL_10159_FIELD_QUICKSTART.md). This supersedes older candidate nominations below. Guava 33.7.2-android verified in both variants; 142 resolved coordinates screened with zero OSV matches (not exhaustive security clearance). 460 regression checks, 40 exact APK visual captures, independent SDK v2/v3 signature and 38 isolated instrumentation cases passed. Four private archives independently restored as recorded in recovery receipt. Historical 10143 remains preserved; not required to install it for testing. Physical 0/54, actual private-signer upgrade, independent security review, exact shipped licenses/rights/data/support/storefront clearance, owner signing custody recovery, second offline encrypted copy and final production artifact authorization remain open. NO-SHIP. No production functionality enabled. Proceed only with owner-consented device preflight and existing physical matrix. No new runtime changes justified.

## EC-I17I — readiness reconciliation (2026-12-03 UTC)

Current controlled QA target is frozen internal 10143, source e5158a0cea2fc6b81f83131111dd3a6553788d07; [receipt](evidence/internal-10143-receipt.json), [field guide](INTERNAL_10143_FIELD_QUICKSTART.md). This dated checkpoint supersedes conflicting older candidate references below. 460 regression checks, 40 exact APK captures, independent SDK signature verification and 38 isolated instrumentation cases passed. EC-I17G records private archive restoration. GitHub comparison from frozen source to c0e06c97dbf409eed0620a844d47079c8f887f90 lists only three QA workflows and five documentation/evidence files; no runtime changes. Android run 47073844484 and signing run 47073844546 passed on that documentation head; automatically generated later APKs are NOT nominated. Nine open issues remain; no closure inferred from CI. Physical 0/54, actual upgrade, owner signing custody, second independent encrypted copy, source restoration, independent security review, release packaging, exact rights/data/support/storefront clearance and owner release authorization remain open. Controlled private QA only; NO-SHIP. Next execute existing physical matrix after device preflight; prepare independent reviewer and release-specific evidence without expanding debug scope. No new runtime changes or publication authorized.

2026-11-27 (execution status reconciled after EC-I08C). Decision: NO-SHIP for public functional beta; internal controlled QA only. This is a preparation checkpoint, not an approval. Apply the [charter](PRIVACY_SECURITY_CHARTER.md), [release plan](BETA_1_RELEASE_PLAN.md) and hub PORT-10 release procedure.

## Current evidence and mandatory gates
| Gate | Evidence / current disposition |
|---|---|
| Scope and identity | Current controlled debug QA candidate 10159, source 6da50066e62f507eae091da897ea153165f269ff. [Acceptance](evidence/internal-10159-acceptance.md). 10143 historical predecessor only if already installed and eligible. No physical approval, production candidate or publication. |
| Automated QA | Exact-source Android CI and private signing passed; separate Preview instrumentation 38/38 at same source. Historical appearance recovery 6/6 and upgrade/signer rejection U01–U09 passed. [Acceptance evidence](ENCRYPTED_UPGRADE_ACCEPTANCE.md). Not exact production or physical evidence. |
| Recovery | Four priority ZIPs privately archived; local SHA-256 and CRC checks match all four originals and three embedded APKs. 10159 archive restoration and independent SDK verification are recorded in its acceptance and recovery documents; second durable copy and owner signer recovery pending. [Archive guide](DURABLE_RECOVERY_ARCHIVE.md). |
| Physical | [54-case matrix](TWO_PHONE_ACCEPTANCE_MATRIX.md) 0/54; upgrade, retention, accessibility and physical icon acceptance pending. |
| Security | [Independent review brief](INDEPENDENT_SECURITY_REVIEW_BRIEF.md) prepared; independent review, negative transport tests, WAN capture and backup/restore not run. |
| Release engineering | Non-debug package, exact manifest and permissions, reviewed production capability admission, SBOM, signer and actual installed artifact verification pending. |
| Rights and data | Exact working product name Eden Comms retained; trademark clearance, shipped rights/dependency/data reconciliation and approved hosted privacy policy pending. [Rights register](ASSET_RIGHTS_REGISTER.md). |
| Support and distribution | [Storefront preparation](PROFESSIONAL_STOREFRONT_READINESS.md); actual channel, publisher/contact, support and confidential route, live platform requirements, screenshots and pricing unresolved. |
| Owner authorization | Not granted; no publication. |

## Final authorization record (unfilled)
Product/channel; intended scope and supported devices; exact source SHA; build run/job and non-debug status; package, versionCode/name, installed signer SHA-256, exact APK/AAB and delivered APK hashes where applicable; prior accepted artifact or first-release rationale; archive verification and owner recovery status/date; exact-source CI and physical outcomes; upgrade/retention results; independent security report and remediation/retest; rights/privacy/support/platform evidence; remaining low-risk deferrals with owner rationale; explicit owner decision for exact artifact/channel/date; actual distribution/download verification. Never record private credentials, device identifiers or user content. New artifact invalidates affected evidence. No mandatory security, rights or data-loss gate may be waived.

## Execution backlog after preparation
1. Maintain privately preserved 10159 and historical predecessors, plus 38-case evidence. Verify restored bytes and owner recovery; do not substitute an expired artifact silently.
2. Complete read-only SDK and installed-device preflight for 10159 using [existing guide](M3B_READ_ONLY_DEVICE_UPGRADE_PREFLIGHT.md). Confirm expected APK hash, certificate pin and package/version; no uninstall, downgrade or data clear. Separate Preview evidence is not original-package physical acceptance.
3. Execute consolidated two-phone acceptance and actual upgrade on verified artifacts; use synthetic content. Fix observed blockers, rerun affected checks.
4. Prepare non-debug packaging boundary and exact release identity; independent security review and physical evidence must cover final intended artifact before public beta. No enabling production flags just to build.
5. Resolve exact rights/data/support/storefront requirements and obtain explicit final authorization. Archive and verify distributed bytes only after approval.

Preparation complete only when this document passes review/CI; execution gates remain open. No release, signing change or runtime modification in this checkpoint.
