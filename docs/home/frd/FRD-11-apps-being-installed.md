# FRD-11: Apps being installed

Status: Draft

## Summary

An app that is being downloaded or installed for the first time shows where it will be, dimmed and with its progress, so the user sees it is coming. When it is ready it is the same icon in the same place. If the install is cancelled or fails, the place is empty again and nothing else moved.

Last change: 2026-12-24, folders and edit mode with an app on its way, the texts without a name, and other gaps of the independent review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-29.

## Behavior
An app is **on its way** from when the phone tells Vellum it is being installed, while the phone does not have it, until it can be opened or the install ends without it. **Dimmed**, **last page** and **first empty place** mean what they mean in [FRD-04](FRD-04-app-menu-and-removing.md).

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-11-1 | WHEN | WHEN an app starts being on its way, the system shall place it where the decision table of FRD-04 places a new app. |
| FR-HOME-11-2 | WHILE | WHILE an app is on its way, the system shall show it dimmed with the progress the phone reports. |
| FR-HOME-11-3 | WHEN | WHEN the app can be opened, the system shall show its own icon in the place it had. |
| FR-HOME-11-4 | IF | IF the install ends without the app THEN the system shall remove it from its place. |
| FR-HOME-11-5 | WHEN | WHEN the user taps an app on its way outside edit mode, the system shall say that it is being installed. |

| Text | English | Spanish |
|---|---|---|
| Its name, when the phone gives none | "Installing" | "Instalando" |
| After a tap | "Taxi is being installed"; without a name, "This app is being installed" | "Se está instalando Taxi"; "Se está instalando esta app" |
| Question on removing it | "Remove Taxi?", or "Remove this app?" without a name; "It goes on installing and will be in the App Library." | "¿Quitar Taxi?", "¿Quitar esta app?"; "Se sigue instalando y estará en la Biblioteca de apps." |
| Read by a screen reader | "Taxi, installing, 40%"; without a figure, "Taxi, installing"; without a name, "Installing, 40%"; without either, "Installing" | "Taxi, instalando, 40%"; "Taxi, instalando"; "Instalando, 40%"; "Instalando" |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | An app on its way takes a place as any app: the user can move it, it goes into folders and makes them, counting as an app that declares no category, and it is placed once. With "App Library only" it shows nowhere until it is ready. | FR-HOME-11-1, FR-HOME-11-3 |
| RULE-2 | The icon and the name are the ones the phone gives. Without an icon it shows an empty outline; without a name, it is called "Installing". Without a progress figure it shows only dimmed. A screen reader reads the text of the table in place of "not available now" (FRD-04). | FR-HOME-11-2, FR-HOME-11-5 |
| RULE-3 | A failed or cancelled install empties the place and moves nothing (FRD-04 RULE-5 and RULE-6). So does one whose app has nothing to open; an app that is away keeps its place (FRD-04 RULE-9). In hand, it follows FRD-04 RULE-14. An install ends without the app when no install of it is left. Its open menu or question closes, also when the app becomes ready. At each start Vellum asks the phone what is still on its way. Where an app goes is decided once, when it is announced, and kept until the install ends, also that it has no place or that the user removed it or the page it was on: neither a start nor the end of the install places it again. | FR-HOME-11-4 |
| RULE-4 | An app the phone does not announce appears once installed, as FRD-04 says. An install for which the phone does not say which app it is counts as not announced until it does. An update of an app already there follows FRD-04 RULE-9. | FR-HOME-11-1 |
| RULE-5 | An app on its way has no actions, and removing it offers only "Remove from Home Screen" and "Cancel". Once removed, it goes on and is only in the App Library when ready. | FR-HOME-11-1, FR-HOME-11-3 |

