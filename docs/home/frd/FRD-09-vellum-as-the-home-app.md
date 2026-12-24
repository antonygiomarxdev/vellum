# FRD-09: Vellum as the home app

Status: Draft

## Summary

Vellum offers to become the phone's home app, shows whether it is, and leads back to another one at any time. An update of Vellum keeps everything the user arranged. After repeated failures it starts in a simpler form that still opens every app of the dock and page 1. A start shows whole pages, never half of one.

Last change: 2026-12-24, widgets of an app that came back in a safe start, and what a screen reader offers there; before, Vellum among its own apps

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-24, R-HOME-25, R-HOME-26.

## Behavior
The **home app** is the app the phone shows when the user goes home. The **phone's choice** is the phone's own screen for choosing it; Vellum cannot make itself the home app. A **failure** is Vellum stopping by an error of its own, or a freeze that ends with Vellum being closed; the phone stopping it to free memory is not one. **Safe start** is the simpler form of RULE-5. **Going home** means what it means in [FRD-01](FRD-01-pages-and-dock.md).

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-09-1 | WHEN | WHEN Vellum comes to the front, is not the home app and the offer is not settled (RULE-1), the system shall offer to become it, over page 1. |
| FR-HOME-09-2 | WHEN | WHEN the user accepts the offer, taps "Choose" in the notice of a lost role, or taps "Home app" in the settings or in a safe start, the system shall open the phone's choice. |
| FR-HOME-09-3 | WHILE | WHILE Vellum is not the home app, the system shall work as an app the user opens, without app actions (FRD-04 RULE-3). |
| FR-HOME-09-4 | always | The system shall show in the settings (FRD-08) whether it is the home app. |
| FR-HOME-09-5 | WHEN | WHEN Vellum comes to the front, is not the home app and was it when it was last in front, the system shall say so once, unless RULE-3 says the user chose it. |
| FR-HOME-09-6 | WHEN | WHEN Vellum is updated, the system shall keep the arrangement, the wallpaper, the settings and the accesses. |
| FR-HOME-09-7 | IF | IF Vellum fails three times within 60 seconds THEN the system shall begin its next start as a safe start. |
| FR-HOME-09-8 | WHILE | WHILE a safe start is on, the system shall change nothing of the kept arrangement. |
| FR-HOME-09-9 | WHEN | WHEN the user taps "Try again" in a safe start, the system shall start as usual. |
| FR-HOME-09-11 | IF | IF the phone's choice cannot be opened THEN the system shall say where to find it. |
| FR-HOME-09-10 | WHEN | WHEN Vellum starts, the system shall show the dock and the open page complete, or only the wallpaper until they are. |

