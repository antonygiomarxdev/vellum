# FRD-08: Edit menu and settings

Status: Draft

## Summary

In edit mode an Edit button opens a menu with "Add widget", "Wallpaper" and "Settings". The settings hold what the user decides once: where new apps go, and whether Vellum may read notifications, which badges need. Each choice acts at once, and refusing the access leaves everything else working.

Last change: 2026-12-24, the row that turns the numbers off, defined in FRD-05 (D-45); before, the way back from the phone's screens

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-11, R-HOME-16, R-HOME-23.

## Behavior
**Going home** and **going back** mean what they mean in [FRD-01](FRD-01-pages-and-dock.md). The **Edit button** is the one [FRD-02](FRD-02-arranging.md) shows in edit mode next to Done. The **settings** are a screen of Vellum. The **phone's page** is the one of the phone's settings where the user gives or takes notification access; Vellum cannot change that access itself. The rows of the settings, from the top: "Icon size" and "Names under icons" ([FRD-12](FRD-12-names-and-icon-size.md)), "New apps", "Notification access", "Numbers on icons" ([FRD-05](FRD-05-badges.md)), "Home app" ([FRD-09](FRD-09-vellum-as-the-home-app.md)), "Show numbers in App Library" (R-LIBRARY-12) and "Contacts in search" (R-LIBRARY-27). Only "New apps" and "Notification access" are defined here; a row shows from the version that has its feature.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-08-1 | WHEN | WHEN the user taps the Edit button, the system shall open the edit menu with "Add widget", "Wallpaper" and "Settings". |
| FR-HOME-08-2 | WHEN | WHEN the user chooses an entry of the edit menu, the system shall close the menu and open the list of widgets (FRD-06), the photo picker (FRD-07) or the settings. |
| FR-HOME-08-3 | WHEN | WHEN the user closes the menu without choosing an entry, or closes the settings, the system shall show the page that was open, with edit mode on. |
| FR-HOME-08-4 | WHEN | WHEN the user picks a value of "New apps", the system shall apply it from that moment and keep it after a restart. |
| FR-HOME-08-5 | always | The system shall show in the settings whether it has notification access. |
| FR-HOME-08-6 | WHEN | WHEN the user taps "Notification access", the system shall open the phone's page for it. |
| FR-HOME-08-7 | WHEN | WHEN the phone's page closes and Vellum shows again, the system shall show the settings with the present state of the access. |
| FR-HOME-08-8 | IF | IF the phone's page cannot be opened THEN the system shall say where to find it. |
| FR-HOME-08-9 | IF | IF Vellum stops being in front while the edit menu or the settings are open, other than for a screen of FRD-02 RULE-2, THEN the system shall close them and end edit mode. |

| Text | English | Spanish |
|---|---|---|
| Buttons of edit mode | "Edit", "Done" | "Editar", "Listo" |
| Edit menu | "Add widget", "Wallpaper", "Settings" | "Agregar widget", "Fondo de pantalla", "Ajustes" |
| New apps | "New apps": "Add to Home Screen", "App Library only" | "Apps nuevas": "Agregar al inicio", "Solo en la Biblioteca de apps" |
| Access | "Notification access": "On", "Off" | "Acceso a notificaciones": "Activado", "Desactivado" |
| Under it, when off | "Needed for the numbers on icons and for the notification center. If the phone blocks it, open Vellum's app info, tap the three dots and allow restricted settings." | "Hace falta para los números de los iconos y para el centro de notificaciones. Si el teléfono lo bloquea, abre la información de la app Vellum, toca los tres puntos y permite los ajustes restringidos." |
| Failure | "Open the phone's settings and search for notification access" | "Abre los ajustes del teléfono y busca el acceso a notificaciones" |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The Edit button shows only in edit mode, while no folder and no page overview is open. The menu has always the same three entries in the same order. Going home, going back or a tap outside closes only the menu. | FR-HOME-08-1, FR-HOME-08-2, FR-HOME-08-3 |
| RULE-2 | The settings open over edit mode. Going back or going home closes only them; there is nothing to save. | FR-HOME-08-2, FR-HOME-08-3 |
| RULE-3 | "New apps" starts at "Add to Home Screen". A change acts on apps whose install starts after it and moves none that is already in the phone (FRD-04 RULE-11). An app already on its way (FRD-11) keeps what was decided when it started; one whose install is not announced, or that is turned on again, follows the value at the moment it appears. | FR-HOME-08-4 |
| RULE-4 | Vellum never asks for notification access by itself, neither at the first start nor later. The state shown is always the phone's, also when it changed elsewhere, and it is never kept. | FR-HOME-08-5, FR-HOME-08-6, FR-HOME-08-7 |
| RULE-5 | This holds for the phone's page and for every other screen of FRD-02 RULE-2 that opens from the settings. When that screen closes, the settings show again, with edit mode on behind them: by going back, by its own arrow or buttons, or by an answer or a pick, however long the user was there and also if the screen turned off meanwhile. Going home from it, or opening Vellum again, shows the page that was open, without the settings and with edit mode off; so does any return after the phone stopped Vellum to free memory. | FR-HOME-08-6, FR-HOME-08-7, FR-HOME-08-8 |
| RULE-6 | When the screen turns off or something else fills it while the menu or the settings are in front, the menu and the settings close and edit mode ends (FRD-02 RULE-11 and FR-HOME-02-18). A value already picked is kept. The system shade over Vellum closes nothing. | FR-HOME-08-9 |

