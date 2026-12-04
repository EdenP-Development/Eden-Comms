# EC-I17O-C — Internal 10159 acceptance (2026-12-04 UTC)

Candidate source 6da50066e62f507eae091da897ea153165f269ff. Package com.edenpractical.comms; version 0.2.12-internal-10159. APK SHA256 bba590a24fa11de2848f554a820eceff5981d0c6fd99fe9178df45fe380eeeb5. Certificate SHA256 dad2159585f8bc804c47de056bf8a2c2f546ad25893cb64e0448eb0cf8676d06.

All three archives independently downloaded, SHA256 matched, ZIP CRC clean:
| Evidence | Run | Artifact | Bytes | SHA256 |
|---|---|---|---:|---|
| Original signed APK | 47282388593 | 15815323964 | 16870136 | 9779a685b4eb73de0caf623d5b5caefe73394c3c9c79b5db0e7eb9538448ba23 |
| Exact visual/signature | 47289904195 | 15819902970 | 5982784 | 7f682b7dced24c428ed51c032774c91ecaed8c7ad137837d55ba82c3e27eef0b |
| Isolated instrumentation | 47289911177 | 15818653374 | 961 | dde7bbe6eb8557f675ce5a8d9256e831bc7c73801956e66aad35f4914f9cd9cf |

Original archive expires Dec 11 06:36:23 UTC; visual 07:39:48 UTC; instrumentation 07:35:37 UTC same date. Durable private archive and independent restore pending. Preserve historical 10143.

SDK apksigner v2/v3 verified, one RSA 3072-bit signer matches pin and historical receipt. Exact APK bytes independently hashed. Visual summary PASS, 40 PNGs, dimensions verified, contact sheet reviewed, no obvious new visual regression at contact-sheet scale. Harness commit f674ef308b0dfef79e70331d1997430a2b6540a6. Instrumentation receipt PASS all 38 cases, source matches, isolated preview package and disposable signer, versions 200001/200002; not an exact private APK upgrade. QA branch qa/ec-i17o-10159 head b044a15317b7d2b234599ae8be2c6db226db8ae3. Main integrated CI 47282388573 and identity instrumentation 47282388635 passed. Patched Guava 33.7.2-android; prior 142-coordinate OSV scan zero matches, not exhaustive security assurance.

Disposition: automated emulator acceptance passed; prospective physical candidate pending durable archival, registry and field documentation reconciliation. Physical 0/54; actual private signer upgrade on devices, radio, accessibility, independent security, exact licensing and owner release authorization remain open. NO-SHIP. No runtime modification or new signing requested.
