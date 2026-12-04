# EC-B04 — Asset and dependency rights register

## EC-I18A — dependency rights reconciliation (2026-12-04 UTC)

Current internal 10159 source 6da50066e62f507eae091da897ea153165f269ff; prior 10049 inventory below is historical. [Acceptance](evidence/internal-10159-acceptance.md), [archive recovery](evidence/internal-10159-private-archive.md). Main documentation CI 47299245029 passed. Resolved runtime coordinate counts: release 138, debug 142, release subset of debug; OSV returned zero matches on the patched union (not exhaustive vulnerability assurance or packaged SBOM).

| Changed dependency | Resolved version | License metadata evidence |
|---|---|---|
| com.google.guava:guava | 33.7.2-android | Apache-2.0, exact version listing https://mvnrepository.com/artifact/com.google.guava/guava/33.7.2-android ; upstream https://github.com/google/guava/blob/master/LICENSE |
| com.google.guava:failureaccess | 1.0.3 | Apache-2.0, exact version metadata in https://maven.apache.org/resolver/maven-resolver-tools/dependencies.html |
| com.google.errorprone:error_prone_annotations | 2.50.0 | Apache-2.0, same Maven Resolver report |
| com.google.j2objc:j2objc-annotations | 3.1 | Apache-2.0, same Maven Resolver report |
| org.jspecify:jspecify | 1.0.1 | Apache-2.0, exact publisher POM https://central.sonatype.com/artifact/org.jspecify/jspecify/1.0.1 |

JSR305 3.0.2 and Checker Qual 3.43.0 removed from resolved release graph; not proof of absence of all embedded code. Above is license metadata corroboration only, not actual JAR/AAR notice inspection. Under Apache-2.0 section 4, supply license copy, retain applicable notices and attribution, mark modified files as applicable, preserve required NOTICE material. See https://www.apache.org/licenses/LICENSE-2.0 and https://www.apache.org/legal/apply-license.html . No owner project license selected. Before distribution reconcile each selected actual artifact, embedded LICENSE/NOTICE, exceptions and packaged components; create readable third-party attribution bundle tied to final production build, not merely debug graph. Do not assume all dependencies share same license. Asset creator/AI terms, native icon provenance, publisher authority, name clearance and owner release decision remain open. No runtime changes or new signing; physical 0/54; NO-SHIP.

2026-11-27. Reviewed runtime candidate: internal 10049, source 50b506a71548be32d3c82a513f7f3bef1e7b8b45. Hub standard: [BUS-02](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/ASSET_LICENSING.md). This is an initial source inventory, not legal clearance or an exact packaged SBOM. No distribution authorization.

| Asset / source paths | Provenance and intended use | Rights status / next action |
|---|---|---|
| EPS startup PNG; generated res/drawable-nodpi/eps_v1_runtime.png | Exact hub runtime-transparent.png at ba9f28feac64d851b3b1df9d7dfd3a1e50416492; source SHA256 d144934346d77a6e04c1475dae361fc57cb28a95d7033a799bf6e2f256548516; owner accepted splash; Gradle pins and checks source before packaging | Review pending: establish creator/input/terms and authorized distribution scope; verify packaged drawable separately, preserve original and master kit |
| Product icon / storefront-master.svg; ic_eden_comms.xml, ic_eden_comms_background.xml, ic_eden_comms_foreground.xml, ic_eden_comms_monochrome.xml, mipmap-anydpi-v26/ic_launcher.xml | Owner-approved AI-assisted concept 2026-11-25; manually reconstructed native SVG/vectors, not pixel-identical; original PNG hash recorded in branding/product/v1.0/README.md, binary not archived in repo | Review pending: recover original, record provider/model if known, generation plan/terms, inputs and human edits; physical derivative and storefront raster acceptance pending; no claim of exclusive copyright |
| Other UI vectors: ic_eden_bluetooth.xml, ic_eden_chat.xml, ic_eden_info.xml, ic_eden_pairing_phones.xml, ic_eden_ptt.xml, ic_eden_radio_tower.xml, ic_eden_settings.xml, ic_eden_wifi.xml | Native XML geometry in main resources; individual origin not established by this inspection | Unknown: trace creation/history and any external icon sources, attribution or restrictions; replace only if justified and approved |
| Text, theme, layouts, source code | Repository source and Android platform theme; contribution and ownership history not reviewed | Review pending: document contributor authority and licensing decision; no top-level LICENSE/NOTICE found in inspected tree; public visibility is not permission to redistribute; do not add a project license without owner approval |
| Fonts, music, recorded effects, external datasets | No standalone font/audio/dataset asset found in inspected tree by extension; system/Compose typography and live PCM are distinct | Packaged transitive resources and generated assets still require review; no blanket absence claim |