| Text | English | Spanish |
|---|---|---|
| Offer | "Use Vellum as your home app?" "You can go back to the other one in Settings." "Choose", "Not now" | "¿Usar Vellum como tu pantalla de inicio?" "Puedes volver a la otra en Ajustes." "Elegir", "Ahora no" |
| Setting | "Home app": "Vellum", "Another app" | "App de inicio": "Vellum", "Otra app" |
| The phone's choice cannot be opened | "Open the phone's settings and search for the default home app" | "Abre los ajustes del teléfono y busca la app de inicio predeterminada" |
| Role lost | "Vellum is no longer your home app" "Choose" | "Vellum ya no es tu app de inicio" "Elegir" |
| Safe start | "Vellum stopped several times. Your pages are safe." "Try again", "Home app" | "Vellum se detuvo varias veces. Tus páginas están a salvo." "Intentar de nuevo", "App de inicio" |
| The same, in the case of RULE-9 | "Vellum stopped several times." and the same buttons | "Vellum se detuvo varias veces." and the same buttons |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The offer is settled for good once the user taps one of its buttons, goes back, taps outside it, or leaves by the phone's home or recent apps gesture, or once Vellum becomes the home app; the settings keep the way in. If the screen turns off or something else fills it first, the offer shows again the next time. The phone decides: if the user chooses nothing there, nothing changes. While another app is the home app, going home leads to that one, and what the FRDs say of going home applies only when Vellum is it; going back works as in FRD-01 always. Vellum itself never shows among the apps, neither on its pages nor in the App Library nor in search; other home apps do. | FR-HOME-09-1, FR-HOME-09-2, FR-HOME-09-3 |
| RULE-2 | The state shown is the phone's at that moment and is never kept. The same entry leads out of Vellum: on the phone's choice the user can pick another home app. | FR-HOME-09-2, FR-HOME-09-4, FR-HOME-09-11 |
| RULE-3 | The notice of a lost role is a question over the open page. It counts as told as soon as it shows; "Choose", going back, going home or a tap outside closes it. It shows once for each loss, and never when the user made the change from Vellum: that is so when Vellum opened the phone's choice while it was the home app and, the next time it is in front, a safe start included, it is not the home app. If it still is, that opening no longer counts. | FR-HOME-09-5 |
| RULE-4 | Every version can read what every earlier version kept. If it cannot, FR-HOME-01-17 applies, and what was kept is set apart, neither deleted nor written over. | FR-HOME-09-6 |
| RULE-5 | A safe start shows the dock and the first visible page with their apps and folders, the user's icon size and names (FRD-12), the built-in background, no widget and no badge. Apps and folders open, and an open folder changes folder page as in FRD-03; edit mode, search, the App Library, the notification center, quick settings by a swipe on the page, the widget page and the other home pages do not, so no page indicator shows, and a swipe on the page only moves it as RULE-8 says; the phone's own gestures and its system shade still work. The places of widgets stay empty. No menu opens, so nothing can be removed. What shows follows the phone as usual: an app that is gone disappears, the dock closes up, a folder left empty does not show, and an app that was already on its way, or away, shows as FRD-11 and FRD-04 say. An app not yet placed when a safe start begins, or that becomes new during it, on its way or ready, shows nowhere, and after "Try again" it is placed as those say; one deleted and installed again, or turned off and on again, meanwhile keeps its place: its icon shows as soon as it is back, and its widgets, after "Try again", as FRD-06 RULE-8 says of one the phone has forgotten. A screen reader is offered none of the actions of FRD-01 QC-4. The page shown stays the same until "Try again", even when it is left empty. What the user arranged changes only after "Try again"; a phone's wallpaper still to be set (FRD-07 RULE-11) waits until then. | FR-HOME-09-7, FR-HOME-09-8 |
| RULE-8 | In a safe start its text and both buttons stay at the top of the screen and cannot be closed. The page is below them, above the dock, and moves up and down under the finger when it does not fit; nothing covers an app. | FR-HOME-09-8, FR-HOME-09-9 |
| RULE-9 | When the kept arrangement is damaged, a safe start shows the last good one, or without one the first arrangement of FRD-01 RULE-1, and keeps neither in place of what was kept. Its text then does not say that the pages are safe, and the message of FR-HOME-01-17 waits until after "Try again". In any safe start so does that of a damaged wallpaper (FRD-07). | FR-HOME-09-8 |
| RULE-10 | In a safe start neither the offer nor the notice of a lost role shows. What was due waits until after "Try again", and shows then only if its conditions still hold. | FR-HOME-09-1, FR-HOME-09-5 |
| RULE-6 | The safe start lasts until "Try again". "Try again" starts the count of failures from zero; three more within 60 seconds bring it back. | FR-HOME-09-7, FR-HOME-09-9 |
| RULE-7 | A page never fills in item by item. A widget whose app has not answered shows the picture the phone still has of it, or without one an empty glass of its size. Vellum keeps no picture of a widget. | FR-HOME-09-10 |

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Vellum was just installed and Other is the home app | The user opens Vellum, taps "Choose" and picks Vellum | Going home shows page 1 of Vellum, and the settings show "Home app: Vellum" |
| EX-2 | RULE-1 | negative | The offer is open | The user taps "Not now", closes Vellum and opens it again | Page 1 shows with no offer, and Other is still the home app |
| EX-3 | RULE-1 | boundary | The phone's choice is open, opened from the offer | The user goes back without choosing | Page 1 of Vellum shows, Other is still the home app and the offer does not come back |
| EX-4 | RULE-2 | positive | Vellum is the home app | The user taps "Home app" in the settings and picks Other | Going home shows Other, and the arrangement of Vellum is kept |
| EX-5 | RULE-2 | boundary | EX-4 happened 3 days ago | The user opens Vellum and makes it the home app again | Every item is where it was 3 days ago, except apps deleted or installed since (FRD-04) |
| EX-6 | RULE-3 | positive | Vellum was the home app and the phone changed it to Other by itself | The user opens Vellum twice | The first time it says "Vellum is no longer your home app"; the second time it says nothing |
| EX-7 | RULE-3 | negative | The user picked Other from the settings of Vellum | The user opens Vellum | No notice appears |
| EX-17 | RULE-3 | negative | The user tapped "Not now" and Vellum has never been the home app | The user opens Vellum again | No notice appears |
| EX-18 | RULE-3 | boundary | Vellum is the home app and a safe start is on | The user taps "Home app" in it, picks Other and later opens Vellum and taps "Try again" | No notice appears |
| EX-19 | RULE-1 | boundary | The offer is open | The screen turns off without the user touching the offer, and the user opens Vellum again | The offer shows again |
| EX-8 | RULE-4 | positive | 5 pages, 3 folders, 4 widgets, a photo as wallpaper, "New apps" at "App Library only" and notification access on | Vellum is updated to the next version | All of it is the same, badges show, and the user gave no access again |
| EX-9 | RULE-4 | boundary | The arrangement was kept by version 0.1 | The user installs version 0.5 directly | Every item is in its place |
| EX-10 | RULE-5 | positive | The wallpaper is a photo the user picked; page 1 has Maps in place 9 and a Clock widget in places 1, 2, 5 and 6 | Vellum fails 3 times in 60 seconds and starts | Maps is in place 9 and opens with a tap, places 1, 2, 5 and 6 are empty, and the safe start text shows |
| EX-11 | RULE-5 | negative | Vellum failed 2 times in 60 seconds, and a third time 61 seconds after the first | Vellum starts | The start is the usual one |
| EX-12 | RULE-5 | negative | The phone stopped Vellum 5 times to free memory | Vellum starts | The start is the usual one |
| EX-20 | RULE-5 | boundary | Vellum froze 3 times in 60 seconds and the phone closed it each time | Vellum starts | The start is a safe start |
| EX-21 | RULE-5 | negative | A safe start is on, page 1 of 3 has Mail, and Mail has 2 active notifications | The user swipes left by 300, then right by 300 | Page 1 stays open both times, and Mail shows no number |
| EX-22 | RULE-8 | positive | Page 1 has 24 apps | A safe start begins | Text and buttons show at the top and the dock at the bottom; the user reaches all 24 apps by moving the page, and none is covered |
| EX-23 | RULE-8 | negative | A safe start is on | The user goes back, goes home and taps outside the text | The text and both buttons are still there |
| EX-24 | RULE-9 | positive | The kept arrangement is damaged and no good one exists | A safe start begins | The dock and page 1 of the first arrangement show with "Vellum stopped several times.", and Phone opens with a tap |
| EX-25 | RULE-9 | negative | The kept arrangement is damaged and an earlier good one exists | A safe start begins, and the user looks at what is kept | The dock and page 1 of the earlier one show with "Vellum stopped several times.", and what was kept is unchanged |
| EX-26 | RULE-10 | positive | Vellum was the home app, and the phone took the role away after 3 failures in 60 seconds | The user opens Vellum, then taps "Try again" and Vellum does not fail | The safe start shows without the notice; after "Try again" the notice shows once |
| EX-27 | RULE-10 | negative | Vellum was just installed and failed 3 times in 60 seconds before the offer showed | The user opens Vellum | The safe start shows without the offer |
| EX-28 | RULE-5 | boundary | A safe start is on and a folder in the dock holds 12 apps | The user opens it and swipes left inside it | Its apps 10 to 12 show |
| EX-29 | RULE-3 | boundary | Vellum is the home app and a safe start is on | The user taps "Home app" and goes back without choosing; later the phone takes the role away, and the user opens Vellum and taps "Try again" | The notice shows once |
| EX-30 | RULE-2 | negative | The phone cannot open its choice of home app | The user taps "Home app" in the settings | The settings stay open with "Open the phone's settings and search for the default home app" |
| EX-31 | RULE-10 | boundary | A safe start is on and the notice of a lost role is due | The user taps "Home app", picks Vellum and taps "Try again" | No notice appears |
| EX-13 | RULE-6 | positive | A safe start is on, after EX-10 | The user taps "Try again" and Vellum does not fail | The Clock is in places 1, 2, 5 and 6 and the picked wallpaper shows |
| EX-14 | RULE-6 | boundary | A safe start is on | The phone restarts | The safe start is on |
| EX-15 | RULE-7 | positive | Page 1 has 20 apps and a Weather widget whose app has not answered | Vellum starts | The 20 apps appear at the same moment, with the picture the phone has of the widget, or an empty glass, in its places |
| EX-16 | RULE-7 | negative | Page 1 has 24 apps | Vellum starts | At no moment does the page show more than 0 and fewer than 24 apps |

