# FRD-12: Names and icon size

Status: Draft

## Summary

The home pages show icons without names, the look the owner approved on the phone. One setting shows the name below each item, and another makes the icons larger, which takes the names away as on iOS. Nothing moves when either changes, and the dock never shows names. The size and outline of the icons, the space between them and the dock keep the proportions of the iPhone.

Last change: 2026-12-23, names are off at first and have a setting of their own (D-41)

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-30.

## Behavior
The **name** of an app is the one the app gives the phone; that of a folder is the one of [FRD-03](FRD-03-folders.md); that of a widget is its app's, and of a widget stack, the app of the widget shown. The **settings** are those of [FRD-08](FRD-08-edit-menu-and-settings.md).

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-12-1 | WHERE | WHERE "Names under icons" is on and "Icon size" is "Small", the system shall show below each item of a home page its name. |
| FR-HOME-12-2 | WHERE | WHERE "Icon size" is "Large", the system shall show larger icons and no names on the home pages. |
| FR-HOME-12-3 | WHEN | WHEN the user changes "Icon size" or "Names under icons", the system shall apply it at once to every home page and folder, and keep it after a restart. |
| FR-HOME-12-4 | always | The system shall show no names in the dock, and the name of each app in an open folder. |
| FR-HOME-12-5 | WHEN | WHEN an app or the phone's language changes a name, the system shall show the new one. |
| FR-HOME-12-6 | always | The system shall size, outline and space the icons, the widgets and the dock as RULE-5 says. |

| Text | English | Spanish |
|---|---|---|
| Setting | "Icon size": "Small", "Large" | "Tamaño de los iconos": "Pequeño", "Grande" |
| Setting | "Names under icons" | "Nombres bajo los iconos" |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | "Icon size" starts at "Small" and "Names under icons" starts off. With "Large" the names setting shows as unavailable and keeps its value. A name takes one line; what does not fit is cut with "…". It never covers another item. | FR-HOME-12-1 |
| RULE-2 | Both settings change how items look and nothing else: places, pages, folders, the space between rows and the size of widgets stay. A screen reader always says the name. | FR-HOME-12-2, FR-HOME-12-3 |
| RULE-3 | The dock follows the icon size, always without names. An open folder always shows them. | FR-HOME-12-4 |
| RULE-4 | The user cannot rename an app, and a change of an app's name moves nothing. A folder's name does not follow the phone's language (FRD-03 RULE-2). | FR-HOME-12-5 |

| RULE-5 | With "Small", the measures below follow the width of the screen, each within 1 unit. The icon fills its whole outline: a round or older icon never shows as a circle beside square ones. A taller screen than the iPhone's leaves its extra height above and below the grid, never between the rows. | FR-HOME-12-6 |

| Measure (RULE-5) | Part of the screen's width | On a screen 448 wide |
|---|---|---|
| Side of an icon, page and dock | 15.5% | 69 |
| Corner of an icon | a quarter of its side | 17 |
| From the center of a column to the next | 22.9% | 103 |
| From the center of a row to the next | 24.7% | 111 |
| From the edge of the screen to the first icon | 8.0% | 36 |
| Small widget, both sides | 40.2% | 180 |
| Dock: width, height, space to the edges | 92.3%, 26.7%, 3.9% | 413, 119, 17 |

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Vellum has just started for the first time and Maps is on page 1 | The user looks at page 1 | Its icon shows with no name |
| EX-2 | RULE-1 | boundary | "Names under icons" is on and an app is named "International Weather Forecast" | The user looks at its page | One line shows, the start of the name and "…", and the names beside it are whole |
| EX-3 | RULE-2 | positive | "Names under icons" is on and Maps is in place 9 of page 2 | The user picks "Large" | Icons are larger, no name shows on any page, and Maps is in place 9 of page 2 |
| EX-4 | RULE-2 | negative | "Icon size" is "Large" and page 1 has 24 apps | The user looks at page 1 | It has the same 24 apps, 4 by 6 |
| EX-5 | RULE-1 | boundary | "Names under icons" is on and "Icon size" is "Large" | The user picks "Small" | The names show again on every page |
| EX-6 | RULE-3 | negative | "Names under icons" is on and Phone is in the dock | The user looks at the dock | Phone shows no name |
| EX-7 | RULE-3 | positive | "Names under icons" is off and page 1 has a folder with Maps | The user opens the folder | "Maps" shows below its icon |
| EX-8 | RULE-4 | positive | "Names under icons" is on and the phone is in English, with Clock and a folder named "Social" on page 1 | The user changes the phone to Spanish | The app shows "Reloj", the folder "Social", both in the same places |
| EX-9 | RULE-4 | negative | "Names under icons" is on and an update changes the name of Chat to "Messages Plus" | The user looks at the page | "Messages Plus" is in the place Chat had, and nothing was reordered |
| EX-10 | RULE-5 | positive | The screen is 448 wide and "Icon size" is "Small" | The user looks at a full page | Each icon is 69 wide with corners of 17, and the columns are 103 apart, center to center |
| EX-11 | RULE-5 | negative | Maps gives the phone a round icon and Notes a square one | The user looks at page 1 | Both fill the same outline of 69 by 69; neither is a circle |
| EX-12 | RULE-5 | boundary | The screen is 448 wide and 997 high, 24 taller in proportion than the iPhone's | The user looks at a full page | The rows are 111 apart, center to center, and the 24 are above and below the grid |

