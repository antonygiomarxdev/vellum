# FRD-09: Vellum as the home app

Status: Draft

## Summary

Vellum offers to become the phone's home app, shows whether it is, and leads back to another one at any time. An update of Vellum keeps everything the user arranged. After repeated failures it starts in a simpler form that still opens every app of the dock and page 1, so the phone is never left without a way to call. A start shows whole pages, never half of one.

Last change: 2026-12-21, first draft, from the gap review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-24, R-HOME-25, R-HOME-26.

## Behavior
The **home app** is the app the phone shows when the user goes home. The **phone's choice** is the phone's own screen for choosing it; Vellum cannot make itself the home app. A **failure** is Vellum stopping by an error of its own, not the phone stopping it to free memory. **Safe start** is the simpler form of RULE-5. **Going home** means what it means in [FRD-01](FRD-01-pages-and-dock.md).

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-09-1 | WHEN | WHEN the user opens Vellum for the first time and it is not the home app, the system shall offer to become it, over page 1. |
| FR-HOME-09-2 | WHEN | WHEN the user accepts the offer or taps "Home app" in the settings, the system shall open the phone's choice. |
| FR-HOME-09-3 | WHILE | WHILE Vellum is not the home app, the system shall work as an app the user opens, without app actions (FRD-04 RULE-3). |
| FR-HOME-09-4 | always | The system shall show in the settings (FRD-08) whether it is the home app. |
| FR-HOME-09-5 | WHEN | WHEN Vellum comes to the front and is no longer the home app without the user having chosen another from its settings, the system shall say so once. |
| FR-HOME-09-6 | WHEN | WHEN Vellum is updated, the system shall keep the arrangement, the wallpaper, the settings and the accesses. |
| FR-HOME-09-7 | IF | IF Vellum fails three times within 60 seconds THEN the system shall begin its next start as a safe start. |
| FR-HOME-09-8 | WHILE | WHILE a safe start is on, the system shall change nothing of the kept arrangement. |
| FR-HOME-09-9 | WHEN | WHEN the user taps "Try again" in a safe start, the system shall start as usual. |
| FR-HOME-09-10 | WHEN | WHEN Vellum starts, the system shall show the dock and the open page complete, or only the wallpaper until they are. |