## Decision table
n/a: no result depends on three conditions.

## States
How Vellum starts.

```mermaid
stateDiagram-v2
  state "Usual start" as Usual
  state "Safe start" as Safe
  [*] --> Usual: start (ST-1)
  Usual --> Safe: 3 failures in 60 seconds (ST-2)
  Safe --> Usual: Try again (ST-3)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | Start to usual start | Yes, unless a safe start is on |
| ST-2 | Usual start to safe start | Yes, only after 3 failures within 60 seconds |
| ST-3 | Safe start to usual start | Yes, only by "Try again" |

## Invariants
- INV-91: no start, update or failure of Vellum deletes the last good arrangement.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 31 examples and 3 state rows pass in the automated run: 34 of 34. |
| QC-2 | Performance efficiency | With 150 apps, page 1 is complete within 1 second of the start of Vellum in 19 of 20 starts, and within 3 seconds of the first unlock after a restart, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | Becoming the home app, leaving it and coming back work on the Pixel 9 Pro XL, 3 of 3 checked by hand. |
| QC-4 | Interaction capability | A screen reader user can accept the offer, refuse it, and leave a safe start: 3 of 3 checked by hand. |
| QC-5 | Reliability | An update from every earlier released version keeps 100% of the items, tested with the arrangement of EX-8 before each release. |
| QC-6 | Security | A copy of Vellum not made by the owner cannot replace the installed one, checked by trying it once per release. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font and the display size at their largest and in both languages, 0 texts are cut, checked on screenshots. |
| QC-9 | Safety | In a safe start the phone app of the dock opens with one tap, tested in the setting of EX-10. |

## Cross-cutting
- CC-1 applies: being the home app is optional and given only on the phone's own screen.
- CC-2 applies: what Vellum keeps about a failure holds no notification content.
- CC-3 applies: QC-4 and QC-8.
- CC-4 applies: every text of the table exists in both languages.
- CC-5 applies: QC-2.
- CC-6 n/a for the offer, updates and safe start: iOS has one home screen, so Apple's guides say nothing. PRODUCT principle 5 and the 14 days of PRODUCT section 8 lead here.
  - Not verified on the phone: that Android 17 may take the role away after failures. The public code of Android clears the choice when a home app fails ([source](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/core/java/com/android/server/am/AppErrors.java)).

## Information
Kept: whether the offer is settled, whether Vellum was the home app when it was last in front (a safe start records only a yes, and the user's own change a no), whether it opened the phone's choice and has not been in front since, the times of the last three failures, and whether a safe start is on. Read each time, and never shown from what was kept: whether Vellum is the home app now.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Vellum was just installed and Other is the home app, when The user opens Vellum, taps "Choose" and picks Vellum, then Going home shows page 1 of Vellum, and the settings show "Home app: Vellum".
- **AC-2** (EX-2): Given The offer is open, when The user taps "Not now", closes Vellum and opens it again, then Page 1 shows with no offer, and Other is still the home app.
- **AC-3** (EX-3): Given The phone's choice is open, opened from the offer, when The user goes back without choosing, then Page 1 of Vellum shows, Other is still the home app and the offer does not come back.
- **AC-4** (EX-4): Given Vellum is the home app, when The user taps "Home app" in the settings and picks Other, then Going home shows Other, and the arrangement of Vellum is kept.
- **AC-5** (EX-5): Given EX-4 happened 3 days ago, when The user opens Vellum and makes it the home app again, then Every item is where it was 3 days ago, except apps deleted or installed since (FRD-04).
- **AC-6** (EX-6): Given Vellum was the home app and the phone changed it to Other by itself, when The user opens Vellum twice, then The first time it says "Vellum is no longer your home app"; the second time it says nothing.
- **AC-7** (EX-7): Given The user picked Other from the settings of Vellum, when The user opens Vellum, then No notice appears.
- **AC-8** (EX-17): Given The user tapped "Not now" and Vellum has never been the home app, when The user opens Vellum again, then No notice appears.
- **AC-9** (EX-18): Given Vellum is the home app and a safe start is on, when The user taps "Home app" in it, picks Other and later opens Vellum and taps "Try again", then No notice appears.
- **AC-10** (EX-19): Given The offer is open, when The screen turns off without the user touching the offer, and the user opens Vellum again, then The offer shows again.
- **AC-11** (EX-8): Given 5 pages, 3 folders, 4 widgets, a photo as wallpaper, "New apps" at "App Library only" and notification access on, when Vellum is updated to the next version, then All of it is the same, badges show, and the user gave no access again.
- **AC-12** (EX-9): Given The arrangement was kept by version 0.1, when The user installs version 0.5 directly, then Every item is in its place.
- **AC-13** (EX-10): Given The wallpaper is a photo the user picked; page 1 has Maps in place 9 and a Clock widget in places 1, 2, 5 and 6, when Vellum fails 3 times in 60 seconds and starts, then Maps is in place 9 and opens with a tap, places 1, 2, 5 and 6 are empty, and the safe start text shows.
- **AC-14** (EX-11): Given Vellum failed 2 times in 60 seconds, and a third time 61 seconds after the first, when Vellum starts, then The start is the usual one.
- **AC-15** (EX-12): Given The phone stopped Vellum 5 times to free memory, when Vellum starts, then The start is the usual one.
- **AC-16** (EX-20): Given Vellum froze 3 times in 60 seconds and the phone closed it each time, when Vellum starts, then The start is a safe start.
- **AC-17** (EX-21): Given A safe start is on, page 1 of 3 has Mail, and Mail has 2 active notifications, when The user swipes left by 300, then right by 300, then Page 1 stays open both times, and Mail shows no number.
- **AC-18** (EX-22): Given Page 1 has 24 apps, when A safe start begins, then Text and buttons show at the top and the dock at the bottom; the user reaches all 24 apps by moving the page, and none is covered.
- **AC-19** (EX-23): Given A safe start is on, when The user goes back, goes home and taps outside the text, then The text and both buttons are still there.
- **AC-20** (EX-24): Given The kept arrangement is damaged and no good one exists, when A safe start begins, then The dock and page 1 of the first arrangement show with "Vellum stopped several times.", and Phone opens with a tap.
- **AC-21** (EX-25): Given The kept arrangement is damaged and an earlier good one exists, when A safe start begins, and the user looks at what is kept, then The dock and page 1 of the earlier one show with "Vellum stopped several times.", and what was kept is unchanged.
- **AC-22** (EX-26): Given Vellum was the home app, and the phone took the role away after 3 failures in 60 seconds, when The user opens Vellum, then taps "Try again" and Vellum does not fail, then The safe start shows without the notice; after "Try again" the notice shows once.
- **AC-23** (EX-27): Given Vellum was just installed and failed 3 times in 60 seconds before the offer showed, when The user opens Vellum, then The safe start shows without the offer.
- **AC-24** (EX-28): Given A safe start is on and a folder in the dock holds 12 apps, when The user opens it and swipes left inside it, then Its apps 10 to 12 show.
- **AC-25** (EX-29): Given Vellum is the home app and a safe start is on, when The user taps "Home app" and goes back without choosing; later the phone takes the role away, and the user opens Vellum and taps "Try again", then The notice shows once.
- **AC-26** (EX-30): Given The phone cannot open its choice of home app, when The user taps "Home app" in the settings, then The settings stay open with "Open the phone's settings and search for the default home app".
- **AC-27** (EX-31): Given A safe start is on and the notice of a lost role is due, when The user taps "Home app", picks Vellum and taps "Try again", then No notice appears.
- **AC-28** (EX-13): Given A safe start is on, after EX-10, when The user taps "Try again" and Vellum does not fail, then The Clock is in places 1, 2, 5 and 6 and the picked wallpaper shows.
- **AC-29** (EX-14): Given A safe start is on, when The phone restarts, then The safe start is on.
- **AC-30** (EX-15): Given Page 1 has 20 apps and a Weather widget whose app has not answered, when Vellum starts, then The 20 apps appear at the same moment, with the picture the phone has of the widget, or an empty glass, in its places.
- **AC-31** (EX-16): Given Page 1 has 24 apps, when Vellum starts, then At no moment does the page show more than 0 and fewer than 24 apps.
- **AC-32** (ST-1): Given the transition Start to usual start, then allowed: Yes, unless a safe start is on.
- **AC-33** (ST-2): Given the transition Usual start to safe start, then allowed: Yes, only after 3 failures within 60 seconds.
- **AC-34** (ST-3): Given the transition Safe start to usual start, then allowed: Yes, only by "Try again".