## Decision table
n/a: only one setting decides, and the dock never changes.

## States
n/a: two values of one setting, with no order between them.

## Invariants
- INV-121: a change of "Icon size" or "Names under icons" moves no item.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 12 examples pass in the automated run: 12 of 12. |
| QC-2 | Performance efficiency | With names on, 100 page swipes over 5 full pages run at 120 Hz with under 1% janky frames, and a change of size shows within 200 milliseconds, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | n/a: it uses only what each app gives the phone. |
| QC-4 | Interaction capability | A screen reader reads the name of every item with names on and off, checked by hand on one full page. |
| QC-5 | Reliability | After 100 restarts right after changing a setting of this feature, the last value is kept 100 times. |
| QC-6 | Security | n/a: it handles only names the phone already shows. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest, 0 names cover another item, checked on screenshots; over a light and a dark photo they keep the contrast of FRD-07 QC-8. |
| QC-9 | Safety | n/a: nothing is deleted or moved. |

## Cross-cutting
- CC-1 n/a: no access is asked for.
- CC-2 n/a: no notification content.
- CC-3 applies: QC-4 and QC-8.
- CC-4 applies: both settings exist in both languages; names are the apps' own.
- CC-5 applies: QC-2.
- CC-6 applies. In the large size the names disappear: [Customize apps and widgets](https://support.apple.com/guide/iphone/customize-apps-and-widgets-on-the-home-screen-iph385473442/ios), read on 2026-12-21.
  - Not verified on an iPhone: one line with "…", names under widgets, and a dock without them.
  - Measured, not stated by Apple: the values of RULE-5 come from [iPhone home screen measures](../../research/2026-12-21-iphone-home-measures.md). The size of the icons with "Large" is not measured yet.
  - Difference: on iOS the names show unless the icons are large. Here they are off at first, because the owner chose so after seeing the screen on the phone (D-41).
  - Difference: iOS sets the size from "Customize" in edit mode, with dark, clear and tinted icons beside it. Here it is a row of the settings, and icons keep their colors (D-25, D-31).

## Information
Kept: the values of "Icon size" and "Names under icons". Read: the name of each app and folder.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Vellum has just started for the first time and Maps is on page 1, when The user looks at page 1, then Its icon shows with no name.
- **AC-2** (EX-2): Given "Names under icons" is on and an app is named "International Weather Forecast", when The user looks at its page, then One line shows, the start of the name and "…", and the names beside it are whole.
- **AC-3** (EX-3): Given "Names under icons" is on and Maps is in place 9 of page 2, when The user picks "Large", then Icons are larger, no name shows on any page, and Maps is in place 9 of page 2.
- **AC-4** (EX-4): Given "Icon size" is "Large" and page 1 has 24 apps, when The user looks at page 1, then It has the same 24 apps, 4 by 6.
- **AC-5** (EX-5): Given "Names under icons" is on and "Icon size" is "Large", when The user picks "Small", then The names show again on every page.
- **AC-6** (EX-6): Given "Names under icons" is on and Phone is in the dock, when The user looks at the dock, then Phone shows no name.
- **AC-7** (EX-7): Given "Names under icons" is off and page 1 has a folder with Maps, when The user opens the folder, then "Maps" shows below its icon.
- **AC-8** (EX-8): Given "Names under icons" is on and the phone is in English, with Clock and a folder named "Social" on page 1, when The user changes the phone to Spanish, then The app shows "Reloj", the folder "Social", both in the same places.
- **AC-9** (EX-9): Given "Names under icons" is on and an update changes the name of Chat to "Messages Plus", when The user looks at the page, then "Messages Plus" is in the place Chat had, and nothing was reordered.
- **AC-10** (EX-10): Given The screen is 448 wide and "Icon size" is "Small", when The user looks at a full page, then Each icon is 69 wide with corners of 17, and the columns are 103 apart, center to center.
- **AC-11** (EX-11): Given Maps gives the phone a round icon and Notes a square one, when The user looks at page 1, then Both fill the same outline of 69 by 69; neither is a circle.
- **AC-12** (EX-12): Given The screen is 448 wide and 997 high, 24 taller in proportion than the iPhone's, when The user looks at a full page, then The rows are 111 apart, center to center, and the 24 are above and below the grid.
