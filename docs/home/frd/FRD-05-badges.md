# FRD-05: Badges

Status: Draft

## Summary

Each app's icon shows how many active notifications that app has, and a folder shows the sum of its apps.
Notifications for something still running, such as music, a call or a download, do not count; neither do those the user turned off for icons in the phone's settings.
Without notification access there are no badges, and everything else works the same. One setting of Vellum turns them all off.

Last change: 2026-12-24, smaller badges with a size of their own, and a setting that turns them all off (D-45)

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-15, R-HOME-16.

## Behavior
A notification is **active** from when the app posts it until the user or the app removes it. An **ongoing** notification is one the app marks as being about something in progress: a call, navigation, a download, a service that is running. **Media controls** are the notification of an app that plays sound or video, playing or paused. A **summary** is the extra notification that heads several related ones of an app. **Notification access** is the phone's permission to read notifications. Edit mode and the minus badge belong to FRD-02 and [FRD-04](FRD-04-app-menu-and-removing.md).

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-05-1 | WHILE | WHILE an app has one or more notifications that count, the system shall show their number as a badge on that app's icon, on home pages, in the dock and in open folders. |
| FR-HOME-05-2 | WHILE | WHILE an app has no notification that counts, the system shall show no badge on its icon. |
| FR-HOME-05-3 | always | The system shall decide which notifications count by the decision table. |
| FR-HOME-05-4 | WHEN | WHEN the notifications of an app change, the system shall show the new number within 1 second. |
| FR-HOME-05-5 | WHILE | WHILE a folder is closed, the system shall show on it the sum of the badges of its apps, or no badge when the sum is zero. |
| FR-HOME-05-6 | WHILE | WHILE Vellum has no notification access, the system shall show no badge on any icon. |
| FR-HOME-05-7 | WHEN | WHEN the user grants notification access, the system shall show the badges of the notifications already active, without a restart. |
| FR-HOME-05-8 | WHEN | WHEN notification access is taken away, the system shall remove every badge within 1 second. |
| FR-HOME-05-9 | IF | IF the phone stops sending notifications to Vellum while access is granted THEN the system shall remove every badge until the phone sends them again. |
| FR-HOME-05-10 | WHILE | WHILE edit mode is on, the system shall keep showing badges, apart from the minus badge. |
| FR-HOME-05-11 | always | The system shall give a screen reader the number after the app's name. |
| FR-HOME-05-12 | WHILE | WHILE "Numbers on icons" is off, the system shall show no badge on any icon, in any part of Vellum. |
| FR-HOME-05-13 | always | The system shall size and place a badge as RULE-12 says. |

| Text | English | Spanish |
|---|---|---|
| Setting | "Numbers on icons" | "Números en los iconos" |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | Each active notification that counts adds exactly 1, whatever number it carries inside. Changing its content adds nothing. | FR-HOME-05-1, FR-HOME-05-4 |
| RULE-2 | The badge goes down only when a notification stops being active or stops counting. Opening the app is not enough by itself. | FR-HOME-05-2, FR-HOME-05-4 |
| RULE-3 | Ongoing notifications and media controls never count, even when the user can dismiss them (D-35). Silent notifications count. | FR-HOME-05-3 |
| RULE-4 | A summary does not count while one of the notifications it heads is active. Alone, it counts 1. | FR-HOME-05-3 |
| RULE-5 | The phone's own settings decide which apps and which kinds of notification may appear on icons, and Do Not Disturb may hide them too. Vellum obeys them and has no switch of its own for one app or one kind. | FR-HOME-05-3 |
| RULE-6 | The badge shows the whole number, with no cap. | FR-HOME-05-1 |
| RULE-7 | A folder adds up the badges its apps show. The badge of the folder and those of its apps never disagree. | FR-HOME-05-5 |
| RULE-8 | A personal app and its work copy count apart. A notification from the private space counts nowhere. A paused or archived app shows no badge. | FR-HOME-05-1, FR-HOME-05-2 |
| RULE-9 | Without access, or without news from the phone, Vellum shows no badge rather than an old number, and says nothing on the home pages; the access is offered in the settings (FRD-08). Badges are read again at every start, never kept. | FR-HOME-05-6, FR-HOME-05-7, FR-HOME-05-8, FR-HOME-05-9 |
| RULE-10 | A badge changes nothing else: icons keep their place, and tap, long press and drag work the same with it or without it. | FR-HOME-05-10, FR-HOME-05-11 |
| RULE-11 | "Numbers on icons" is a row of the settings of Vellum (FRD-08), just below "Notification access", and starts on. A change acts at once and is kept after a restart. It changes neither the access nor the notification center. Without access the row shows as unavailable and keeps its value. | FR-HOME-05-12 |
| RULE-12 | On a screen 448 wide, and in proportion on others, a badge is 20 high, as wide as high with one digit and wider with more, and grows with the system font up to 26. Its center is at the top right corner of the icon, moved 4 left and 4 down; with more digits it grows to the left. Its size is the same with "Small" and "Large" icons. | FR-HOME-05-13 |