In the examples page 2 is open and edit mode is on, unless stated.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Nothing is open over the page | The user taps "Edit" | The menu shows "Add widget", "Wallpaper" and "Settings", in that order |
| EX-2 | RULE-1 | negative | Edit mode is off | The user looks at page 2 | There is no Edit button |
| EX-3 | RULE-1 | boundary | The edit menu is open | The user goes home | The menu closes; page 2 is open and edit mode is on |
| EX-4 | RULE-1 | positive | The edit menu is open | The user chooses "Add widget" | The menu closes and the list of widgets opens |
| EX-5 | RULE-2 | positive | The settings are open | The user goes back | Page 2 is open and edit mode is on |
| EX-6 | RULE-2 | negative | The settings are open and the user picked "App Library only" | The user goes home without anything else | The settings close, page 2 is open with edit mode on, and "New apps" is "App Library only" |
| EX-7 | RULE-3 | positive | The user picked "App Library only", and Vellum restarted | The user installs Taxi | Taxi is on no home page and is in the App Library |
| EX-8 | RULE-3 | boundary | Vellum has just started for the first time | The user opens the settings | "New apps" is "Add to Home Screen" |
| EX-9 | RULE-3 | negative | Bank was installed under "Add to Home Screen" and is on page 3 | The user picks "App Library only" | Bank stays on page 3 |
| EX-10 | RULE-4 | positive | Vellum has no access and Mail has 2 active notifications | The user taps "Notification access", gives it on the phone's page and goes back | The settings show "On", and Mail shows 2 on its page |
| EX-11 | RULE-4 | negative | Vellum has never had access and edit mode is off | The user uses Vellum for a day without opening the settings or the notification center | No question and no message about notifications appears |
| EX-12 | RULE-4 | boundary | The settings said "On" when the user last saw them | The user takes the access away in the phone's settings, then opens the settings of Vellum | They show "Off" with the text under it |
| EX-13 | RULE-4 | negative | Vellum has no access and the user opened the phone's page | The user goes back without giving it | The settings show "Off", and everything of the home pages but badges works |
| EX-14 | RULE-5 | positive | The phone's page is open, opened from the settings | The user goes back | The settings are open; closing them shows page 2 with edit mode on |
| EX-15 | RULE-5 | boundary | The phone's page is open, opened from the settings | The user goes home | Page 2 is open, the settings are closed and edit mode is off |
| EX-16 | RULE-5 | negative | The phone cannot open its page for notification access | The user taps "Notification access" | The settings stay open with "Open the phone's settings and search for notification access" |
| EX-17 | RULE-1 | negative | Edit mode is on and the folder Work is open | The user looks for the Edit button, then closes the folder | There is none while the folder is open; once it is closed the button shows |
| EX-18 | RULE-6 | positive | The settings are open and the user picked "App Library only" | A call fills the screen, and the user then goes home | Page 2 is open, the settings are closed, edit mode is off and "New apps" is "App Library only" |
| EX-19 | RULE-6 | boundary | The edit menu is open | The screen turns off, and the user turns it on and unlocks the phone | Page 2 is open with no menu, and edit mode is off |
| EX-20 | RULE-6 | negative | The settings are open | The user opens the system shade and closes it | The settings are still open; closing them shows page 2 with edit mode on |
| EX-21 | RULE-3 | boundary | "New apps" is "App Library only" and Taxi is on its way | The user picks "Add to Home Screen", the phone restarts and the install ends | Taxi is on no home page and is in the App Library |

