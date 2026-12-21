# FRD-10: Motion and touch

Status: Draft

## Summary

An app grows out of its icon when it opens. Every touch gets an answer the user sees at once, and the moments that matter when arranging are also felt as a short vibration. Any movement can be caught midway. How the way back from an app to its icon looks depends on the phone, and is tried on the owner's phone before this is approved.

Last change: 2026-12-21, first draft, from the gap review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-27.

## Behavior
**Touch distance** and **long press time** mean what they mean in [FRD-01](FRD-01-pages-and-dock.md). A **tick** is one short, light vibration; a **thump** is one stronger one. The phone decides whether it vibrates at touches at all, and Vellum follows it.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-10-1 | WHEN | WHEN the user opens an app from an icon, the system shall grow the app out of that icon. |
| FR-HOME-10-2 | WHILE | WHILE a finger rests on an icon, the system shall show it darker. |
| FR-HOME-10-3 | WHEN | WHEN the finger leaves the icon or moves beyond the touch distance, the system shall show the icon as before. |
| FR-HOME-10-4 | WHEN | WHEN a row of the vibration table happens, the system shall vibrate as that row says. |
| FR-HOME-10-5 | WHERE | WHERE the phone has touch vibration off, the system shall not vibrate. |
| FR-HOME-10-6 | WHEN | WHEN the user touches something that is moving by itself, the system shall let the new touch take over from where it is. |
| FR-HOME-10-7 | WHERE | WHERE the phone removes animations, the system shall change what it shows without movement. |

| Moment | Vibration |
|---|---|
| A menu opens by a long press (FRD-04) | thump |
| Edit mode starts by a long press (FRD-02) | thump |
| An item is lifted (FRD-02) | thump |
| The item in hand would make or enter a folder or a widget stack | tick |
| The item is dropped | tick |
| A widget stack changes widget (FRD-06) | tick |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The app grows from the icon the user tapped: on the page, in the dock, in a folder, in the App Library or in search. From an app's action or a widget it grows from that row or widget. | FR-HOME-10-1 |
| RULE-2 | The icon darkens within one picture of the screen after the touch. A drag of the pages that began on an icon stops darkening it. | FR-HOME-10-2, FR-HOME-10-3 |
| RULE-3 | Each moment vibrates once. A drag that stays under 0.2 seconds on the middle of each item it crosses does not vibrate, and a drag that ends where it began vibrates as a drop. | FR-HOME-10-4, FR-HOME-10-5 |
| RULE-4 | No touch waits for a movement to end. One exception: a tap on pages that are moving only stops them (FRD-01 RULE-4). | FR-HOME-10-6 |
| RULE-5 | Without animations, what shows at the end is the same, and vibration stays. | FR-HOME-10-7 |

In the examples touch vibration is on and animations are not removed, unless stated.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Maps is in place 9 of page 2 | The user taps Maps | The app grows from place 9 until it fills the screen |
| EX-2 | RULE-1 | boundary | Maps is in the open folder Travel | The user taps Maps | The app grows from its icon inside the folder, not from the folder |
| EX-3 | RULE-1 | negative | The phone refuses to open Maps | The user taps Maps | Nothing grows; the message of FRD-01 EX-18 shows |
| EX-4 | RULE-2 | positive | Page 2 is still | The user puts a finger on Maps and lifts it after 100 milliseconds | Maps is darker while the finger is down, and opens |
| EX-5 | RULE-2 | negative | Page 2 is still | The user puts a finger on Maps and drags left by 200 | Maps stops being darker once the finger passes the touch distance, and does not open |
| EX-6 | RULE-3 | positive | Edit mode is off | The user long presses Maps, holds it 0.5 seconds on the middle of Mail and drops it | It vibrates 4 times: menu, lift, folder and drop |
| EX-7 | RULE-3 | negative | Maps is in hand | The user carries it over 6 apps, 0.1 seconds on each | It does not vibrate |
| EX-8 | RULE-3 | negative | The phone has touch vibration off | The user long presses Maps | The menu opens with no vibration |
| EX-9 | RULE-4 | positive | A folder is closing | The user taps Maps on the page | Maps opens at once |
| EX-10 | RULE-4 | boundary | Page 2 is settling after a swipe | The user drags again | The pages follow the finger from where they were (FRD-01 RULE-2) |
| EX-11 | RULE-5 | positive | The phone removes animations | The user opens a folder and long presses an app | Both show complete at once, and the long press vibrates |
| EX-12 | RULE-5 | negative | The phone removes animations | The user drags the pages by 200 | The pages still follow the finger |