In the examples Vellum has notification access, the phone allows every app on icons, and no notification is ongoing, silent or a summary, unless stated.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Mail is on page 1 and has 2 active notifications | A third one arrives | Mail shows 3 within 1 second |
| EX-2 | RULE-1 | negative | Chat has 1 active notification | Chat changes its text from "2 messages" to "5 messages" | Chat shows 1 |
| EX-3 | RULE-1 | boundary | Mail has 1 active notification that carries the number 7 | The user looks at Mail | Mail shows 1, not 7 |
| EX-4 | RULE-2 | positive | Mail shows 3 | The user dismisses one notification in the system shade | Mail shows 2 within 1 second |
| EX-5 | RULE-2 | boundary | Mail shows 1 | The user dismisses that notification | Mail shows no badge, and not a 0 |
| EX-6 | RULE-2 | negative | Mail shows 3 | The user opens Mail and goes home, and Mail removed no notification | Mail shows 3 |
| EX-7 | RULE-2 | positive | Chat shows 2 | The user opens Chat, and Chat removes its 2 notifications | Chat shows no badge |
| EX-8 | RULE-2 | boundary | Mail shows 2 | The user snoozes one notification for 1 hour | Mail shows 1, and 2 when the hour ends |
| EX-9 | RULE-3 | positive | Chat has 1 silent notification and 1 that rings | The user looks at Chat | Chat shows 2 |
| EX-10 | RULE-3 | negative | Music is playing and its only notification is its media controls | The user pauses the music | Music shows no badge before or after |
| EX-11 | RULE-3 | negative | Browser has 1 ongoing notification for a download | The download ends, and Browser posts "Download complete" in its place, not ongoing | Browser shows no badge during the download, then 1 |
| EX-12 | RULE-3 | boundary | Phone has an ongoing notification for a call and 1 for a missed call | The user looks at Phone | Phone shows 1 |
| EX-13 | RULE-4 | positive | Mail has 3 active notifications and a summary that heads them | The user looks at Mail | Mail shows 3, not 4 |
| EX-14 | RULE-4 | boundary | Mail has only a summary, "3 new messages", and no other notification | The user looks at Mail | Mail shows 1 |
| EX-15 | RULE-5 | positive | Mail shows 3 and Chat shows 2 | The user turns off notifications on the icon for Mail in the phone's settings | Mail shows no badge and Chat shows 2 |
| EX-16 | RULE-5 | negative | Shop has 1 notification of the kind "Orders" and 2 of the kind "Offers", and the user turned "Offers" off for icons | The user looks at Shop | Shop shows 1 |
| EX-17 | RULE-5 | boundary | Do Not Disturb is on and set to hide from icons what it holds back; Mail shows 2 that it let through | A third Mail notification arrives and Do Not Disturb holds it back | Mail shows 2 |
| EX-18 | RULE-5 | boundary | Do Not Disturb is on and only silences sounds; Mail shows 2 | A third Mail notification arrives | Mail shows 3 |
| EX-19 | RULE-6 | positive | Mail has 9 active notifications | One more arrives | Mail shows 10 |
| EX-20 | RULE-6 | boundary | A folder has Mail with 40, Chat with 40 and News with 20 | The user looks at the closed folder | The folder shows 100, not 99+ |
| EX-21 | RULE-7 | positive | The closed folder Work has Mail with 3, Chat with 2 and Notes with none | The user looks at the folder, then opens it | The folder shows 5; inside, Mail shows 3, Chat shows 2 and Notes has no badge |
| EX-22 | RULE-7 | negative | The folder Work has Notes and Files, with no notification | The user looks at the closed folder | The folder shows no badge |
| EX-23 | RULE-7 | boundary | The folder Work shows 5, with Mail 3 and Chat 2 | The user drags Mail out to the page | The folder shows 2 and Mail shows 3 |
| EX-24 | RULE-7 | negative | The folder Work has Mail with 3 active notifications, turned off for icons, and Chat with 2 | The user looks at the closed folder | The folder shows 2 |
| EX-25 | RULE-8 | positive | Personal Mail has 2 active notifications and work Mail has 3 | The user looks at both | Personal Mail shows 2 and work Mail shows 3 |
| EX-26 | RULE-8 | negative | Personal Chat has none, and Chat in the unlocked private space has 2 | The user looks at personal Chat | Personal Chat shows no badge |
| EX-27 | RULE-8 | boundary | Work Mail shows 3 | The user pauses the work profile | Work Mail is dimmed and shows no badge |
| EX-28 | RULE-9 | positive | Vellum has no access, and Mail has 2 active notifications and Chat has 1 | The user grants access and goes home | Mail shows 2 and Chat shows 1, without a restart |
| EX-29 | RULE-9 | negative | Vellum has never had access; Mail has 2 active notifications | The user swipes to page 2, opens a folder and taps Mail in it | There is no badge and no message, page 2 and the folder open, and Mail opens |
| EX-30 | RULE-9 | negative | Mail shows 3 and the folder Work shows 5 | The user takes the access away in the phone's settings while Vellum runs | Within 1 second no icon and no folder has a badge, and Vellum keeps running |
| EX-31 | RULE-9 | boundary | Mail shows 3 and access is granted | The phone stops sending notifications to Vellum, 1 is dismissed, and the phone sends them again | Mail shows no badge in between, then 2 |
| EX-32 | RULE-9 | boundary | Mail shows 3 and Vellum stops | 2 of the 3 are dismissed, and Vellum starts | Mail shows 1, and never 3 |
| EX-33 | RULE-10 | positive | Mail shows 3 | The user starts edit mode | Mail shows its 3 and its minus badge, and neither covers the other |
| EX-34 | RULE-10 | negative | Mail shows 3 on page 1 and edit mode is off | The user taps the number on Mail | Mail opens |
| EX-35 | RULE-10 | boundary | Mail shows 1 and Chat shows 3; a screen reader is on | The user moves to Mail, then to Chat | It reads "Mail, 1 notification" and "Chat, 3 notifications"; in Spanish, "Mail, 1 notificación" and "Chat, 3 notificaciones" |
| EX-36 | RULE-11 | positive | Mail shows 3 and the closed folder Work shows 5 | The user turns "Numbers on icons" off, and the phone restarts | No icon and no folder has a badge, before or after the restart |
| EX-37 | RULE-11 | negative | "Numbers on icons" is off and Mail has 3 active notifications | The user opens the notification center | The 3 are there, and Vellum still has notification access |
| EX-38 | RULE-11 | boundary | "Numbers on icons" is off and Mail has 3 active notifications | The user turns it on and closes the settings | Mail shows 3, without a restart |
| EX-39 | RULE-12 | positive | The screen is 448 wide, icons are 69 wide and Mail shows 3 | The user looks at Mail | The badge is a circle of 20 whose center is 4 left of and 4 below the top right corner of the icon |
| EX-40 | RULE-12 | boundary | The screen is 448 wide and two apps side by side show 1000 | The user looks at both | Each number is whole, 20 high, and neither touches the icon of the other |