## Decision table
n/a: each entry and each setting acts alone; no result depends on two conditions.

## States
What is open over the page in edit mode.

```mermaid
stateDiagram-v2
  state "Edit mode" as Edit
  state "Edit menu" as Menu
  state "Settings" as Set
  state "Phone's page" as Phone
  state "Edit mode off" as Off
  Edit --> Menu: Edit button (ST-1)
  Menu --> Edit: closed (ST-2)
  Menu --> Set: Settings (ST-3)
  Set --> Edit: closed (ST-4)
  Set --> Phone: Notification access (ST-5)
  Phone --> Set: going back (ST-6)
  Phone --> Off: going home (ST-7)
  Menu --> Off: Vellum leaves the front (ST-9)
  Set --> Off: Vellum leaves the front (ST-9)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | Edit mode to edit menu | Yes, by the Edit button |
| ST-2 | Edit menu to edit mode | Yes, by going home, going back or a tap outside |
| ST-3 | Edit menu to settings | Yes, by "Settings" |
| ST-4 | Settings to edit mode | Yes, by going home or going back |
| ST-5 | Settings to the phone's page | Yes, by "Notification access" |
| ST-6 | Phone's page to settings | Yes, when that page closes, with the present state |
| ST-7 | Phone's page to edit mode off | Yes, by going home or by opening Vellum again |
| ST-8 | Edit mode off to edit menu or settings | No: edit mode comes first |
| ST-9 | Edit menu or settings to edit mode off | Yes, when Vellum stops being in front, as RULE-6 says |

## Invariants
- INV-81: the settings never show an access that the phone does not report at that moment.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 21 examples and 9 state rows pass in the automated run: 30 of 30. |
| QC-2 | Performance efficiency | The menu and the settings each show within 100 milliseconds of the tap in 95 of 100 tries on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | On the Pixel 9 Pro XL, with Vellum installed from its file, the access can be given by following only the texts on screen: 1 of 1, checked by hand. |
| QC-4 | Interaction capability | A screen reader user reaches and changes both settings, 2 of 2 checked by hand; every control is at least 48 units high and wide. |
| QC-5 | Reliability | After 100 restarts right after changing "New apps", the last value picked is kept 100 times. |
| QC-6 | Security | Vellum asks for notification access by itself 0 times, tested in EX-11. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest and in both languages, 0 texts are cut, checked on screenshots. |
| QC-9 | Safety | n/a: no choice here deletes anything. |

## Cross-cutting
- CC-1 applies: notification access is optional and given only on the phone's page (RULE-4).
- CC-2 applies: this feature reads no notification, only whether the access exists.
- CC-3 applies: QC-4 and QC-8.
- CC-4 applies: every text of the table exists in both languages.
- CC-5 applies: QC-2 is the budget.
- CC-6 applies, pages read on 2026-12-21 through the [iOS behavior reference](../../research/ios-reference.md):
  - An Edit button in edit mode leads to adding a widget: [Widgets article](https://support.apple.com/en-us/118610).
  - Difference: on iOS the wallpaper, new apps and badges are in the settings of the phone. A launcher has no place there, so Vellum has its own (D-31).
  - Not verified on the phone: that Android blocks this access for an app installed from a file until the user allows restricted settings. [Google's page](https://support.google.com/android/answer/12623953?hl=en) describes the step and does not name this access.

## Information
Kept: the value of "New apps", and for each app on its way the value when its install started, until it ends. Read and never kept: whether Vellum has notification access.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Nothing is open over the page, when The user taps "Edit", then The menu shows "Add widget", "Wallpaper" and "Settings", in that order.
- **AC-2** (EX-2): Given Edit mode is off, when The user looks at page 2, then There is no Edit button.
- **AC-3** (EX-3): Given The edit menu is open, when The user goes home, then The menu closes; page 2 is open and edit mode is on.
- **AC-4** (EX-4): Given The edit menu is open, when The user chooses "Add widget", then The menu closes and the list of widgets opens.
- **AC-5** (EX-5): Given The settings are open, when The user goes back, then Page 2 is open and edit mode is on.
- **AC-6** (EX-6): Given The settings are open and the user picked "App Library only", when The user goes home without anything else, then The settings close, page 2 is open with edit mode on, and "New apps" is "App Library only".
- **AC-7** (EX-7): Given The user picked "App Library only", and Vellum restarted, when The user installs Taxi, then Taxi is on no home page and is in the App Library.
- **AC-8** (EX-8): Given Vellum has just started for the first time, when The user opens the settings, then "New apps" is "Add to Home Screen".
- **AC-9** (EX-9): Given Bank was installed under "Add to Home Screen" and is on page 3, when The user picks "App Library only", then Bank stays on page 3.
- **AC-10** (EX-10): Given Vellum has no access and Mail has 2 active notifications, when The user taps "Notification access", gives it on the phone's page and goes back, then The settings show "On", and Mail shows 2 on its page.
- **AC-11** (EX-11): Given Vellum has never had access and edit mode is off, when The user uses Vellum for a day without opening the settings or the notification center, then No question and no message about notifications appears.
- **AC-12** (EX-12): Given The settings said "On" when the user last saw them, when The user takes the access away in the phone's settings, then opens the settings of Vellum, then They show "Off" with the text under it.
- **AC-13** (EX-13): Given Vellum has no access and the user opened the phone's page, when The user goes back without giving it, then The settings show "Off", and everything of the home pages but badges works.
- **AC-14** (EX-14): Given The phone's page is open, opened from the settings, when The user goes back, then The settings are open; closing them shows page 2 with edit mode on.
- **AC-15** (EX-15): Given The phone's page is open, opened from the settings, when The user goes home, then Page 2 is open, the settings are closed and edit mode is off.
- **AC-16** (EX-16): Given The phone cannot open its page for notification access, when The user taps "Notification access", then The settings stay open with "Open the phone's settings and search for notification access".
- **AC-17** (EX-17): Given Edit mode is on and the folder Work is open, when The user looks for the Edit button, then closes the folder, then There is none while the folder is open; once it is closed the button shows.
- **AC-18** (EX-18): Given The settings are open and the user picked "App Library only", when A call fills the screen, and the user then goes home, then Page 2 is open, the settings are closed, edit mode is off and "New apps" is "App Library only".
- **AC-19** (EX-19): Given The edit menu is open, when The screen turns off, and the user turns it on and unlocks the phone, then Page 2 is open with no menu, and edit mode is off.
- **AC-20** (EX-20): Given The settings are open, when The user opens the system shade and closes it, then The settings are still open; closing them shows page 2 with edit mode on.
- **AC-21** (EX-21): Given "New apps" is "App Library only" and Taxi is on its way, when The user picks "Add to Home Screen", the phone restarts and the install ends, then Taxi is on no home page and is in the App Library.
- **AC-22** (ST-1): Given the transition Edit mode to edit menu, then allowed: Yes, by the Edit button.
- **AC-23** (ST-2): Given the transition Edit menu to edit mode, then allowed: Yes, by going home, going back or a tap outside.
- **AC-24** (ST-3): Given the transition Edit menu to settings, then allowed: Yes, by "Settings".
- **AC-25** (ST-4): Given the transition Settings to edit mode, then allowed: Yes, by going home or going back.
- **AC-26** (ST-5): Given the transition Settings to the phone's page, then allowed: Yes, by "Notification access".
- **AC-27** (ST-6): Given the transition Phone's page to settings, then allowed: Yes, when that page closes, with the present state.
- **AC-28** (ST-7): Given the transition Phone's page to edit mode off, then allowed: Yes, by going home or by opening Vellum again.
- **AC-29** (ST-8): Given the transition Edit mode off to edit menu or settings, then allowed: No: edit mode comes first.
- **AC-30** (ST-9): Given the transition Edit menu or settings to edit mode off, then allowed: Yes, when Vellum stops being in front, as RULE-6 says.
