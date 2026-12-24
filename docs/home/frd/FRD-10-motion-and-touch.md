# FRD-10: Motion and touch

Status: Draft

## Summary

An app grows out of its icon when it opens and shrinks back towards it, as far as the phone allows: the phone draws both movements, and Vellum tells it where the icon is. Every touch gets an answer the user sees at once, and the moments that matter when arranging are also felt as a short vibration. Any movement of Vellum's own can be caught midway.

Last change: 2026-12-24, touches in the App Library and the dock while things move, all controls, and vibration with a screen reader; before, how an app opens and closes (D-44)

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-27.

## Behavior
**Touch distance** and **long press time** mean what they mean in [FRD-01](FRD-01-pages-and-dock.md). A **tick** is one short, light vibration; a **thump** is one stronger one. The phone decides whether it vibrates at touches at all, and Vellum follows it.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-10-1 | WHEN | WHEN the user opens an app from an icon, the system shall ask the phone to grow the app out of that icon, and accept the phone's own movement where it does not. |
| FR-HOME-10-2 | WHILE | WHILE a finger rests on an app, a folder or a control of Vellum's own, the system shall show it darker. |
| FR-HOME-10-3 | WHEN | WHEN the finger leaves it or moves beyond the touch distance, the system shall show it as before. |
| FR-HOME-10-4 | WHEN | WHEN a row of the vibration table happens, the system shall vibrate as that row says. |
| FR-HOME-10-5 | WHERE | WHERE the phone has touch vibration off, the system shall not vibrate. |
| FR-HOME-10-6 | WHEN | WHEN the user touches something that is moving by itself, the system shall let the new touch take over from where it is. |
| FR-HOME-10-7 | WHERE | WHERE the phone removes animations, the system shall change what it shows without movement. |
| FR-HOME-10-8 | WHEN | WHEN the user goes home from an app, or back out of it, the system shall tell the phone the place RULE-6 says, so that the app shrinks towards it. |

| Moment | Vibration |
|---|---|
| A menu opens by a long press (FRD-04) | thump |
| Edit mode starts by a long press on an empty part (FRD-02), or by a finger that rests on after a menu opened (FRD-04) | thump |
| An item is lifted, edit mode starting with it or not (FRD-02) | thump |
| The item in hand has stayed 0.2 seconds on a middle where a drop would make or enter a folder or a widget stack | tick |
| The finger lets the item go, also when the item returns to its place | tick |
| A swipe, or the next and previous of a screen reader, changes the widget a stack shows (FRD-06) | tick |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The place given to the phone is that of the icon the user tapped: on the page, in the dock, in a folder, in the App Library or in search. For an app's action or a widget it is that row or widget. The phone may still open the app with a movement of its own (D-44); Vellum adds none over it. | FR-HOME-10-1 |
| RULE-2 | What is touched darkens within 17 milliseconds of the touch. A control is anything of Vellum's own that acts on a tap: buttons, entries of menus and lists, rows of settings, minus badges, check marks, the page indicator, the marks and the name of an open folder, the search field, and the spot with small icons of a category. Widgets do not darken: what they show is their app's. A drag of the pages that began on an icon stops darkening it, and a touch that only stops something moving darkens nothing. | FR-HOME-10-2, FR-HOME-10-3 |
| RULE-3 | Each moment vibrates once each time it happens: a finger that leaves a middle, comes back and stays again ticks again. An interrupted drag (FRD-02 RULE-11), and one whose item is gone, end without a vibration. With a screen reader, "Move" vibrates as a lift, and every action that ends the move as a drop, "Cancel move" included. In "Edit stack" (FRD-06), taking a row to reorder it or drag it out is a lift, and letting it go a drop. | FR-HOME-10-4, FR-HOME-10-5 |
| RULE-4 | No touch waits for a movement of Vellum's own to end. A touch goes to what is drawn under the finger at that moment: an icon that is sliding counts where it is seen, and something that is closing no longer counts, so the touch goes to what is behind it. One exception: a tap on home pages, folder pages, the widget page, the App Library, an open category, a stack or a list that is moving only stops it, and so does a tap on the dock while the home pages move (FRD-01 RULE-4, FRD-13 RULE-2). | FR-HOME-10-6 |
| RULE-5 | Without animations, what shows at the end is the same, and vibration stays. What a finger set going, the widget page, the App Library, an open category or a list, still slows down as the phone's lists do, and still gives at its ends. | FR-HOME-10-7 |
| RULE-6 | The place is that of the app's icon on what Vellum shows again (FRD-01 RULE-8): the page and the dock, or the App Library; the first one in reading order, the page before the dock. With a folder open, only the icons in it count. If the app is only inside a closed folder that shows, it is that folder; if it is only one of the small icons of a category, it is the spot those share. If neither shows, Vellum gives no place, and the page does not change to look for it. The app may fade out before it reaches the place (D-44). Everything Vellum shows is there from the first moment, that icon included, unless the phone had stopped Vellum to free memory (FRD-09). | FR-HOME-10-8 |

