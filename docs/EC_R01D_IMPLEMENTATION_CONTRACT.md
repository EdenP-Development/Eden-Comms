# EC-R01-D4F implementation contract

Draft branch only. Bluetooth Classic proposed first; no runtime authorization. Current evidence: 25 policy test methods CI 49332718758 success, 628 prerequisite combinations across individual policies; six additional concurrency methods at 884a855890f522bd2fe08328822e7cbe9a447e9b, CI 49334070535 pending at checkpoint. Repeated synthetic JVM races do not establish Android scheduling, resource cleanup or real authorization.

## Required implementation sequence
1. Verify latest CI and inspect actual failing tests if any. Preserve frozen 10159 and record baseline physical results using existing 54-case matrix. Nominate a separate cumulative convenience candidate only through existing approval/identity/upgrade process; qualify foreground options with the 51-row supplement.
2. Pin source and review current platform requirements, security/protocol and ownership boundaries. Keep existing Activity teardown unchanged until replacement owner is verified. No inferred eligibility from boolean rehearsal inputs.
3. Design single serialized owner with generation-scoped callbacks, real authenticated channel ownership and cancellation acknowledgments. Separate discovery/initial approval from verified session retention; no duplicated socket or keys in intents. Ensure termination invalidates admission synchronously before asynchronous cleanup.
4. Prove real microphone and pending floor release before handing off; stop on incomplete release. A foreground return must not grant floor or microphone permission by itself. Confirm service promotion and actual notification controls; reject missing eligibility and visibility. Avoid conflating posted notification with guaranteed visibility.
5. Introduce debug-only non-exported service only after prerequisites. Explicitly review manifest permission diff, immutable session-fenced actions, process death, timeout, OS Stop, revocation and service destruction. No auto restart, background discovery, background transmit or persisted authorization.
6. Qualify physical Bluetooth first, including screen-off audio focus, routing, interruption, power and OEM behavior, both device roles, failure/return races and notification Stop. Extend other transports separately only on evidence.

## Open design gaps
- Actual RFCOMM/controller Activity callback decoupling and authenticated resource lifetime.
- Real audio release acknowledgment and thread ordering; synthetic synchronization does not prove hardware teardown.
- Service promotion versus owner transfer and stop completion; process-death recovery is not a continuation.
- Notification visibility limitations and service eligibility across OS/device variants.
- Receive audio routing, focus, calls, expiry and bounded protocol maintenance.
- Independent security/protocol review, physical acceptance, release readiness and explicit approval.

## Disposition
Architecture rehearsal is sufficient for planning, not runtime acceptance. Avoid more redundant synthetic scaffolding absent a concrete gap. Next concrete dependency is physical baseline evidence and a separately authorized foreground convenience candidate; if unavailable, work on existing release evidence gaps rather than weaken lifecycle safeguards. No new signing or release.
