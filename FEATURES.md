# FlowerFriends Features

## What App Does

FlowerFriends is single-screen Android app for tracking personal relationships as "blooms."

App can:
- Surface a `Do now` inbox for blooms needing immediate attention.
- Show all blooms in garden grid, sorted by lowest health first.
- Add, edit, and delete blooms.
- Assign each bloom a flower sprite, relationship mode, and care cadence.
- Log interactions with optional notes.
- Plan future hangouts with date and note.
- Mark planned hangout as completed.
- Show recent interaction history for each bloom.
- Send daily reminder notifications.
- Suggest counting real phone calls as care when call log integration enabled.
- Check GitHub releases for app updates from settings.

## Bloom Model

Each bloom stores:
- Name.
- Flower type: Blue, Daffodil, Pink, Tulip, Purple, Daisy.
- Relationship mode: Nearby, Long-distance, Online, Mixed.
- Care cadence in total days.
- Computed health score from 0 to 100.
- Persistent friend note for context.
- Last chat date.
- Last in-person date.
- Optional planned date and plan note.
- Optional linked Android contact lookup key.
- Optional snooze-until date for reminders.

## Main UI Behavior

- Main screen is only app screen. Detail, editor, and settings all open as dialogs.
- App locked to portrait orientation.
- Header shows bloom count, overdue count, and "soon" count for near plans.
- `Do now` section surfaces up to 4 blooms that are overdue or have a plan due today/tomorrow.
- `Do now` rows support one-tap `Texted`, `Called`, `Plan`, and `Snooze`.
- Tapping bloom opens care dialog.
- Extra tile opens add dialog.
- Settings dialog controls reminders, reminder time, call-log integration, test notification, and update checks.
- Linked blooms get direct `Text`, `Call`, and `Open` contact actions inside care dialog.

## Adding And Editing Blooms

- Name required. Save disabled until name not blank.
- Contact picker can link Android contact. If bloom name empty, picked contact display name autofills name.
- Editor shows linked contact display name, plus phone number when available.
- If contacts permission is missing, linked-contact details/actions ask for permission instead of crashing.
- If contacts permission was denied and Android stops prompting, linked-contact UI sends user to app settings.
- Contact can be unlinked later.
- Relationship mode changes helper copy and health scoring model.
- Editor includes freeform friend note field for context that should persist with bloom.
- Care cadence can use presets or custom years/months/weeks/days stepper.
- Custom cadence converts to single `seeEveryDays` value using 365-day years and 30-day months.

## Care Logging

Water tab:
- Lets user log `Texted`, `Called`, `Sent meme`, or `Custom`.
- Every water action accepts optional note.
- `Texted` uses dedicated check-in path.
- Non-hangout interactions update `lastChattedAt`.

Fertilize tab:
- Shows last seen date.
- If no plan exists, user can save planned visit date and note.
- If plan exists, user can mark `We met` with optional note or clear plan.
- Completing hangout updates `lastInPersonAt` and clears saved plan.

Timeline:
- Shows only last 5 interactions for selected bloom.
- Notes persist per interaction.

Friend note:
- If saved, note shows in bloom detail dialog above care actions.
- Note is separate from per-interaction notes and plan notes.

## Health System

Health is not manual. App recalculates from recency and relationship mode.

Care bands:
- `thriving`: 75 to 100
- `steady`: 50 to under 75
- `dry`: 25 to under 50
- `needs care`: under 25

Important behavior:
- Blooms always re-scored against current date when loaded.
- Garden list sorted by health ascending after recalculation.
- Nearby blooms weight in-person most.
- Long-distance blooms weight calls/chats most.
- Online blooms treat digital contact as main rhythm.
- Mixed blooms accept either path.
- Logging `Hung out` affects in-person recency.
- Logging any other interaction affects chat recency.

## Flower State Rendering

Each flower type has 3 sprite states:
- Healthy sprite when health is 70 or higher.
- Mid sprite when health is 50 to under 70.
- Lowest sprite when health is under 50.

Tile behavior:
- Low-health blooms slightly shrink visually.
- Tile label shows care band, not raw score.

## Seed Data

On first launch with empty database, app auto-creates 4 sample blooms:
- Maya
- Jonah
- Rin
- Eli