| Text | English | Spanish |
|---|---|---|
| Offer | "Use Vellum as your home app?" "You can go back to the other one in Settings." "Choose", "Not now" | "¿Usar Vellum como tu pantalla de inicio?" "Puedes volver a la otra en Ajustes." "Elegir", "Ahora no" |
| Setting | "Home app": "Vellum", "Another app" | "App de inicio": "Vellum", "Otra app" |
| Role lost | "Vellum is no longer your home app" "Choose" | "Vellum ya no es tu app de inicio" "Elegir" |
| Safe start | "Vellum stopped several times. Your pages are safe." "Try again", "Home app" | "Vellum se detuvo varias veces. Tus páginas están a salvo." "Intentar de nuevo", "App de inicio" |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The offer appears once. "Not now", going back or going home closes it for good; the settings keep the way in. The phone decides: if the user chooses nothing there, nothing changes. While another app is the home app, going home leads to that one, and what the FRDs say of going home applies only when Vellum is it. | FR-HOME-09-1, FR-HOME-09-2, FR-HOME-09-3 |
| RULE-2 | The state shown is the phone's at that moment and is never kept. The same entry leads out of Vellum: on the phone's choice the user can pick another home app. | FR-HOME-09-2, FR-HOME-09-4 |
| RULE-3 | The notice of a lost role shows once for each loss, and never when the user made the change from Vellum's settings. | FR-HOME-09-5 |
| RULE-4 | Every version can read what every earlier version kept. If it cannot, FRD-01 RULE-6 applies, and what was kept is not deleted. | FR-HOME-09-6 |
| RULE-5 | A safe start shows the dock and page 1 with their apps and folders, the built-in background and no widget. Apps open; edit mode, search, the App Library and the notification center do not start. The empty places of widgets stay empty. No menu opens, so nothing can be removed. An app that is gone is not shown, and what the phone reports meanwhile about apps is applied after "Try again". | FR-HOME-09-7, FR-HOME-09-8 |
| RULE-6 | The safe start lasts until "Try again". Three more failures within 60 seconds bring it back. | FR-HOME-09-7, FR-HOME-09-9 |
| RULE-7 | A page never fills in item by item. A widget whose app has not answered shows its last picture or an empty glass of its size. | FR-HOME-09-10 |

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Vellum was just installed and Other is the home app | The user opens Vellum, taps "Choose" and picks Vellum | Going home shows page 1 of Vellum, and the settings show "Home app: Vellum" |
| EX-2 | RULE-1 | negative | The offer is open | The user taps "Not now", closes Vellum and opens it again | Page 1 shows with no offer, and Other is still the home app |
| EX-3 | RULE-1 | boundary | The phone's choice is open, opened from the offer | The user goes back without choosing | Page 1 of Vellum shows, Other is still the home app and the offer does not come back |
| EX-4 | RULE-2 | positive | Vellum is the home app | The user taps "Home app" in the settings and picks Other | Going home shows Other, and the arrangement of Vellum is kept |
| EX-5 | RULE-2 | boundary | EX-4 happened 3 days ago | The user opens Vellum and makes it the home app again | Every item is where it was 3 days ago, except apps deleted or installed since (FRD-04) |
| EX-6 | RULE-3 | positive | Vellum was the home app and the phone changed it to Other by itself | The user opens Vellum twice | The first time it says "Vellum is no longer your home app"; the second time it says nothing |
| EX-7 | RULE-3 | negative | The user picked Other from the settings of Vellum | The user opens Vellum | No notice appears |
| EX-8 | RULE-4 | positive | 5 pages, 3 folders, 4 widgets, a photo as wallpaper, "New apps" at "App Library only" and notification access on | Vellum is updated to the next version | All of it is the same, badges show, and the user gave no access again |
| EX-9 | RULE-4 | boundary | The arrangement was kept by version 0.1 | The user installs version 0.5 directly | Every item is in its place |
| EX-10 | RULE-5 | positive | Page 1 has Maps in place 9 and a Clock widget in places 1, 2, 5 and 6 | Vellum fails 3 times in 60 seconds and starts | Maps is in place 9 and opens with a tap, places 1, 2, 5 and 6 are empty, and the safe start text shows |
| EX-11 | RULE-5 | negative | Vellum failed 2 times in 60 seconds, and a third time 61 seconds after the first | Vellum starts | The start is the usual one |
| EX-12 | RULE-5 | negative | The phone stopped Vellum 5 times to free memory | Vellum starts | The start is the usual one |
| EX-13 | RULE-6 | positive | A safe start is on, after EX-10 | The user taps "Try again" and Vellum does not fail | The Clock is in places 1, 2, 5 and 6 and the picked wallpaper shows |
| EX-14 | RULE-6 | boundary | A safe start is on | The phone restarts | The safe start is on |
| EX-15 | RULE-7 | positive | Page 1 has 20 apps and a Weather widget whose app has not answered | Vellum starts | The 20 apps appear at the same moment, with the last picture of the widget or an empty glass in its places |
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
| QC-1 | Functional suitability | All 16 examples and 3 state rows pass in the automated run: 19 of 19. |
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
Kept: whether the offer was shown, whether the last loss was told, the times of the last three failures, and whether a safe start is on. Read and never kept: whether Vellum is the home app.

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
- **AC-8** (EX-8): Given 5 pages, 3 folders, 4 widgets, a photo as wallpaper, "New apps" at "App Library only" and notification access on, when Vellum is updated to the next version, then All of it is the same, badges show, and the user gave no access again.
- **AC-9** (EX-9): Given The arrangement was kept by version 0.1, when The user installs version 0.5 directly, then Every item is in its place.
- **AC-10** (EX-10): Given Page 1 has Maps in place 9 and a Clock widget in places 1, 2, 5 and 6, when Vellum fails 3 times in 60 seconds and starts, then Maps is in place 9 and opens with a tap, places 1, 2, 5 and 6 are empty, and the safe start text shows.
- **AC-11** (EX-11): Given Vellum failed 2 times in 60 seconds, and a third time 61 seconds after the first, when Vellum starts, then The start is the usual one.
- **AC-12** (EX-12): Given The phone stopped Vellum 5 times to free memory, when Vellum starts, then The start is the usual one.
- **AC-13** (EX-13): Given A safe start is on, after EX-10, when The user taps "Try again" and Vellum does not fail, then The Clock is in places 1, 2, 5 and 6 and the picked wallpaper shows.
- **AC-14** (EX-14): Given A safe start is on, when The phone restarts, then The safe start is on.
- **AC-15** (EX-15): Given Page 1 has 20 apps and a Weather widget whose app has not answered, when Vellum starts, then The 20 apps appear at the same moment, with the last picture of the widget or an empty glass in its places.
- **AC-16** (EX-16): Given Page 1 has 24 apps, when Vellum starts, then At no moment does the page show more than 0 and fewer than 24 apps.
- **AC-17** (ST-1): Given the transition Start to usual start, then allowed: Yes, unless a safe start is on.
- **AC-18** (ST-2): Given the transition Usual start to safe start, then allowed: Yes, only after 3 failures within 60 seconds.
- **AC-19** (ST-3): Given the transition Safe start to usual start, then allowed: Yes, only by "Try again".
