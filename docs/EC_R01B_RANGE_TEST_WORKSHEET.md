# EC-R01-B — Optional range characterization worksheet

2026-12-05 UTC. Preparation only. Frozen internal 10159, source 6da50066e62f507eae091da897ea153165f269ff. No measured range or physical pass claimed. Complete stationary basic pairing/text/voice qualification first. Existing [54-case matrix](TWO_PHONE_ACCEPTANCE_MATRIX.md) remains authoritative; this worksheet is supplementary, not a Beta 1 gate. See [roadmap](EC_ROADMAP_01_USER_CONTROLLED_CAPABILITIES.md).

## Setup

Record date, build, Phone A/B model and Android version, environment, estimated distance method, transport, cellular-data/WAN state, obstacles, and whether each phone is held or mounted. Do not record serials, MAC/IP addresses, QR contents, location coordinates, real messages or audio. Use harmless test content. Keep emergency calling available. Both participants stationary; do not conduct driver-operated or public-road separation tests.

## Procedure

1. Establish fresh verified session with both approvals at close range. Confirm bidirectional text and audible speech.
2. For Bluetooth Classic or Wi-Fi Direct, increase separation only along a safe stationary test area; stop if unsafe or connection is lost. No target distance is mandatory.
3. At each practical distance send three distinct harmless text messages in each direction, record received and peer-app ACK counts, and attempt three short PTT transmissions each direction. Record actual intelligible speech, not counters alone. Do not treat app ACK as human read.
4. Classify both work (all attempts received/acknowledged and intelligible), text only (text works but voice does not), unstable (intermittent link or delivery), no link, or not tested. Record exact deviations and repeat borderline distance if safe.
5. On link loss record visible state, alert behavior, mic shutdown and whether fresh bilateral pairing is required when close again. Do not bypass authentication or silently reconnect.
6. Repeat separately indoors and in parked vehicles if practical. For LAN measure coverage rather than direct radio range: powered router/access points, peer traffic allowed, WAN disconnected only if safe and authorized. For carrier-independent test use inactive SIM or disable mobile data; do not disable emergency access.

## Direct range results (copy per transport/environment)

Transport: ___ | Environment: ___ | Device/OS A: ___ | Device/OS B: ___ | Cellular data: ___ | WAN: ___

| Approx ft | Text A→B received/ACK /3 | Text B→A received/ACK /3 | Audible A→B /3 | Audible B→A /3 | Outcome / notes |
|---:|---|---|---|---|---|
| 10 | — | — | — | — | NOT TESTED |
| 25 | — | — | — | — | NOT TESTED |
| 50 | — | — | — | — | NOT TESTED |
| 75 | — | — | — | — | NOT TESTED |
| 100 | — | — | — | — | NOT TESTED |
| 150 | — | — | — | — | NOT TESTED |
| 200 | — | — | — | — | NOT TESTED |
| 300 | — | — | — | — | NOT TESTED |
| 400 | — | — | — | — | NOT TESTED |
| 500 | — | — | — | — | NOT TESTED |

## Supplemental scenarios

| Scenario | Observed result | Notes |
|---|---|---|
| Same-room baseline | NOT TESTED | |
| Indoor walls/floors | NOT TESTED | |
| Parked vehicle doors closed | NOT TESTED | |
| No cellular data / inactive SIM | NOT TESTED | |
| LAN without WAN | NOT TESTED | |
| Link loss and microphone stop | NOT TESTED | |
| Fresh verified session after returning to range | NOT TESTED | |

Record the farthest distance tested with all bidirectional attempts successful, first unreliable distance if observed, and repeatability. Do not report a maximum range if the test ended before link loss. Results apply only to tested device/environment combinations. No guarantee, emergency reliability or moving-vehicle claims. Physical 0/54 at preparation; no runtime change or signing requested.