## Decision table
n/a: each moment acts alone.

## States
n/a: movement leads between the states other FRDs define and adds none.

## Invariants
n/a: this feature keeps nothing and moves no item.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 12 examples pass in the automated run: 12 of 12. |
| QC-2 | Performance efficiency | 100 app opens, 100 folder openings and 100 lifts run at 120 Hz with under 1% janky frames, and an icon darkens within 17 milliseconds of the touch in 95 of 100, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | Every row of the vibration table is felt on the Pixel 9 Pro XL, 6 of 6 checked by hand. |
| QC-4 | Interaction capability | The owner, trying it for one day, finds 0 touches without an answer. |
| QC-5 | Reliability | 200 taps at random moments, while a folder, a menu or an app is moving, lose 0 taps. |
| QC-6 | Security | n/a: it handles no data and asks for no access the user must grant. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With animations removed, 0 elements move by themselves, checked on a recording. |
| QC-9 | Safety | n/a: nothing here changes or deletes anything. |

## Cross-cutting
- CC-1 n/a: no access is asked for.
- CC-2 n/a: no notification content.
- CC-3 applies: RULE-5.
- CC-4 n/a: it has no text.
- CC-5 applies: QC-2.
- CC-6 applies. Apple's pages: the phone vibrates when an icon is touched and held, and a switch turns it off ([sounds and vibrations](https://support.apple.com/guide/iphone/change-sounds-and-vibrations-iph07c867f28/ios)); transitions zoom or slide, less so with reduced motion ([motion](https://support.apple.com/en-us/111781)).
  - Not verified on an iPhone: growing from the icon, darkening it, and every vibration but the first.

## Information
Read and never kept: whether the phone vibrates at touches and whether it removes animations.

## Open questions
- Q-1 (Owner: only a trial on the owner's phone can answer). How does an app return to its icon when the user goes home? The phone draws that movement, and lets a home app that is not its own only say where the icon is. Another launcher [reports flashes and uneven motion](https://docs.lawnchair.app/troubleshooting/gesture-navigation-issues). Recommendation: try it with a small test app first; then either the app shrinks to its icon, or the phone's plain movement stays and the difference from iOS is recorded.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Maps is in place 9 of page 2, when The user taps Maps, then The app grows from place 9 until it fills the screen.
- **AC-2** (EX-2): Given Maps is in the open folder Travel, when The user taps Maps, then The app grows from its icon inside the folder, not from the folder.
- **AC-3** (EX-3): Given The phone refuses to open Maps, when The user taps Maps, then Nothing grows; the message of FRD-01 EX-18 shows.
- **AC-4** (EX-4): Given Page 2 is still, when The user puts a finger on Maps and lifts it after 100 milliseconds, then Maps is darker while the finger is down, and opens.
- **AC-5** (EX-5): Given Page 2 is still, when The user puts a finger on Maps and drags left by 200, then Maps stops being darker once the finger passes the touch distance, and does not open.
- **AC-6** (EX-6): Given Edit mode is off, when The user long presses Maps, holds it 0.5 seconds on the middle of Mail and drops it, then It vibrates 4 times: menu, lift, folder and drop.
- **AC-7** (EX-7): Given Maps is in hand, when The user carries it over 6 apps, 0.1 seconds on each, then It does not vibrate.
- **AC-8** (EX-8): Given The phone has touch vibration off, when The user long presses Maps, then The menu opens with no vibration.
- **AC-9** (EX-9): Given A folder is closing, when The user taps Maps on the page, then Maps opens at once.
- **AC-10** (EX-10): Given Page 2 is settling after a swipe, when The user drags again, then The pages follow the finger from where they were (FRD-01 RULE-2).
- **AC-11** (EX-11): Given The phone removes animations, when The user opens a folder and long presses an app, then Both show complete at once, and the long press vibrates.
- **AC-12** (EX-12): Given The phone removes animations, when The user drags the pages by 200, then The pages still follow the finger.
