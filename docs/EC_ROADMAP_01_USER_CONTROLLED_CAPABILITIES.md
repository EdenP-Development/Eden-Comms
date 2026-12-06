# EC-ROADMAP-01 — User-controlled capability expansion

2026-12-05 UTC. Owner agreed design direction: privacy by default, capability by choice. Owner reports positive first impressions of internal 10159; two-phone testing has not yet occurred. This is a future design roadmap, not implementation or release authorization. Existing Privacy and Security Charter and release gates remain normative.

## Commander's intent

Enable useful nearby communication without requiring subscriptions, cellular service, accounts or external messaging servers. Optional functionality must be understandable, explicitly chosen, visibly active only for its intended purpose, and immediately revocable. Saved preferences are not session authorization; OS permission alone is not authorization. Both participants retain control of their devices.

## Capability lifecycle

Default off -> explain purpose, permissions, risks and battery impact -> explicit user choice -> required OS permission and verified peer/session approvals -> scoped activation -> visible operating state -> revoke/stop/expire -> release resources. Fail closed on denial, identity mismatch, lost authorization or stale session. No hidden scan, continuous microphone, plaintext fallback, silent reconnect or bypass of fresh bilateral verification. Background receiving does not authorize background microphone capture. Preserve retention limits and existing privacy protections. For any future change to normative foreground-only behavior, document and review the threat model, platform lifecycle, consent and teardown before implementation.

## Staged roadmap (proposed sequencing)

| ID | Scope | Gate |
|---|---|---|
| EC-R01-A | Stationary two-phone qualification of frozen 10159 | Existing 54 cases; actual text and audible speech, no inferred pass |
| EC-R01-B | Range characterization | Separate optional worksheet: Bluetooth Classic, Wi-Fi Direct, LAN coverage; no carrier/WAN where applicable; device/OS/environment, distance, text ACK, audible speech, disconnect/reconnect; no guaranteed range |
| EC-R01-C | Travel Mode UX and threat model | Simplified session controls; audible link alerts; opt-in keep-awake and receive-only background concept; passenger-operated tests or parked vehicles first |
| EC-R01-D | Controlled capability prototype | Separate branch/build after baseline physical evidence; contextual permissions, visible foreground service if required, explicit revocation and fail-closed teardown; Android version/OEM restrictions reviewed |
| EC-R01-E | Physical PTT and headset exploration | Supported hardware and platform APIs verified; no promise generic headset buttons work; no driver touchscreen interaction; no microphone until authorized floor and explicit action |
| EC-R01-F | Future transport/group exploration | Local hotspot, group communication and consenting relay/mesh evaluated separately; no implicit expansion of trust or automatic routing of private content |

Travel Mode is a proposed future milestone, not a Beta 1 blocker. Towing and separate-vehicle travel are owner use cases; communication is supplementary, not a substitute for safe driving, visual checks or emergency services. Configure while parked, use passengers for moving tests; do not deliberately separate vehicles or perform distracting tests on public roads. No emergency reliability or walkie-talkie range claims.

## Range worksheet (optional, not counted in 54-case matrix)

Use the [repeatable range test worksheet](EC_R01B_RANGE_TEST_WORKSHEET.md) for bidirectional sample counts, parked-vehicle and carrier/WAN-free checks. Roadmap documentation CI 47586216031 passed.

Stationary outdoor line-of-sight distance steps (feet): 10, 25, 50, 75, 100, 150, 200, 300, 400, 500 only when safe and practical. Stop at unsafe conditions or link loss; no need to reach maximum. Test both directions for text and speech; record both work / text only / unstable / no link / not tested. Record transport, device models/OS, obstacles, network setup, approximate distance and repeatability. Indoors and parked vehicles as separate environments. Use synthetic content, no QR/identifiers/audio recordings in shared notes. For carrier-free test disable mobile data or use inactive SIM and verify local link; for WAN-free LAN retain powered router and permitted peer traffic. Do not disrupt emergency access. No measured results yet.

## Travel Mode architecture

See [EC-R01-C platform feasibility and lifecycle proposal](EC_R01C_TRAVEL_MODE_ARCHITECTURE.md). No implementation yet; stationary physical baseline remains prerequisite.

## Acceptance for future opt-in implementation

Prove default inactive; explanation before permission; independent consent; denial/revocation; no mic activation from receiving or reconnect; stop after disconnect, timeout, app termination or revoked permission; visible notification when background service active; battery and lifecycle behavior; Android restrictions; no new external traffic; accessible controls; explicit negative cases and real-device verification. Maintain independent security and release gates.

## Current disposition

Internal 10159 frozen at source 6da50066e62f507eae091da897ea153165f269ff. Owner first impression positive, not formal acceptance. Physical 0/54. No runtime changes, new permissions, production capability activation, automatic reconnect or signing requested. NO-SHIP.