In the examples new apps go to the Home Screen, and place 4 is the first empty one of the last page.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Taxi is not on the phone | The user installs Taxi from the store | Taxi is in place 4 dimmed, then in place 4 with its own icon, and only once |
| EX-2 | RULE-1 | boundary | Taxi is on its way in place 4 | The user moves it to place 9 of page 1 before it ends | Taxi is ready in place 9 of page 1, and place 4 is empty |
| EX-3 | RULE-1 | negative | New apps go to the App Library only | The user installs Taxi | It is on no home page; it is in the App Library once it is ready |
| EX-4 | RULE-2 | positive | The phone reports 40% for Taxi | The user looks at it | It is dimmed and shows 40% of its progress |
| EX-5 | RULE-2 | boundary | The phone gives no name, no icon and no figure for Taxi | The user taps it | It is an empty outline, and "This app is being installed" shows; in Spanish, "Se está instalando esta app" |
| EX-6 | RULE-3 | positive | Taxi is on its way in place 4 and Bank is in place 5 | The user cancels the install in the store | Place 4 is empty and Bank is in place 5 |
| EX-7 | RULE-3 | boundary | Taxi is on its way, alone on page 3 | The install fails | Page 3 is gone and nothing else moved |
| EX-8 | RULE-4 | positive | The phone announces nothing about Taxi | Taxi is installed | It appears in place 4 with its own icon |
| EX-9 | RULE-4 | negative | Maps is in place 5 of page 2 | Maps is updated | No second Maps appears |
| EX-10 | RULE-3 | negative | Glyphs, a keyboard with nothing to open, is on its way in place 4 | The install ends | Place 4 is empty |
| EX-11 | RULE-5 | positive | Taxi is on its way in place 4 | The user removes it from the Home Screen and the install ends | Place 4 is empty, and Taxi is in the App Library |
| EX-12 | RULE-5 | negative | Taxi is on its way in place 4 | The user long presses it | The menu shows no action of Taxi and no way to delete it from the phone |
| EX-13 | RULE-2 | negative | The phone gives the name and icon of Taxi, on its way | The user taps it | Nothing opens, and "Taxi is being installed" shows |
| EX-14 | RULE-3 | boundary | Taxi is on its way in place 4 | The user removes it, the phone restarts and the install ends | Taxi is on no home page and is in the App Library |
| EX-15 | RULE-3 | negative | "Remove Taxi?" is open while Taxi is on its way in place 4 | The install fails | The question closes and place 4 is empty |
| EX-16 | RULE-5 | boundary | Taxi is on its way in place 4 | The user chooses "Remove app" | "Remove Taxi?" shows "It goes on installing and will be in the App Library.", "Remove from Home Screen" and "Cancel" |
| EX-17 | RULE-3 | boundary | "Remove Taxi?" is open while Taxi is on its way in place 4 | The install ends and Taxi is ready | The question closes and Taxi is in place 4 with its own icon |

## Decision table
n/a: where it goes is decided by FRD-04.

## States
An app being installed for the first time.

