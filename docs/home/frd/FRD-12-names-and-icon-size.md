# FRD-12: Names and icon size

Status: Draft

## Summary

The home pages show icons without names, the look the owner approved on the phone. One setting shows the name below each item, and another makes the icons larger, which takes the names away as on iOS. Nothing moves when either changes, and the dock never shows names. The size and outline of the icons, the space between them and the dock keep the proportions of the iPhone.

Last change: 2026-12-24, names that clear the badge of the icon below; before, how far a name grows on a short screen

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-30.

## Behavior
The **name** of an app is the one the app gives the phone; that of a folder is the one of [FRD-03](FRD-03-folders.md); that of a widget is its app's, and of a widget stack, that of the widget shown. Vellum's own widgets are called as in [FRD-06](FRD-06-widgets.md): "Clock" ("Reloj") and "Calendar" ("Calendario"). The **settings** are those of [FRD-08](FRD-08-edit-menu-and-settings.md); "Icon size" and then "Names under icons" are its first two rows. The widget page (FRD-13) counts here as a home page.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-12-1 | WHERE | WHERE "Names under icons" is on and "Icon size" is "Small", the system shall show below each item of a home page its name. |
| FR-HOME-12-2 | WHERE | WHERE "Icon size" is "Large", the system shall show the icons of the home pages and the dock as RULE-7 says, and no names on the home pages. |
| FR-HOME-12-3 | WHEN | WHEN the user changes "Icon size" or "Names under icons", the system shall apply it at once to every home page, to the dock and to every closed folder, and keep it after a restart. |
| FR-HOME-12-4 | always | The system shall show no names in the dock, and the name of each app in an open folder. |
| FR-HOME-12-5 | WHEN | WHEN an app or the phone's language changes a name, the system shall show the new one. |
| FR-HOME-12-6 | always | The system shall size, outline and space the icons, the widgets and the dock as RULE-5 says, and the names as RULE-6 says. |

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
| RULE-5 | With "Small", the measures below follow the width of the screen, each within 1 unit. The icon fills its whole outline. One that gives only a finished picture is drawn on a white plate of that outline, its whole image, transparent margins included, as wide as the plate, with nothing cut but what passes its corners. The place a widget takes is centered over its columns, and its top is that of the icons of its first row; a widget smaller than its place is centered in it (FRD-06 RULE-2). The items of the dock are centered together, across and in its height, as far apart as the columns. The bottom space of the dock starts at the edge of the screen, or above the navigation buttons when the phone shows them. The extra height of a tall screen stays below the grid. | FR-HOME-12-6 |
| RULE-6 | On a screen 448 wide, and in proportion on others but for the 2 below, a name is centered across under its item, with the top of its line 7 below the item, or below the place of a widget. It is at most 95 wide under an app or a folder and as wide as the place of a widget. Its text is of medium weight and size 12 on every screen, and it grows with the system font, but only as far as its line ends 2 above the page indicator below, or 2 above the item below with the largest badge it could have (FRD-05 RULE-12), whether it has one or not. The smaller of those two limits holds for every name of every page. A touch on a name is a touch on its item. An open folder follows the same measures, and its icons are as far apart as the columns and rows of RULE-5. | FR-HOME-12-6 |
| RULE-7 | With "Large", an icon or a closed folder is 17% of the width of the screen, 76 on a screen 448 wide, with a corner of a quarter of its side and the same center as with "Small". The rest of RULE-5 stays. The widgets stay where they are with "Small", and the icons in an open folder keep its size. | FR-HOME-12-2 |
| RULE-8 | The six rows fit when a name 7 below a "Large" icon of the last one ends at least 2 above the page indicator, whatever the settings are; a line of a name counts as 16 high, whatever the system font. Where they do not, every measure of RULE-5 to RULE-7 and of the badges (FRD-05 RULE-12) but the size of the text, the 12 below the status bar and the 2 above what is below a name is multiplied by the largest factor that makes them fit; the grid and the dock stay centered across the screen. | FR-HOME-12-6 |

