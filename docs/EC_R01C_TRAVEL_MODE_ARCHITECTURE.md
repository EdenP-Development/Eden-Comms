# EC-R01-C — Travel Mode architecture and platform feasibility

2026-12-05 UTC. Design proposal only, no implementation authorization. Owner doctrine: privacy by default, capability by choice. Internal 10159 remains frozen. Stationary physical qualification 0/54. See EC_ROADMAP_01_USER_CONTROLLED_CAPABILITIES.md.

## Proposed phased architecture

C1: session-scoped audible loss alert and keep-awake, opt-in, no new microphone capability. Keep-awake uses activity window flag, cleared on exit; no persistent wake lock assumption.
C2: receive-only background session prototype after stationary acceptance. A single explicit session owner must coordinate transport, authenticated channel, audio playback and lifecycle; activity observes state rather than owning duplicate sockets. Start only while visible and after explicit opt-in and mutual session approval. Evaluate connectedDevice FGS eligibility per transport and mediaPlayback for actual playback; do not declare unrelated types or use silent playback to keep alive. INTERNET alone does not satisfy connectedDevice type prerequisites. No boot start, silent restart, hidden discovery, new peer admission or reconnect. Notification exposes state and Stop, no private content. If notification visibility cannot meet project transparency requirements, decline background mode.
C3: separate headset and physical PTT prototype. AudioManager.setCommunicationDevice on API 31+ where supported; confirm applied route, clear on teardown, test calls/audio focus/route loss. Older API fallback requires separate verification. Generic headset media buttons are not guaranteed dedicated PTT or reliable down/up events; never map arbitrary media events to microphone activation. Foreground-only transmit initially. Background microphone is a distinct later reviewed capability, requires appropriate FGS type/permission, explicit action and authenticated floor grant; cannot assume background service startup allowed. Never capture continuously.

## State and safety contract

OFF -> foreground verified session -> explicit optional receive authorization -> eligible visible service -> receive-only background -> return foreground or STOP. Stop on link loss, revoked consent/permission, expiry, process termination, OS stop or explicit disconnect. No persisted authorization after restart. On background transition stop mic and pending floor requests before preserving receive-only link. No automatic fallback to unauthorized audio route; stop/prompt when route unavailable. Local alerts must distinguish link loss from peer availability; no claim of guaranteed delivery. Configure while parked; passenger-operated moving tests only after stationary and parked-vehicle results. Not a driving safety or emergency service.

## Acceptance before any new implementation is nominated

Default off and ordinary lifecycle unchanged; authorization separate from preferences; permission denial; foreground service launch/type failures; lock/unlock; notification denied; OS stop; process death; screen wake teardown; peer loss; no mic from receive/reconnect; audio focus/call interruption; headset removal; no stale floor; no external traffic; actual battery and OEM behavior; accessible stop controls. Reuse existing 54-case baseline and add scoped cases on separate candidate. No production capability activation. Independent security review remains mandatory.

## Official platform references reviewed

- https://developer.android.com/develop/background-work/services/fgs/service-types — Android 14+ service types, connectedDevice prerequisites, mediaPlayback, microphone while-in-use restriction.
- https://developer.android.com/about/versions/15/changes/foreground-service-types — boot restrictions.
- https://developer.android.com/develop/connectivity/telecom/voip-app/api-updates — communication routing.
- https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-manager — modern headset routing.
- https://developer.android.com/media/legacy/media-buttons — media button routing, not guaranteed PTT.

Platform references establish API feasibility, not Eden Comms compatibility or store approval. Proposed sequencing, actual architecture/source audit and physical validation pending. No runtime change, new permissions, signing or release. NO-SHIP.

## EC-R01-C5 — frozen source compatibility audit (2026-12-05 UTC)

Inspected source at 6da50066e62f507eae091da897ea153165f269ff. Main docs CI 47586880145 passed.

- LAN LocalPairingTestScreen.kt: composition-scoped View.keepScreenOn controlled by PairingScreenAwakePolicy, cleared on disposal; existing policy automatically keeps screen on in QR, connecting, approval and demo stages. Existing tests assert these defaults. Future user-controlled conversation wake must explicitly reconcile this existing default; preserve QR behavior unless separately approved. Existing ON_STOP logic cancels attempts and ends live session; LanDemoSession callbacks guarded by attempt version. Do not weaken these gates.
- Bluetooth DebugBluetoothDiscoveryActivity.kt: Activity owns local voice/privacy and discovery state; onStop clears foreground, stops hardware and link state; onDestroy closes resources. DebugBluetoothFutureOwnedSession is not evidence of live integration.
- Wi-Fi Direct DebugWifiDirectDiscoveryActivity.kt and DebugWifiDirectGroupHostActivity.kt: onStop stops target controller or closes verified TCP session, clears chat/privacy and receiver state. onDestroy disables voice/disposes privacy. Service migration must preserve actual group ownership/cleanup and stale callback admission.
- DebugNearbyVoiceOwner.kt shares audio implementation for Bluetooth/P2P with permission and floor checks. DebugSessionAudioOwner.kt synchronizes LAN audio teardown ownership to reject stale close callbacks. DebugSessionTeardownPolicy permits only CLOSE/DECLINE after ending; no general outgoing admission. Reuse these boundaries, not parallel audio owners.
- Main and debug manifests contain no foreground service declarations or FGS permissions. Main retains restricted release surface; debug radio/mic permissions are contextual. No production service permission change authorized.

### Smallest justified future increment

Start with pure session-convenience policy and tests, then isolated debug-only UI integration after actual baseline physical evidence. Session-scoped conversation wake opt-in (default off) must distinguish existing QR wake behavior; explicit choice, clear on exit/revocation, no background wake lock. Audible loss alert opt-in must be bound to current verified session and fire once on unexpected terminal loss, never on ordinary user disconnect, declined pairing, stale callback, or initial discovery. No new socket, microphone, permission or foreground service. Validate accessibility and actual tone routing; no claim of reliable warning.

Background receiving requires separate redesign of Activity/composition ownership, notification transparency, transport-specific service eligibility, stop/revoke and mic floor cancellation; not a small toggle. Defer until foreground baseline and convenience behavior verified. Preserve frozen 10159 and existing 54-case matrix. No runtime changes in C5, physical 0/54, NO-SHIP.
