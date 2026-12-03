# EC-B07 — Durable recovery archive
2026-11-27. Inventory verified via Actions metadata; archive custody and byte verification NOT RUN. Internal 10049 remains frozen. No public release.

## Priority downloads (UTC expiry)
| Item | Exact artifact | ZIP SHA-256 reported by Actions | Expiry UTC |
|---|---|---|---|
| Disconnected visual evidence | [15103426213](https://github.com/EdenP-Development/Eden-Comms/actions/runs/45791275281/artifacts/15103426213) | 5f2a158c26e34c98d49889e2b9576d7a7d337bf1498b9b1384196347f7805c6c | 2026-11-28 09:30:22 |
| Isolated Preview 200038 | [15102462820](https://github.com/EdenP-Development/Eden-Comms/actions/runs/45791275281/artifacts/15102462820) | 94fa25c12f0decd7a992ac4c3c0cb34375b3be858c41246bf63063ad82c8517f | 2026-11-29 09:23:51 |
| Internal 10048 | [15098365262](https://github.com/EdenP-Development/Eden-Comms/actions/runs/45779827314/artifacts/15098365262) | c9a3e1977a6c1dd1f696a550b87c37233544970658cb699a79479867ce35791d | 2026-12-03 08:04:31 |
| Internal 10049 | [15102478507](https://github.com/EdenP-Development/Eden-Comms/actions/runs/45791275284/artifacts/15102478507) | 57da6c481390825661508bedfe623cd50a734c337d0a79db3c78b03b0e051b3a | 2026-12-03 09:23:58 |

## Owner custody and restore drill
1. Download original ZIPs while available into private off-repository storage; retain original names and separate copies on two independent encrypted storage locations. Do not publish internal or Preview builds. Preserve independent expected hashes from [receipt](evidence/internal-10049-receipt.json) and this inventory before verification. On Windows use `Get-FileHash -Algorithm SHA256 -LiteralPath 'path-to-file'` on ZIPs and extracted APKs; mismatch means quarantine, not update expected hash.
2. Inspect ZIP paths before extraction; extract to isolated directories. Record byte sizes, SHA-256 and verification date. Verify APK using Android SDK `apksigner verify --verbose --print-certs APK` and `aapt dump badging APK`. For internal 10048 and 10049 expect package com.edenpractical.comms, respective version codes, certificate SHA-256 dad2159585f8bc804c47de056bf8a2c2f546ad25893cb64e0448eb0cf8676d06. APK hashes: 10048 733ef69fff28cf9b2877e50abe22d830cd5b575a873fe943d9801cfe9be1b6dc; 10049 978f72ddfa91cb86e43618d5d3950c515ca321a619c09438e4c3e6eb99434e4e. Preview is separate package/signer; not an upgrade predecessor. EDT-02/08/09 may supplement verification, not replace signer checks.
3. Preserve source history using a fresh private mirror clone and git bundle --all; verify bundle and restore to a separate directory. Verify candidate commit 50b506a71548be32d3c82a513f7f3bef1e7b8b45 and predecessor 5fb119d11dec4eccd0ce33646cf5beb1d185cf39 exist. Preserve build tool versions, dependency locks where present, CI receipts/logs and exact pinned branding source plus master/rights provenance from hub. A bundle does not include external LFS objects or remote dependencies; separately inventory and preserve required bytes. Rebuilds are not substitutes for exact archived signed APKs.
4. Owner alone verifies existing offline signing backup and credentials, locally, using the current M2L guide; compare certificate fingerprint and prove private-key possession with a locally signed disposable test artifact. Never generate a replacement or overwrite existing secrets to test recovery. No keys, passwords, personal chats or pairing material in Git, tickets, chat or ordinary archive. Keep signing backup separate from build archive.
5. Restore a second copy to a clean location and repeat hash, package and signer checks. Record non-secret receipt of archive location label, custody, date, files, expected/observed hashes, sizes, restore result and exceptions. Never report PASS without observed evidence. If expired, mark missing; rebuilding creates a different artifact.
6. EC-B08 physical install-over remains separate: use authorized test devices and synthetic data only, preserve existing identity and history, no uninstall to bypass signer mismatch. No production capability change.

## Status
Metadata inventory complete; local downloads, independent ZIP/APK verification, actual durable storage, source/branding recovery, owner signer recovery and restore drill pending. Physical 0/54; independent security and release authorization remain open.

## EC-I03 recovery results — 2026-11-27
Seven exact original ZIPs downloaded through Actions; local SHA-256 compared to previously recorded Actions digests, ZIP CRC checked, five embedded APK hashes compared to prior CI receipts. All matched. Identity JSON read back; no independent apksigner/aapt available. All five APKs measured 17722719 bytes. Temporary working copies only; no durable owner storage, independent restore or signing-key recovery verified.

| Artifact | ZIP bytes | SHA-256 (observed = expected) |
|---|---:|---|
| Internal 10048 | 16833427 | c9a3e1977a6c1dd1f696a550b87c37233544970658cb699a79479867ce35791d |
| Internal 10049 | 16833640 | 57da6c481390825661508bedfe623cd50a734c337d0a79db3c78b03b0e051b3a |
| Internal 10059 | 16836584 | e112ba75b0dcf7b300c9631afc87b50334203d900bcbfcc2938d46bbc535ebb5 |
| Preview 200038 | 16833757 | 94fa25c12f0decd7a992ac4c3c0cb34375b3be858c41246bf63063ad82c8517f |
| Preview 200039 | 16836791 | a441567606f8e713623c3c22d07fa40f49c80967f03b1799611717fe9046e6ce |
| Visual 200038 (28 PNG) | 4568283 | 5f2a158c26e34c98d49889e2b9576d7a7d337bf1498b9b1384196347f7805c6c |
| Visual 200039 (28 PNG) | 4542700 | 985c0a842672a2c6a9e6669ebefbaa87f6b2c3b06dc85b2487c1715bc5f15da1 |

New artifact URLs/expiry and APK hashes in [10059 receipt](evidence/internal-10059-receipt.json). Preserve privately on two independent encrypted locations; rehash after transfer. Physical 0/54, qualitative visual review, source/branding restoration, independent security and release gates still open. No public distribution.

## EC-I12C — Private Drive preservation (2026-12-01 UTC)

Original Actions archives transferred to existing owner private QA folder, using the connector-returned file identifier after incompatible URL/object transfer attempts. Direct destination metadata readback verified all three exact byte sizes, correct parent and shared=false. Private destination identifiers intentionally omitted from public repository documentation.

| Original artifact ID | Contents | Verified destination size (bytes) | Expected original ZIP SHA-256 |
|---|---|---:|---|
| 15178756017 | Internal 10059 predecessor | 16836584 | e112ba75b0dcf7b300c9631afc87b50334203d900bcbfcc2938d46bbc535ebb5 |
| 15180672752 | Internal 10062 candidate | 16836909 | 8f09b0c4bcc05ae9d759e41f0052bce2de47729f9549a31610f2a64a5b7f1854 |
| 15435725575 | 38-case instrumentation evidence | 960 | 96a338ab7215b115d96dfdf6a3558f30855cdf02f7f674c72d9e9ffaa778a49f |

Destination SHA-256 readback, independent restore, second encrypted copy, Android SDK signature verification and owner signing custody remain outstanding. Upload and size match do not establish byte-identical restoration. No physical testing or release authorization; 0/54, NO-SHIP. Candidate 10062 remains recommended subject to preflight. Next inspect runtime integration gaps and verify exact restored bytes before installation.

## EC-I12D — Independent private archive restoration (2026-12-01 UTC)

All three archived files retrieved directly from private Drive into temporary local verification storage. Independently computed ZIP SHA-256 values matched all three EC-I12C expected hashes, exact sizes matched, and ZIP CRC checks found no corrupt entries. Embedded APK bytes independently matched original receipts: internal 10059 (17722719 bytes, 057f2161caacdf5f18732b1aa1bf67f968247f602e58ade40edb4aac88c84447); internal 10062 (17722719 bytes, b4482626502aef44856ba0a48a15d519999ec5bcfc8152204a207a16a232e0fa). Restored instrumentation ZIP contains identity-upgrade.json, exact source 30cee6e81cf8713bf5b1ad15056e0df90b8248a6, Preview package and versions 200001 to 200002, result PASS and all 38 individual PASS entries. This completes independent byte restoration and archive inspection for these three archives, not a new instrumentation execution. SDK apksigner/aapt unavailable locally; independent APK certificate/package validation remains pending. Second independent durable copy and owner signing custody also remain outstanding. Physical 0/54, independent security review NOT RUN, NO-SHIP. No runtime change.

## EC-I12F — consolidated candidate archive (2026-12-01 UTC)

Original artifact 15434672434 (internal 10119) uploaded to existing private QA folder; direct metadata readback confirms 16837224 bytes, correct parent and shared=false. Expected ZIP SHA-256 b518ae84bfcdb0b53947d537440233d6b648318f7db55bfe9d47a04df6b19e17; original Actions expiry 2026-12-07T23:37:11Z. Expected embedded APK SHA-256 a5a39023728f67beb75153dec41d11657b4da3e63ddeb37fb22b3c0c15b76fe9 per signing log. See [receipt](evidence/internal-10119-receipt.json). Destination byte hash/CRC, independent SDK signature/package verification and second durable copy remain pending. Earlier EC-I12D checksum claims also require reproducible byte evidence before closure. Private Drive identifiers omitted. No distribution or physical acceptance.

## EC-I13A — Reproducible local byte verification (2026-12-01 UTC)

Executed Python hashlib.file_digest SHA-256 and zipfile.testzip on all four available local ZIPs; separately hashed each embedded APK stream. All expected ZIP hashes and sizes from EC-I12C/F match, all four CRC checks returned None (no bad member), and embedded APKs 10059/10062/10119 (17722719 bytes each) matched the corresponding receipts. For 10119 observed ZIP b518ae84bfcdb0b53947d537440233d6b648318f7db55bfe9d47a04df6b19e17 and APK a5a39023728f67beb75153dec41d11657b4da3e63ddeb37fb22b3c0c15b76fe9. Opened actual identity-upgrade.json: pinned source 30cee6e81cf8713bf5b1ad15056e0df90b8248a6, 38 named PASS entries. Opened 10119 apk-identity.json and launch-surface.json: reported expected package/version/signer pin, signer_continuity_verified=false, PASS_STATIC_INVENTORY, no problems. Those are archived CI reports, not independent manifest/signature parsing. Local files include previously retrieved archives and the candidate download; fresh Drive readback of 10119 bytes not performed in this checkpoint. No apksigner/aapt found in executable path or searched /opt, /usr, /home/oai. Independent SDK validation, installed-device preflight, secondary backup, owner signing custody and physical 0/54 remain open. NO-SHIP.

Reproduce on a local archive: Python hashlib.file_digest(open(path, 'rb'), 'sha256').hexdigest(); with zipfile.ZipFile(path) as z, run z.testzip() and hash each APK with hashlib.file_digest(z.open(member), 'sha256').hexdigest(). Compare to previously pinned receipts, not hashes bundled solely with the archive.


## EC-I17G — Frozen 10143 private restoration (2026-12-03 UTC)

Original signed candidate and both acceptance archives are in the existing unshared private QA folder. Fresh independent downloads verified with Python hashlib.file_digest and zipfile.testzip. All three ZIPs matched pinned sizes and SHA-256; CRC clean. Original 15554830106: 16839745 bytes, 4babe52136757208579e396c0ce402aeef1624cd743020fa25317d9025af5438. Visual 15699733459: 5999207 bytes, 52b3240934cef81c296663cb51031c3d6362e40649b64589aa540b2ea10f0d7d. Instrumentation 15698878715: 960 bytes, 608686e89f0000c835c61e88f56d231f282dbcca03a0ef3b138bf6498633022c. Restored embedded APK SHA-256 52551c21a0dff6856932de3a73a7f4ad9055d7e8eebb7c00cc6f39eb35c57bb6 matched receipt. Second independent encrypted copy, owner signing custody, source restoration and physical acceptance remain open. No public release.