| Measure (RULE-5) | Part of the screen's width | On a screen 448 wide |
|---|---|---|
| Side of an icon or a closed folder, page and dock | 15.5% | 69 |
| Corner of an icon | a quarter of its side | 17 |
| From the center of a column to the next | 22.9% | 103 |
| From the center of a row to the next | 24.7% | 111 |
| From the edge of the screen to the first icon | 8.0% | 36 |
| From the top of the screen to the first row, or 12 below the status bar if that is lower | 21.4% | 96 |
| Small widget, both sides | 40.2% | 180 |
| Medium, large and extra large widget, width | 86.0% | 385 |
| Their heights | 40.2%, 89.6%, 139.0% | 180, 401, 623 |
| Page indicator: height, space to the dock | 1.1%, 4.5% | 5, 20 |
| Corner of a widget | 7.4% | 33 |
| Corner of the dock | 9.5% | 43 |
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
| EX-11 | RULE-5 | negative | The screen is 448 wide; Maps gives an icon that the phone can cut to any outline, shown round in other home apps, and Notes a square one | The user looks at page 1 | Both fill the same outline of 69 by 69; neither is a circle |
| EX-12 | RULE-5 | boundary | The screen is 448 wide and 997 high, 24 taller in proportion than the iPhone's | The user looks at a full page | The rows are 111 apart, center to center, the first row starts 96 from the top, and the 24 are below the grid |
| EX-13 | RULE-5 | negative | An older app gives only a round picture, with a red ring that reaches the four sides of its image and transparent corners | The user looks at page 1 | The whole ring shows, touching the four sides of a white plate with the same outline as the other icons |
| EX-14 | RULE-5 | boundary | The screen is 448 wide and the dock has Phone, Browser and Camera | The user looks at the dock | The three are 103 apart, center to center, and Browser is in the middle of the dock |
| EX-15 | RULE-6 | positive | "Names under icons" is on and page 1 has Vellum's Clock widget and Maps | The user looks at page 1 | "Clock" shows under the widget and "Maps" under its icon, both centered, with the top of each line 7 below |
| EX-16 | RULE-6 | boundary | "Names under icons" is on and the name of an app would be 96 wide | The user looks at its page | It is cut with "…" and takes no more than 95 |
| EX-17 | RULE-7 | positive | The screen is 448 wide and page 1 is full | The user picks "Large" | Each icon is 76 wide with corners of 19, the columns are still 103 apart and the rows 111 |
| EX-18 | RULE-7 | negative | The screen is 448 wide, "Icon size" is "Large" and page 1 has a folder with Maps | The user opens the folder | Maps is 69 wide, with its name below |
| EX-19 | RULE-7 | boundary | The screen is 448 wide and page 1 has a small Clock at the top left and Maps beside it | The user picks "Large" | The top of the Clock is still 96 from the top of the screen, and the center of Maps has not moved |
| EX-20 | RULE-6 | boundary | The screen is 360 wide, names are on, and two apps side by side have names of 90 | The user looks at the page | Each name is cut with "…" at 76 or less, and they do not touch |
| EX-21 | RULE-5 | boundary | The screen is 448 wide and the phone shows navigation buttons 48 high | The user looks at the dock | Its lower edge is 17 above the buttons |
| EX-22 | RULE-8 | positive | The screen is 448 wide and 800 high | The user looks at a full page | The six rows show whole above the page indicator, smaller than on a taller screen, with the same space at the left and at the right |
| EX-23 | RULE-8 | negative | The same screen, with "Icon size" at "Small" and names off | The user turns the names on | No icon changes its size or its place |
| EX-24 | RULE-6 | positive | Names are on and Maps is on page 1 | The user taps the word "Maps" under its icon, and later long presses it | Maps opens; the second time its menu opens, and edit mode does not start |
| EX-25 | RULE-6 | negative | The screen is 360 wide and 800 high, names are on and the system font is at twice its normal size | The user looks at a full page | Names are larger than at the normal size, and each ends at least 2 above the icon below |
| EX-26 | RULE-8 | negative | The screen is 448 wide and 800 high | The user sets the system font to twice its normal size | No icon changes its size or its place |

