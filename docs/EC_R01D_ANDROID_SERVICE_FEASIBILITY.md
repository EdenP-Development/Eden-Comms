# EC-R01-D4 — Android service feasibility

Architecture only. Existing targetSdk 36, minSdk 26; existing experimental Bluetooth path requires API 31+ and granted BLUETOOTH_CONNECT. Source checkpoint a0e453d95ca971dd06d3c59d2c762a74c6c68d00, CI 49209439061 success. D3 nine JVM tests cover 32 handoff combinations and four return combinations. No actual service or permission implementation.

## Proposed Bluetooth-only first increment
Use a non-exported debug-only connectedDevice foreground service, subject to physical baseline/convenience acceptance and separate implementation approval. Candidate manifest additions: FOREGROUND_SERVICE, FOREGROUND_SERVICE_CONNECTED_DEVICE, POST_NOTIFICATIONS (runtime on API 33+). Existing BLUETOOTH_CONNECT grant required for actual Bluetooth path; do not request scanning/advertising merely to retain an existing link. API 26–30 existing Bluetooth capability limitations remain unchanged. Do not add microphone, dataSync, remoteMessaging or mediaPlayback type merely to sustain a connection. Actual received speech playback and audio focus must be separately validated against Android requirements; do not use silent playback.

## Admission and lifecycle
- User explicitly enables receive-only on visible verified conversation, before leaving Activity. Start service while visible; confirm promotion and notification before handoff. Handle foreground start denial, missing type/permission and promotion timeout; no automatic retry or restart.
- Android 13+ does not require notification permission to launch FGS, but denial hides drawer notification. Eden policy requires notification permission and enabled channel/app notifications; if unavailable decline receive-only. Ongoing notification is not a guarantee of nondismissibility or uninterrupted visibility. Recheck transparency, terminate on loss of required visibility; investigate platform limitations before claiming enforcement.
- Notification: generic local receive-only status, Open and Stop; no peer identity, text, keys or audio content. Explicit immutable session-fenced pending intents, no implicit exported receiver. START_NOT_STICKY proposed; no boot or background resurrection. OS Task Manager stop may kill entire process without callbacks; do not rely on onDestroy for proof of cleanup.
- Mic and pending floor release must finish before receive-only; do not copy secrets through Intent or save authorization. One authenticated transport owner, no silent reconnect/discovery. Return foreground requires revalidation and existing floor/permission checks.
- Target 35+ audio focus requires top app or running FGS. Evaluate actual received speech, focus denial/loss, headset removal and calls. Android 17/API 37 background audio hardening is an explicit forward-compatibility review item; no opt-out planned.
- No claim of guaranteed runtime, screen-off range, store approval or emergency suitability.

## Official references reviewed
https://developer.android.com/develop/background-work/services/fgs/service-types
https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
https://developer.android.com/develop/background-work/services/fgs/launch
https://developer.android.com/develop/ui/compose/notifications/notification-permission
https://developer.android.com/develop/background-work/services/fgs/handle-user-stopping
https://developer.android.com/media/optimize/audio-focus
https://developer.android.com/about/versions/17/changes/bg-audio

## Next
Test-source-only service admission and lifecycle failure scenarios, including notification denial and stale Stop actions. Do not implement real foreground service, modify manifests or relax existing Activity teardown until physical gates are met. Frozen internal 10159 unchanged.