```mermaid
stateDiagram-v2
  state "Not on the phone" as Absent
  state "On its way" as Coming
  state "Ready" as Ready
  [*] --> Absent
  Absent --> Coming: announced (ST-1)
  Coming --> Ready: can be opened (ST-2)
  Coming --> Absent: ends without the app (ST-3)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | Not on the phone to on its way | Yes, when the phone announces it |
| ST-2 | On its way to ready | Yes, in the same place |
| ST-3 | On its way to not on the phone | Yes, when the install ends without the app |

## Invariants
- INV-111: an app on its way and the same app once ready never show together.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 17 examples and 3 state rows pass in the automated run: 20 of 20. |
| QC-2 | Performance efficiency | Page swipes during an install stay at 120 Hz with under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | An app from the phone's store and one from a file: 2 of 2 end as one icon, checked by hand. |
| QC-4 | Interaction capability | A screen reader reads the name and the progress, checked by hand. |
| QC-5 | Reliability | 20 installs cancelled at random moments leave 0 icons behind. |
| QC-6 | Security | n/a: it only shows what the phone reports. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | Every text of the table fits, in both languages, with the system font at its largest, checked on screenshots. |
| QC-9 | Safety | n/a: it deletes nothing. |

## Cross-cutting
- CC-1 n/a: a home app needs no access the user must grant for this.
- CC-2 n/a: no notification content.
- CC-3 applies: QC-4 and QC-8.
- CC-4 applies: the texts of the table exist in both languages.
- CC-5 applies: QC-2.
- CC-6 applies: the progress on the icon is in [Get apps](https://support.apple.com/guide/iphone/get-apps-iphc90580097/ios). Difference: on iOS a download can be paused or cancelled from its icon (the lead's knowledge, L-4, not found on that page); here the store that runs the install does that (L-11). Not verified on an iPhone: moving it before it is ready, and what a cancelled one leaves.

## Information
For each app on its way: which app it is, its place, its progress, its icon and name when given, and where it was decided to go, no place and removed by the user included.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Taxi is not on the phone, when The user installs Taxi from the store, then Taxi is in place 4 dimmed, then in place 4 with its own icon, and only once.
- **AC-2** (EX-2): Given Taxi is on its way in place 4, when The user moves it to place 9 of page 1 before it ends, then Taxi is ready in place 9 of page 1, and place 4 is empty.
- **AC-3** (EX-3): Given New apps go to the App Library only, when The user installs Taxi, then It is on no home page; it is in the App Library once it is ready.
- **AC-4** (EX-4): Given The phone reports 40% for Taxi, when The user looks at it, then It is dimmed and shows 40% of its progress.
- **AC-5** (EX-5): Given The phone gives no name, no icon and no figure for Taxi, when The user taps it, then It is an empty outline, and "This app is being installed" shows; in Spanish, "Se está instalando esta app".
- **AC-6** (EX-6): Given Taxi is on its way in place 4 and Bank is in place 5, when The user cancels the install in the store, then Place 4 is empty and Bank is in place 5.
- **AC-7** (EX-7): Given Taxi is on its way, alone on page 3, when The install fails, then Page 3 is gone and nothing else moved.
- **AC-8** (EX-8): Given The phone announces nothing about Taxi, when Taxi is installed, then It appears in place 4 with its own icon.
- **AC-9** (EX-9): Given Maps is in place 5 of page 2, when Maps is updated, then No second Maps appears.
- **AC-10** (EX-10): Given Glyphs, a keyboard with nothing to open, is on its way in place 4, when The install ends, then Place 4 is empty.
- **AC-11** (EX-11): Given Taxi is on its way in place 4, when The user removes it from the Home Screen and the install ends, then Place 4 is empty, and Taxi is in the App Library.
- **AC-12** (EX-12): Given Taxi is on its way in place 4, when The user long presses it, then The menu shows no action of Taxi and no way to delete it from the phone.
- **AC-13** (EX-13): Given The phone gives the name and icon of Taxi, on its way, when The user taps it, then Nothing opens, and "Taxi is being installed" shows.
- **AC-14** (EX-14): Given Taxi is on its way in place 4, when The user removes it, the phone restarts and the install ends, then Taxi is on no home page and is in the App Library.
- **AC-15** (EX-15): Given "Remove Taxi?" is open while Taxi is on its way in place 4, when The install fails, then The question closes and place 4 is empty.
- **AC-16** (EX-16): Given Taxi is on its way in place 4, when The user chooses "Remove app", then "Remove Taxi?" shows "It goes on installing and will be in the App Library.", "Remove from Home Screen" and "Cancel".
- **AC-17** (EX-17): Given "Remove Taxi?" is open while Taxi is on its way in place 4, when The install ends and Taxi is ready, then The question closes and Taxi is in place 4 with its own icon.
- **AC-18** (ST-1): Given the transition Not on the phone to on its way, then allowed: Yes, when the phone announces it.
- **AC-19** (ST-2): Given the transition On its way to ready, then allowed: Yes, in the same place.
- **AC-20** (ST-3): Given the transition On its way to not on the phone, then allowed: Yes, when the install ends without the app.