## Decision table
Whether one active notification counts, for an app RULE-8 allows to have a badge, with "Numbers on icons" on. The first row that matches wins, top to bottom.

| ID | Notification access | The phone allows it on the icon | Kind of notification | It heads another one that is active | Result |
|---|---|---|---|---|---|
| DT-1 | no | any | any | any | It does not count, and no icon has a badge |
| DT-2 | yes | no | any | any | It does not count |
| DT-3 | yes | yes | ongoing, or media controls | any | It does not count |
| DT-4 | yes | yes | a summary | yes | It does not count |
| DT-5 | yes | yes | a summary | no | It counts 1 |
| DT-6 | yes | yes | any other, silent or not | no | It counts 1 |

## States
What Vellum knows about notifications.

```mermaid
stateDiagram-v2
  state "No access" as Off
  state "Counting" as On
  state "Waiting for the phone" as Wait
  [*] --> Off: start without access
  [*] --> Wait: start with access
  Off --> Wait: access granted (ST-1)
  Wait --> On: the phone sends the active ones (ST-2)
  On --> Wait: the phone stops sending (ST-3)
  On --> Off: access taken away (ST-4)
  Wait --> Off: access taken away (ST-4)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | No access to waiting for the phone | Yes, when the user grants access |
| ST-2 | Waiting for the phone to counting | Yes: every badge appears with its present number |
| ST-3 | Counting to waiting for the phone | Yes: every badge goes away until ST-2 |
| ST-4 | Counting or waiting to no access | Yes, at any time, and every badge goes away |
| ST-5 | No access to counting without the user granting access | No |

## Invariants
- INV-51: a badge is never 0, never negative and never higher than the active notifications of its app, or of the apps in its folder.
- INV-52: the badge of a folder equals the sum of the badges of its apps.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 40 examples, 6 decision rows and 5 state rows pass in the automated run: 51 of 51. |
| QC-2 | Performance efficiency | With 200 notifications arriving in 10 seconds, page swipes stay under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | Badges and the notifications of the system shade agree by the decision table for 5 apps used daily: 5 of 5, checked by hand on the Pixel 9 Pro XL. |
| QC-4 | Interaction capability | A screen reader gives the number on 100% of the icons that have a badge, tested in EX-35; the number keeps a contrast of at least 4.5 to 1 with its background. |
| QC-5 | Reliability | After 100 restarts of Vellum with notifications changing meanwhile, 0 badges show an old number. |
| QC-6 | Security | With access refused or taken away, Vellum reads 0 notifications, tested in EX-29 and EX-30. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest, a badge of 4 digits is not cut and touches 0 neighboring icons, checked on screenshots. |
| QC-9 | Safety | n/a: a wrong number loses no data and stops no action; the notification itself stays in the phone. |

## Cross-cutting
- CC-1 applies: notification access is the only one used, and it is optional (RULE-9).
- CC-2 applies: Vellum needs which app, which kind and how many, not the text; it keeps nothing of this after it stops (EX-32).
- CC-3 applies: QC-4 and QC-8; with animations removed, the number changes without movement.
- CC-4 applies: the two texts of EX-35, with singular and plural, and the name of the setting exist in both languages.
- CC-5 applies: QC-2 is the budget.
- CC-6 applies, pages read on 2026-12-21 through the [iOS behavior reference](../../research/ios-reference.md):
  - A badge is a number on the icon that disappears when nothing is left unread, and the user can turn it off for each app: [Notifications guideline](https://developer.apple.com/design/human-interface-guidelines/notifications) and [Notification settings](https://support.apple.com/guide/iphone/change-notification-settings-iph7c3d96bab/ios).
  - Not verified on an iPhone: the sum on a folder, the whole number with no cap, silent notifications counting, badges staying in edit mode, and activities in progress leaving no badge. The size and place of RULE-12 are the lead's choice, to be judged on the owner's phone.
  - Difference: on an iPhone each app sets its own number of unread items; here it is the count of active notifications (D-12). So a chat with 5 unread messages in one notification shows 1, and dismissing a notification lowers the badge.
  - Difference: one switch for all badges, which iOS does not have (D-45).
  - Difference: the switch for each app is in the phone's settings, and Do Not Disturb can hide badges, as Android does.
  - Badges inside the App Library, and the setting iOS has for them, belong to the library slice.

## Information
For each active notification: which app posted it, personal or work, whether the phone allows it on the icon, whether it is ongoing, media controls or a summary, and which summary heads it. Whether Vellum has notification access. None of it is kept after Vellum stops. Kept: the value of "Numbers on icons".

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Mail is on page 1 and has 2 active notifications, when A third one arrives, then Mail shows 3 within 1 second.
- **AC-2** (EX-2): Given Chat has 1 active notification, when Chat changes its text from "2 messages" to "5 messages", then Chat shows 1.
- **AC-3** (EX-3): Given Mail has 1 active notification that carries the number 7, when The user looks at Mail, then Mail shows 1, not 7.
- **AC-4** (EX-4): Given Mail shows 3, when The user dismisses one notification in the system shade, then Mail shows 2 within 1 second.
- **AC-5** (EX-5): Given Mail shows 1, when The user dismisses that notification, then Mail shows no badge, and not a 0.
- **AC-6** (EX-6): Given Mail shows 3, when The user opens Mail and goes home, and Mail removed no notification, then Mail shows 3.
- **AC-7** (EX-7): Given Chat shows 2, when The user opens Chat, and Chat removes its 2 notifications, then Chat shows no badge.
- **AC-8** (EX-8): Given Mail shows 2, when The user snoozes one notification for 1 hour, then Mail shows 1, and 2 when the hour ends.
- **AC-9** (EX-9): Given Chat has 1 silent notification and 1 that rings, when The user looks at Chat, then Chat shows 2.
- **AC-10** (EX-10): Given Music is playing and its only notification is its media controls, when The user pauses the music, then Music shows no badge before or after.
- **AC-11** (EX-11): Given Browser has 1 ongoing notification for a download, when The download ends, and Browser posts "Download complete" in its place, not ongoing, then Browser shows no badge during the download, then 1.
- **AC-12** (EX-12): Given Phone has an ongoing notification for a call and 1 for a missed call, when The user looks at Phone, then Phone shows 1.
- **AC-13** (EX-13): Given Mail has 3 active notifications and a summary that heads them, when The user looks at Mail, then Mail shows 3, not 4.
- **AC-14** (EX-14): Given Mail has only a summary, "3 new messages", and no other notification, when The user looks at Mail, then Mail shows 1.
- **AC-15** (EX-15): Given Mail shows 3 and Chat shows 2, when The user turns off notifications on the icon for Mail in the phone's settings, then Mail shows no badge and Chat shows 2.
- **AC-16** (EX-16): Given Shop has 1 notification of the kind "Orders" and 2 of the kind "Offers", and the user turned "Offers" off for icons, when The user looks at Shop, then Shop shows 1.
- **AC-17** (EX-17): Given Do Not Disturb is on and set to hide from icons what it holds back; Mail shows 2 that it let through, when A third Mail notification arrives and Do Not Disturb holds it back, then Mail shows 2.
- **AC-18** (EX-18): Given Do Not Disturb is on and only silences sounds; Mail shows 2, when A third Mail notification arrives, then Mail shows 3.
- **AC-19** (EX-19): Given Mail has 9 active notifications, when One more arrives, then Mail shows 10.
- **AC-20** (EX-20): Given A folder has Mail with 40, Chat with 40 and News with 20, when The user looks at the closed folder, then The folder shows 100, not 99+.
- **AC-21** (EX-21): Given The closed folder Work has Mail with 3, Chat with 2 and Notes with none, when The user looks at the folder, then opens it, then The folder shows 5; inside, Mail shows 3, Chat shows 2 and Notes has no badge.
- **AC-22** (EX-22): Given The folder Work has Notes and Files, with no notification, when The user looks at the closed folder, then The folder shows no badge.
- **AC-23** (EX-23): Given The folder Work shows 5, with Mail 3 and Chat 2, when The user drags Mail out to the page, then The folder shows 2 and Mail shows 3.
- **AC-24** (EX-24): Given The folder Work has Mail with 3 active notifications, turned off for icons, and Chat with 2, when The user looks at the closed folder, then The folder shows 2.
- **AC-25** (EX-25): Given Personal Mail has 2 active notifications and work Mail has 3, when The user looks at both, then Personal Mail shows 2 and work Mail shows 3.
- **AC-26** (EX-26): Given Personal Chat has none, and Chat in the unlocked private space has 2, when The user looks at personal Chat, then Personal Chat shows no badge.
- **AC-27** (EX-27): Given Work Mail shows 3, when The user pauses the work profile, then Work Mail is dimmed and shows no badge.
- **AC-28** (EX-28): Given Vellum has no access, and Mail has 2 active notifications and Chat has 1, when The user grants access and goes home, then Mail shows 2 and Chat shows 1, without a restart.
- **AC-29** (EX-29): Given Vellum has never had access; Mail has 2 active notifications, when The user swipes to page 2, opens a folder and taps Mail in it, then There is no badge and no message, page 2 and the folder open, and Mail opens.
- **AC-30** (EX-30): Given Mail shows 3 and the folder Work shows 5, when The user takes the access away in the phone's settings while Vellum runs, then Within 1 second no icon and no folder has a badge, and Vellum keeps running.
- **AC-31** (EX-31): Given Mail shows 3 and access is granted, when The phone stops sending notifications to Vellum, 1 is dismissed, and the phone sends them again, then Mail shows no badge in between, then 2.
- **AC-32** (EX-32): Given Mail shows 3 and Vellum stops, when 2 of the 3 are dismissed, and Vellum starts, then Mail shows 1, and never 3.
- **AC-33** (EX-33): Given Mail shows 3, when The user starts edit mode, then Mail shows its 3 and its minus badge, and neither covers the other.
- **AC-34** (EX-34): Given Mail shows 3 on page 1 and edit mode is off, when The user taps the number on Mail, then Mail opens.
- **AC-35** (EX-35): Given Mail shows 1 and Chat shows 3; a screen reader is on, when The user moves to Mail, then to Chat, then It reads "Mail, 1 notification" and "Chat, 3 notifications"; in Spanish, "Mail, 1 notificación" and "Chat, 3 notificaciones".
- **AC-36** (EX-36): Given Mail shows 3 and the closed folder Work shows 5, when The user turns "Numbers on icons" off, and the phone restarts, then No icon and no folder has a badge, before or after the restart.
- **AC-37** (EX-37): Given "Numbers on icons" is off and Mail has 3 active notifications, when The user opens the notification center, then The 3 are there, and Vellum still has notification access.
- **AC-38** (EX-38): Given "Numbers on icons" is off and Mail has 3 active notifications, when The user turns it on and closes the settings, then Mail shows 3, without a restart.
- **AC-39** (EX-39): Given The screen is 448 wide, icons are 69 wide and Mail shows 3, when The user looks at Mail, then The badge is a circle of 20 whose center is 4 left of and 4 below the top right corner of the icon.
- **AC-40** (EX-40): Given The screen is 448 wide and two apps side by side show 1000, when The user looks at both, then Each number is whole, 20 high, and neither touches the icon of the other.
- **AC-41** (DT-1): Given notification access: no, the phone allows it on the icon: any, kind of notification: any, it heads another one that is active: any, then It does not count, and no icon has a badge.
- **AC-42** (DT-2): Given notification access: yes, the phone allows it on the icon: no, kind of notification: any, it heads another one that is active: any, then It does not count.
- **AC-43** (DT-3): Given notification access: yes, the phone allows it on the icon: yes, kind of notification: ongoing, or media controls, it heads another one that is active: any, then It does not count.
- **AC-44** (DT-4): Given notification access: yes, the phone allows it on the icon: yes, kind of notification: a summary, it heads another one that is active: yes, then It does not count.
- **AC-45** (DT-5): Given notification access: yes, the phone allows it on the icon: yes, kind of notification: a summary, it heads another one that is active: no, then It counts 1.
- **AC-46** (DT-6): Given notification access: yes, the phone allows it on the icon: yes, kind of notification: any other, silent or not, it heads another one that is active: no, then It counts 1.
- **AC-47** (ST-1): Given the transition No access to waiting for the phone, then allowed: Yes, when the user grants access.
- **AC-48** (ST-2): Given the transition Waiting for the phone to counting, then allowed: Yes: every badge appears with its present number.
- **AC-49** (ST-3): Given the transition Counting to waiting for the phone, then allowed: Yes: every badge goes away until ST-2.
- **AC-50** (ST-4): Given the transition Counting or waiting to no access, then allowed: Yes, at any time, and every badge goes away.
- **AC-51** (ST-5): Given the transition No access to counting without the user granting access, then allowed: No.