## Decision table
n/a: names show only with "Names under icons" on and "Icon size" at "Small", which FR-HOME-12-1 and FR-HOME-12-2 already say in full.

## States
n/a: two values of one setting, with no order between them.

## Invariants
- INV-121: a change of "Icon size" or "Names under icons" moves no item.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 26 examples pass in the automated run: 26 of 26. |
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
  - Measured, not stated by Apple: the values of RULE-5 come from [iPhone home screen measures](../../research/2026-12-21-iphone-home-measures.md). The corners of the widgets and the dock are those the owner approved on the phone (D-43). The size with "Large", the text of the names and the centered dock are the lead's choice, not measured on an iPhone.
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
- **AC-11** (EX-11): Given The screen is 448 wide; Maps gives an icon that the phone can cut to any outline, shown round in other home apps, and Notes a square one, when The user looks at page 1, then Both fill the same outline of 69 by 69; neither is a circle.
- **AC-12** (EX-12): Given The screen is 448 wide and 997 high, 24 taller in proportion than the iPhone's, when The user looks at a full page, then The rows are 111 apart, center to center, the first row starts 96 from the top, and the 24 are below the grid.
- **AC-13** (EX-13): Given An older app gives only a round picture, with a red ring that reaches the four sides of its image and transparent corners, when The user looks at page 1, then The whole ring shows, touching the four sides of a white plate with the same outline as the other icons.
- **AC-14** (EX-14): Given The screen is 448 wide and the dock has Phone, Browser and Camera, when The user looks at the dock, then The three are 103 apart, center to center, and Browser is in the middle of the dock.
- **AC-15** (EX-15): Given "Names under icons" is on and page 1 has Vellum's Clock widget and Maps, when The user looks at page 1, then "Clock" shows under the widget and "Maps" under its icon, both centered, with the top of each line 7 below.
- **AC-16** (EX-16): Given "Names under icons" is on and the name of an app would be 96 wide, when The user looks at its page, then It is cut with "…" and takes no more than 95.
- **AC-17** (EX-17): Given The screen is 448 wide and page 1 is full, when The user picks "Large", then Each icon is 76 wide with corners of 19, the columns are still 103 apart and the rows 111.
- **AC-18** (EX-18): Given The screen is 448 wide, "Icon size" is "Large" and page 1 has a folder with Maps, when The user opens the folder, then Maps is 69 wide, with its name below.
- **AC-19** (EX-19): Given The screen is 448 wide and page 1 has a small Clock at the top left and Maps beside it, when The user picks "Large", then The top of the Clock is still 96 from the top of the screen, and the center of Maps has not moved.
- **AC-20** (EX-20): Given The screen is 360 wide, names are on, and two apps side by side have names of 90, when The user looks at the page, then Each name is cut with "…" at 76 or less, and they do not touch.
- **AC-21** (EX-21): Given The screen is 448 wide and the phone shows navigation buttons 48 high, when The user looks at the dock, then Its lower edge is 17 above the buttons.
- **AC-22** (EX-22): Given The screen is 448 wide and 800 high, when The user looks at a full page, then The six rows show whole above the page indicator, smaller than on a taller screen, with the same space at the left and at the right.
- **AC-23** (EX-23): Given The same screen, with "Icon size" at "Small" and names off, when The user turns the names on, then No icon changes its size or its place.
- **AC-24** (EX-24): Given Names are on and Maps is on page 1, when The user taps the word "Maps" under its icon, and later long presses it, then Maps opens; the second time its menu opens, and edit mode does not start.
- **AC-25** (EX-25): Given The screen is 360 wide and 800 high, names are on and the system font is at twice its normal size, when The user looks at a full page, then Names are larger than at the normal size, and each ends at least 2 above the icon below.
- **AC-26** (EX-26): Given The screen is 448 wide and 800 high, when The user sets the system font to twice its normal size, then No icon changes its size or its place.