No import flow. Sample data appears automatically only when local bloom table is empty.

## Reminders

Reminder settings:
- Disabled by default.
- Time choices only: 9:00, 14:00, 19:00 local time.
- Worker reschedules itself for next day after each run.

Reminder trigger rules:
- Notifications send only when reminders enabled.
- At most one reminder notification per day from scheduled worker.
- Reminder includes up to 3 blooms needing care.
- Bloom needs care if health band is `needs care`.
- Bloom also counts if planned date is tomorrow, even if health not low.
- Notification adds quick action plus `Snooze 3d`.

Reminder actions:
- `Logged check-in` marks primary bloom as check-in immediately from notification.
- `Snooze 3d` hides reminder prompts for that bloom until 3 days pass.
- `Do now` also has a direct `Snooze` action that uses same 3-day snooze behavior.
- Expired snoozes clear automatically before reminder checks.
- `Send now` in settings bypasses daily limit and fires immediate check without updating "already reminded today" state.

Priority behavior:
- If recent-call suggestion exists, notification copy switches to call suggestion instead of care-summary copy.

## Recent Call Integration

Optional integration uses Android call log plus contacts.

Behavior:
- Disabled by default.
- Needs both `READ_CALL_LOG` and `READ_CONTACTS`.
- Works only for blooms linked to contacts.
- Contact matching compares normalized phone numbers by last 8 digits.
- Only incoming/outgoing calls with duration greater than 0 count.
- First scan looks back 30 days.
- Later scans look back from last scan time minus 2 days.
- Suggestion skipped if same bloom already has chat logged today.
- Dismissed suggestion stored by unique bloom/timestamp key.

UI behavior:
- Header can show "Recent call with X" card.
- User can count call or dismiss it.
- Confirming suggestion logs `CALLED` interaction and refreshes health.

Notification-specific behavior:
- Notification "Count call" action does not log `CALLED`.
- It uses generic check-in path, so it updates chat recency but stores normal check-in behavior instead of explicit call interaction.

## Persistence And Local Storage

- Data stored locally in Room database `flower-blooms-v1.db`.
- Preferences stored in DataStore.
- Deleting bloom cascades and deletes its interactions.
- App backup/data extraction left enabled through Android backup config files.

## Meet Confirmation

Optional per-bloom feature for cryptographically verified in-person meetings.

Pairing:
- Each device has a persistent ECDSA signing keypair and device ID.
- Pairing is fully offline via QR exchange of public keys.
- One bloom pairs with one device (1:1 mapping for MVP).
- Pairing can be revoked, which also deletes verified meeting history for that bloom.

Meet confirmation flow:
- Paired blooms show a "Verify meet" button in the Fertilize tab.
- Tapping opens a dialog to generate and scan meet QR codes.
- Each device generates a rotating signed QR containing version, purpose, signer device ID, peer device ID, time bucket, nonce, and signature.
- Time bucket size is 30 seconds. Default allowed drift is 300 seconds (configurable).
- Both users must scan each other's QR locally during the same encounter.

Verification checks:
- Peer is paired.
- Signer device matches trusted peer.
- Peer device target matches local device.
- Signature is valid (ECDSA with SHA-256).
- Timestamp is within allowed drift.
- Nonce has not been used before.

On successful verification:
- Stores a local verified meeting proof.
- Updates bloom `lastInPersonAt`.
- Logs a `VERIFIED_IN_PERSON` interaction visible in timeline.

Manual in-person logging remains available alongside verified meets.

Non-goals:
- No anti-screenshot resistance.
- No challenge-response protocol.
- No backend, cloud sync, or multi-device support.
- Android only.

## Permissions

Declared permissions:
- `INTERNET`
- `POST_NOTIFICATIONS`
- `READ_CALL_LOG`
- `READ_CONTACTS`

Update behavior:
- Settings has `Check now` action for app updates.
- Update check fetches `latest.json` from GitHub Releases.
- If newer release exists, settings shows latest version and opens GitHub release page.
- If app already current, settings says so and still lets user open releases page.

Permission behavior:
- Notification permission requested only when reminders turned on, and only on Android 13+.
- Call-log and contacts permissions requested together when recent-call feature turned on.
- If permissions missing, feature toggle can stay on but feature waits for permission grant.