## Direct dependency inventory

Source: app/build.gradle.kts and scripts/play_direct_dependency_baseline.txt. Versions below are declarations, not a resolved dependency graph. License metadata and notices are unverified; no legal conclusions inferred from library family.

| Dependency | Declared version / scope | Next action |
|---|---|---|
| androidx.compose:compose-bom | 2026.09.00 / platform | Resolve actual versions and inspect license metadata |
| androidx.compose.material3:material3 | BOM-managed / implementation | Resolve and review |
| androidx.compose.ui:ui | BOM-managed / implementation | Resolve and review |
| androidx.compose.foundation:foundation | BOM-managed / implementation | Resolve and review |
| androidx.compose.ui:ui-tooling-preview | BOM-managed / implementation | Resolve and review |
| androidx.activity:activity-compose | 1.13.0 / implementation | Resolve and review |
| org.jetbrains.kotlinx:kotlinx-coroutines-android | 1.10.2 / implementation | Resolve and review |
| com.google.zxing:core | 3.5.4 / implementation | Resolve and review |
| androidx.camera:camera-core, camera-camera2, camera-lifecycle, camera-view | 1.6.2 each / implementation | Resolve and review all four and transitive graph |
| androidx.compose.ui:ui-tooling | BOM-managed / debugImplementation | Debug-only declared; verify exclusion in actual release |
| junit:junit | 4.13.2 / testImplementation | Test-only declared; verify exclusion |

## Required evidence before distribution

- Resolve debug and release runtime classpaths separately and record exact graph with artifact coordinates/versions and hashes where obtainable. Build tools/plugins and test-only components remain separate. Generate a machine-readable SBOM from actual resolved artifacts and reconcile merged APK inventory; this register is not that SBOM.
- Verify upstream license text, notices, modification/redistribution obligations and vulnerabilities for exact versions; review embedded assets and transitive components; retain required notices. No new dependency or license decision authorized.
- Confirm creator and publisher authority, AI generation entitlement evidence, third-party inputs and original/master asset archives privately. Keep contracts, receipts and sensitive prompts outside public repositories.
- Screen EPS/Eden Practical Solutions and Eden Comms names/designs in intended territories and related goods/services before distribution; not searched in this checkpoint. No trademark clearance.
- Verify actual release icon exports, physical artwork and approved marketing screenshots; no new assets generated here.

All material rights questions remain open. Security charter, physical acceptance, signer recovery, durable artifact archive, exact data disclosures and owner approval remain independent mandatory gates.

## EC-I12E — Preliminary product-name screen (2026-11-30)
Owner prefers the exact product name **Eden Comms**, not Eden Communications. Retain as working name; do not expand it into a formal company name or assume clearance. Current app_name resource and Gradle label already use Eden Comms (isolated Preview adds Preview); preserve applicationId com.edenpractical.comms, signer and upgrade continuity. Publisher attribution must follow hub brand standard; no new corporate identity or logo approved here.

Preliminary public web screen, not comprehensive legal clearance:
- US strategic PR firm: https://edencommunications.com/about (different primary services).
- UK telecom/connectivity/security provider: https://edencomms.co.uk/ (similar short name/domain and potentially related services; material screening lead).
- EDENCOMM US serial 76225312, reported abandoned April 5, 2002: https://furm.com/trademarks/edencomm-76225312 .
- EDEN US serial 88292601, messaging/voice related, reported abandoned March 21, 2022: https://furm.com/trademarks/eden-88292601 . Third-party statuses require official confirmation.

Abbreviation, publisher attribution and abandoned applications do not establish availability or eliminate common-law confusion. Before distribution, search official USPTO live/pending and historical records (including EDEN COMMS, EDENCOMM, EDENCOM, EDEN COMMUNICATIONS and EDEN for related software/services), relevant state/common-law/app-store uses and intended foreign territories; review classes 9, 38 and 42 as appropriate, not exclusive filters. Verify status/owners and actual marketplace use; consult qualified trademark counsel for material overlaps, particularly before filing or expansion. https://www.uspto.gov/trademarks/search/comprehensive-clearance-search-similar-trademarks . No final name clearance, registration, rebrand, territory expansion or release authorized.