In the examples touch vibration is on and animations are not removed, unless stated.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Maps is in place 9 of page 2 | The user taps Maps | The phone is given place 9, and Maps opens |
| EX-2 | RULE-1 | boundary | Maps is in the open folder Travel | The user taps Maps | The phone is given the place of the icon inside the folder, not that of the folder |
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
| EX-13 | RULE-1 | boundary | The phone opens Maps with a movement of its own | The user taps Maps | Maps opens, and no icon and no page of Vellum moves by itself |
| EX-14 | RULE-6 | positive | Maps was opened from place 9 of page 2 | The user goes home | Page 2 shows, the phone is given place 9, and the icon of Maps is there from the first moment |
| EX-15 | RULE-6 | boundary | Page 1 is open, and Maps, which is only in the closed folder Travel of page 1, was opened from a notification | The user goes home | The phone is given the place of Travel, and the folder stays closed |
| EX-16 | RULE-6 | negative | Page 1 is open, and Maps, which is only on page 3, was opened from a notification | The user goes home | Page 1 shows, and the phone is given no place |
| EX-17 | RULE-4 | boundary | The folder Travel is closing over the page, and Mail is behind it | The user taps where Mail is, while the folder is still seen there | Mail opens, and Travel stays closed |
| EX-18 | RULE-3 | boundary | Maps is in hand, lifted already | A call fills the screen | Maps is back in its place, with no vibration |
| EX-19 | RULE-2 | positive | Edit mode is on | The user puts a finger on "Done", then on a closed folder, then on a widget | "Done" and the folder are darker while touched; the widget is not |

## Decision table
n/a: each moment acts alone.

## States
n/a: movement leads between the states other FRDs define and adds none.

## Invariants
n/a: this feature keeps nothing and moves no item.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 19 examples pass in the automated run: 19 of 19. |
| QC-2 | Performance efficiency | 100 app opens, 100 folder openings and 100 lifts run at 120 Hz with under 1% janky frames, and an icon darkens within 17 milliseconds of the touch in 95 of 100, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | Every row of the vibration table is felt on the Pixel 9 Pro XL, 6 of 6 checked by hand. |
| QC-4 | Interaction capability | The owner, trying it for one day, finds 0 touches on an app, a folder or a control without an answer. |
| QC-5 | Reliability | 200 taps at random moments, while a folder, a menu or an icon is moving, lose 0 taps; the movement of an app is the phone's (D-44). |
| QC-6 | Security | n/a: it handles no data and asks for no access the user must grant. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With animations removed, 0 elements move by themselves but what RULE-5 allows, checked on a recording. |
| QC-9 | Safety | n/a: nothing here changes or deletes anything. |

## Cross-cutting
- CC-1 n/a: no access is asked for.
- CC-2 n/a: no notification content.
- CC-3 applies: RULE-5.
- CC-4 n/a: it has no text.
- CC-5 applies: QC-2.
- CC-6 applies. Apple's pages: the phone vibrates when an icon is touched and held, and a switch turns it off ([sounds and vibrations](https://support.apple.com/guide/iphone/change-sounds-and-vibrations-iph07c867f28/ios)); transitions zoom or slide, less so with reduced motion ([motion](https://support.apple.com/en-us/111781)).
  - Difference: on the iPhone the app always grows from its icon and lands on it. On the owner's phone it opened with the phone's own movement and faded out near the icon ([phone trial](../../research/2026-12-21-phone-trial.md)); the owner accepted it (D-44).
  - Not verified on an iPhone: what the way back does for an app inside a folder or on another page, darkening the icon, and every vibration but the first.

## Information
Read and never kept: the place of the app's icon, whether the phone vibrates at touches and whether it removes animations.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Maps is in place 9 of page 2, when The user taps Maps, then The phone is given place 9, and Maps opens.
- **AC-2** (EX-2): Given Maps is in the open folder Travel, when The user taps Maps, then The phone is given the place of the icon inside the folder, not that of the folder.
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
- **AC-13** (EX-13): Given The phone opens Maps with a movement of its own, when The user taps Maps, then Maps opens, and no icon and no page of Vellum moves by itself.
- **AC-14** (EX-14): Given Maps was opened from place 9 of page 2, when The user goes home, then Page 2 shows, the phone is given place 9, and the icon of Maps is there from the first moment.
- **AC-15** (EX-15): Given Page 1 is open, and Maps, which is only in the closed folder Travel of page 1, was opened from a notification, when The user goes home, then The phone is given the place of Travel, and the folder stays closed.
- **AC-16** (EX-16): Given Page 1 is open, and Maps, which is only on page 3, was opened from a notification, when The user goes home, then Page 1 shows, and the phone is given no place.
- **AC-17** (EX-17): Given The folder Travel is closing over the page, and Mail is behind it, when The user taps where Mail is, while the folder is still seen there, then Mail opens, and Travel stays closed.
- **AC-18** (EX-18): Given Maps is in hand, lifted already, when A call fills the screen, then Maps is back in its place, with no vibration.
- **AC-19** (EX-19): Given Edit mode is on, when The user puts a finger on "Done", then on a closed folder, then on a widget, then "Done" and the folder are darker while touched; the widget is not.
