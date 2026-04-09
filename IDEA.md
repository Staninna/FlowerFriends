# FlowerFriends

## Idea

Mobile app where each friend is a flower.

User must "water" friendship on a cadence:
- every few days
- weekly
- every 2 weeks
- monthly

If user ignores friend too long, flower degrades:
- healthy
- dry
- wilted
- dead

This turns social maintenance into simple visual game loop.

## Core Loop

1. Add friend.
2. Pick flower/avatar.
3. Set watering interval.
4. App reminds user when friend needs attention.
5. User taps friend and logs small action:
   - texted
   - called
   - hung out
   - sent meme
   - custom
6. Flower recovers and grows.
7. If ignored, flower wilts over time.

## Why Good

- Simple metaphor
- Visual urgency
- Easy habit loop
- Can feel playful instead of guilt-heavy
- Good fit for mobile notifications and widgets

## Important Product Rule

Do not punish too hard.

Better model:
- missed once = dry
- missed more = wilted
- long neglect = dead
- allow revive mechanic

Dead forever too harsh. Revive keeps app usable and humane.

## MVP

- Create friend
- Edit/delete friend
- Choose flower
- Set reminder interval
- Home screen list/grid of flowers
- State changes based on last contact date
- Water button
- Local notifications
- Simple history log per friend

## Nice Later

- Streaks
- Friendship journal notes
- Birthday reminders
- Tags/groups
- Homescreen widget
- Multiple garden views
- Flower evolves based on friendship strength
- Backup/sync

## Suggested Tech

- Kotlin
- Jetpack Compose
- Room
- WorkManager
- Material 3
- DataStore

Use `AlarmManager` only if exact reminder timing matters.

## Data Model

### Friend

- id
- name
- flowerType
- intervalDays
- lastInteractionAt
- nextDueAt
- state
- notes

### Interaction

- id
- friendId
- type
- happenedAt
- note

## State Logic

Example:

- before due date = healthy
- 0 to 2 days late = dry
- 3 to 7 days late = wilted
- more than 7 days late = dead

Thresholds should be configurable later.

## UI Shape

### Main screen

- garden/grid of friend flowers
- sort by urgency
- dead/wilted flowers obvious first

### Friend detail

- big flower
- last watered
- next due
- quick actions
- history

### Add/edit screen

- name
- flower type
- interval
- notes

## Tone

Cute, not cringe.

Need balance:
- playful
- calm
- slightly dark humor

Avoid manipulative guilt language.

## First Build Goal

Single-player, offline-first app.

No accounts.
No sync.
No social features.
Just prove reminder loop fun and useful.

## Next Step

Create Android Studio project with:

- Empty Activity
- Kotlin
- Jetpack Compose
- Min SDK 26
