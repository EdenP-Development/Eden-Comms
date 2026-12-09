# EC-R01-D0 — Receive-only background ownership design

Status: architecture only; implementation held pending physical baseline and foreground convenience acceptance. No new permissions, service, transport ownership changes, signing or release authorization. See EC_R01C_TRAVEL_MODE_ARCHITECTURE.md.

## Proposed ownership protocol
1. Default foreground-only. Existing activity/composition teardown remains authoritative.
2. A separately approved future candidate may expose an explicit per-session receive-only choice after bilateral verification. A preference is never authority.
3. Before any handoff, invalidate transmit admission, cancel pending floor, release microphone, and verify teardown completion. On failure terminate normally.
4. A single session owner must retain the authenticated channel and transport; UI observes it. Do not create a second socket, copy keys into an Intent, persist authorization, or weaken current stop rules before ownership migration is qualified.
5. Start an eligible foreground service only from visible UI, with applicable service type and notification visibility established. Any failed start or eligibility check terminates or retains foreground-only operation while still visible, without silent fallback.
6. Receive-only background state admits authenticated incoming traffic and necessary bounded protocol maintenance, never microphone activation, new peer admission, discovery, automatic reconnect or new floor requests.
7. Return to foreground does not itself grant transmit authority; existing current-session foreground and floor checks must be re-established.
8. Explicit Stop, loss, expiry, revocation, notification transparency failure or owner failure invalidates authority before releasing resources. No automatic restart.

## Design verification obligations
One owner and generation fence; no stale callbacks across handoff; mic release confirmed before background admission; stop during each transition; repeated stop idempotent; service launch failure; process death; notification permission and visibility; audio focus and route loss; transport-specific service eligibility and OEM limitations. Start with one transport only after physical gates, then extend separately. Transport selection not yet decided. No silent keepalive audio, background transmit, boot receiver or production permission change.

## Scope boundary
This document is a proposed design, not proof Android service eligibility or a working implementation. Current owner lifecycle is intentionally unchanged. Review platform rules again at implementation time. Frozen 10159 remains the physical baseline; C23 automated presentation evidence does not satisfy that baseline.
