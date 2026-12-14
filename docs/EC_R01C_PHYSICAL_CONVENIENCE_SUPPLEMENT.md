# EC-R01C physical convenience acceptance supplement

Status: prepared, not executed. Applies only to a future separately authorized cumulative internal candidate containing C22, not frozen internal 10159. Complete the baseline two-phone acceptance matrix first. Do not replace baseline evidence or install a disposable preview over persistent data.

## Setup
Two consenting adults, stationary devices, harmless test text/voice, known compatible package/signer/version, recorded Android versions, battery and notification settings. Test same Wi-Fi, Bluetooth Classic, and Wi-Fi Direct; alternate host/join roles and which phone enables an option. No emergency reliance or testing while driving. Record actual results independently for each phone and transport; mark not applicable or blocked with reason rather than pass by inference.

## Cases (repeat for each transport)
| ID | Action | Expected |
|---|---|---|
| C01 | Establish fresh bilaterally verified conversation | Both options off; no change on peer |
| C02 | Enable screen awake on A only; wait beyond configured screen timeout | A remains awake in conversation, B follows its own normal policy |
| C03 | Disable wake on A | Normal display timeout resumes |
| C04 | Enable alert on A only, leave B off | Independent local state |
| C05 | With normal ringer, audible notification volume, DND off, cause unexpected link loss using safe stationary separation or supported radio disable | A emits one short local tone if foreground and typed loss admitted; B with option off emits none |
| C06 | Repeat with A alert off | No tone |
| C07 | Repeat unexpected loss with silent mode | No tone |
| C08 | Repeat with vibrate mode | No tone |
| C09 | Repeat with Do Not Disturb active | No tone |
| C10 | Repeat with notification stream volume zero | No tone |
| C11 | Intentional local disconnect with both options on | No loss tone, wake cleared, mic/pending floor released |
| C12 | Intentional peer disconnect with options on | No loss tone, wake cleared |
| C13 | Background or leave conversation while enabled | Foreground authority ends under existing policy, no background mic or tone |
| C14 | Expiration or consent revocation, if safely reproducible | No loss tone; options cleared; no silent reconnect |
| C15 | Reconnect with fresh bilateral verification | Both options off; no stale callback or old pending alert |
| C16 | Switch Talk to Text and disconnect during a harmless test talk turn | Mic/pending floor released; no invisible transmission |
| C17 | Repeat abrupt failure and immediate reconnect | No duplicate or delayed tone in new session; no inherited wake |

For C05 distinguish peer silence/transport failure from deliberate disconnect; record actual observed cause and time-to-detection, not a promised latency. Where both radios or system controls behave differently, document actual platform behavior. Restore original notification and display settings. Do not force a destructive permission or data reset.

## Evidence
Record candidate SHA/version/signer, date, transport/role, device A/B, setting state, actual wake behavior, tone heard/count, termination reason when safely visible, result and sanitized notes. No real message bodies, keys, pairing codes or personal audio in evidence. 17 cases x 3 transport families = 51 primary rows, with role/phone repetitions separate. No cases marked executed by this document.

## Release boundary
Automated synthetic presentation qualification is not physical radio, audio, wakefulness, security or accessibility-service certification. Any failure blocks acceptance for its affected scope. No new signing, release or background service is authorized here.
