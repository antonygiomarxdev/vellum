# FRD-13: Widget page

Status: Draft

## Summary

To the left of the first home page there is one page with only widgets, which scrolls up and down, as Today View on iOS. The user adds, moves and removes widgets there as on any page. It holds no apps and no folders, is not one of the home pages, and always leads back to the first one.

Last change: 2026-12-24, the order after a drop, read as it shows on the screen, and other gaps of the independent review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-31.

## Behavior
Words mean what they mean in [FRD-01](FRD-01-pages-and-dock.md), [FRD-02](FRD-02-arranging.md) and [FRD-06](FRD-06-widgets.md). The **widget page** is the page of this document. A widget is **packed** when it takes the first free block that holds it, from top to bottom and from left to right, in the order of the page.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-13-1 | WHEN | WHEN the user goes past the first home page to the left, the system shall show the widget page, without the dock and the page indicator. |
| FR-HOME-13-2 | WHEN | WHEN the user swipes left, goes home or goes back on the widget page with nothing open over it, the system shall show the first home page. |
| FR-HOME-13-3 | WHILE | WHILE the user drags up or down on the widget page, the system shall scroll it with the finger. |
| FR-HOME-13-4 | WHILE | WHILE the widget page is empty, the system shall show "No widgets yet" and a button "Add widget". |
| FR-HOME-13-5 | WHEN | WHEN the user adds a widget from the widget page, the system shall put it first there and scroll to the top. |
| FR-HOME-13-6 | WHEN | WHEN the user drops a widget on the widget page other than on the middle of one it can stack with, the system shall put it in the order where it was dropped and pack the page again. |
| FR-HOME-13-7 | IF | IF the user drags an app or a folder toward the widget page THEN the system shall keep the first home page open. |
| FR-HOME-13-8 | always | The system shall leave the widget page out of the page overview and of the count of home pages. |

| Text | English | Spanish |
|---|---|---|
| Empty | "No widgets yet", "Add widget" | "Todavía no hay widgets", "Agregar widget" |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The change of page follows FRD-01 RULE-2, as between two home pages. Past the widget page there is nothing: a drag to the right follows with resistance and returns. A swipe inward from the side edge is still going back (FRD-01 RULE-9). Arriving from the first home page, with a widget in hand too, shows its top; coming back from an app keeps the scroll, except after the phone stopped Vellum to free memory, when it shows its top. | FR-HOME-13-1, FR-HOME-13-2 |
| RULE-2 | Outside edit mode, down from the top left and top right zones the swipe does what it does on a home page, and on a stack, or on a list in a widget, the drag belongs to the widget (FRD-06). Anywhere else, and in edit mode everywhere below the status bar, it scrolls; it also scrolls while the finger that holds a widget is within 5% of the page height from its top or bottom. Search does not open from here. On release it keeps moving and slows as the phone's lists do, at either end it gives and returns, and a touch on a moving page only stops it. With a widget in hand it moves half a page height per second. Widgets pass under the status bar, Edit and Done, which stay; the last one can rise above the bottom edge or the navigation buttons by the space between two rows. | FR-HOME-13-3 |
| RULE-3 | Adding, the menu, "Edit widget", sizes, stacks and removing work as FRD-06 says, its sizes included; only the page has no limit of height. Only the order is the user's: after adding, resizing, dropping, removing or losing a widget the page packs again, which replaces what FRD-06 says of room and empty places (RULE-3 and RULE-5 to RULE-8). A drop on the middle of a widget or stack follows the decision table of FRD-06; a drop with its center over the block it was lifted from, that of its stack included, changes nothing. For any other drop the page first takes the order in which the other widgets read on the screen, from top to bottom and from left to right, where they were before the lift; the dropped one goes before the first of them that comes after it, or last. When the dropped widget is small, a small one whose height includes the dropped center comes after when its own center is further right; in every other case a widget comes after when its own center is lower. For the wallpaper, names and apps that are gone, this page counts as a home page. | FR-HOME-13-5, FR-HOME-13-6 |
| RULE-4 | A widget can be dragged from the widget page to a home page and back. Apps and folders cannot enter, and the widget page never disappears when it is empty. | FR-HOME-13-4, FR-HOME-13-6, FR-HOME-13-7 |
| RULE-5 | A long press on an empty part starts edit mode here too, with Edit and Done. The button "Add widget" of the empty page starts it and opens the list of widgets (FRD-06 RULE-1). | FR-HOME-13-5 |
| RULE-6 | It cannot be hidden, moved or removed, and it is empty at the first start. | FR-HOME-13-4, FR-HOME-13-8 |
| RULE-7 | With a screen reader, after "Move" (FRD-02 RULE-16) "Move here" on a widget puts the moved one before it, in the order of RULE-3, and the last widget in that order also offers "Move to the end" ("Mover al final"); the empty page offers "Move here". Every widget here, and the empty page, offer "Next page", "Notification center" and "Quick settings" (FRD-01 QC-4), and no other of those actions. The result is spoken as "Clock moved to the widget page, row 3, column 1" ("Reloj se movió a la página de widgets, fila 3, columna 1"). | FR-HOME-13-6 |

In the examples the page is 400 wide, 3 home pages are visible and edit mode is off, unless stated.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Page 1 is open | The user drags right by 200 and releases at speed 0 | The widget page is open, and the dock and the indicator are hidden |
| EX-2 | RULE-1 | boundary | Page 1 is open | The user drags right by 199 and releases at speed 0 | Page 1 is open |
| EX-3 | RULE-1 | negative | The widget page is open | The user drags right by 300 and releases at speed 800 | The widget page is open |
| EX-4 | RULE-1 | positive | The widget page is open | The user goes home, and another time goes back | Page 1 is open both times |
| EX-5 | RULE-2 | positive | The widget page has widgets for two screens and is at its top | The user drags up by 300 and releases at speed 0 | It scrolls by 300 |
| EX-6 | RULE-2 | negative | The widget page is at its top | The user swipes down from the middle | It stays at its top and search does not open |
| EX-7 | RULE-2 | boundary | The widget page is scrolled halfway | The user swipes down from the top left zone | The notification center opens |
| EX-8 | RULE-3 | positive | The widget page holds a medium Clock | The user adds a small Calendar from there | Calendar is at the top left and Clock is below it |
| EX-9 | RULE-3 | boundary | The order is small Calendar, medium Clock, small Mail | The user looks at the page | Mail is to the right of Calendar and Clock is below them |
| EX-10 | RULE-4 | positive | Edit mode is on and Clock is on the widget page | The user drags Clock to page 1 | Clock is on page 1, which makes room as FRD-06 says, and is gone from the widget page |
| EX-11 | RULE-4 | negative | Edit mode is on, on page 1 | The user holds Maps at the left edge and lets go | Page 1 stays open and Maps is on page 1 |
| EX-12 | RULE-4 | boundary | Edit mode is on and the widget page holds only Clock | The user removes Clock | The widget page stays, with "No widgets yet"; in Spanish, "Todavía no hay widgets" |
| EX-13 | RULE-5 | positive | The widget page is open | The user long presses an empty part | Edit mode is on and the widget page stays open |
| EX-14 | RULE-5 | negative | The widget page is open | The user long presses Clock and lifts the finger | Its menu opens and edit mode is off |
| EX-17 | RULE-3 | negative | The order is small Clock, small Mail, medium Weather | The user removes Clock | Mail is at the top left and Weather is below it |
| EX-15 | RULE-6 | positive | Vellum has just started for the first time | The user opens the widget page | "No widgets yet" and "Add widget" show |
| EX-16 | RULE-6 | negative | Edit mode is on | The user opens the page overview | It shows 3 pages, without the widget page |
| EX-18 | RULE-5 | boundary | The widget page is empty | The user taps "Add widget" | Edit mode is on and the list of widgets is open |
| EX-19 | RULE-3 | negative | Edit mode is on; the order is small Calendar, medium Clock, small Mail | The user lifts Mail, drops it where it was, and then removes Calendar | Clock is at the top and Mail below it |
| EX-20 | RULE-3 | boundary | Edit mode is on and the page holds only a small Clock, at the left | The user drops a small Mail to its right, with its center 1 higher than that of Clock | Clock is at the left and Mail at its right |
| EX-21 | RULE-3 | boundary | Edit mode is on; the order is medium Weather, medium Clock | The user drops Clock on the middle of Weather | They form a stack at the top that shows Clock |
| EX-22 | RULE-2 | negative | Edit mode is on and the page has widgets for two screens, a stack among them | The user drags up by 200, starting on the stack, and releases at speed 0 | The page scrolls by 200 and the stack shows the same widget |
| EX-23 | RULE-1 | boundary | The widget page is scrolled halfway | The user swipes to page 1 and back; another time, opens an app from it and goes home | It shows its top the first time, and the same part as before the second time |
| EX-24 | RULE-7 | positive | A screen reader is on; the order is medium Clock, medium Weather, medium Mail | The user picks "Move" on Mail and "Move here" on Clock | The order is Mail, Clock, Weather, and "Mail moved to the widget page, row 1, column 1" is spoken |
| EX-25 | RULE-7 | negative | The same page | The user picks "Move" on Clock and goes to Weather, then to Mail | "Move to the end" is offered on Mail and not on Weather |
| EX-26 | RULE-3 | boundary | Edit mode is on; small Clock and small Mail are side by side at the top, both with their center 100 down | The user brings a medium Weather and drops it with its center at 200 across and 60 down | Weather is at the top, with Clock and Mail below it |
| EX-27 | RULE-3 | boundary | Edit mode is on; the order is small Calendar, medium Clock, small Mail | The user drops Calendar at the right end of Mail, with its center 380 across and 100 down | Mail is at the top left, Calendar at its right and Clock below them |

## Decision table
n/a: the direction of the swipe and where it starts decide, as in FRD-01.

## States

```mermaid
stateDiagram-v2
  state "First home page" as First
  state "Widget page" as Widgets
  First --> Widgets: swipe right (ST-1)
  Widgets --> First: swipe left, go home or back (ST-2)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | First home page to widget page | Yes, by a swipe right, with no folder open |
| ST-2 | Widget page to first home page | Yes, by a swipe left, going home or going back |
| ST-3 | Widget page to App Library | No: the home pages are between them |

## Invariants
- INV-131: the widget page never holds an app or a folder.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 27 examples and 3 state rows pass in the automated run: 30 of 30. |
| QC-2 | Performance efficiency | Scrolling 12 widgets, and 100 changes between it and page 1, run at 120 Hz with under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | The widgets used for FRD-06 QC-3 work here too, checked by hand. |
| QC-4 | Interaction capability | A screen reader user can reach the page, add a widget, change the order and return: 4 of 4 checked by hand. |
| QC-5 | Reliability | 100 restarts keep the widgets and their order 100 times. |
| QC-6 | Security | n/a: it shows the same widgets as FRD-06, with the same accesses. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | Both texts fit with the system font at its largest, checked on screenshots. |
| QC-9 | Safety | n/a: removing a widget asks first (FRD-06 RULE-7). |

## Cross-cutting
- CC-1 n/a: no access of its own.
- CC-2 n/a: no notification content.
- CC-3 applies: QC-4 and QC-8.
- CC-4 applies: every text here exists in both languages.
- CC-5 applies: QC-2.
- CC-6 applies. A swipe right on the home screen opens a page of widgets that scrolls up and down: [Widgets](https://support.apple.com/guide/iphone/add-edit-and-remove-widgets-iphb8f1bf206/ios), read on 2026-12-21.
  - Not verified on an iPhone: packing, the hidden dock, adding on top, and dragging widgets to a home page.
  - Difference: iOS also shows it on the lock screen, which Vellum does not touch.

## Information
The widgets of the page, their sizes and their order.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Page 1 is open, when The user drags right by 200 and releases at speed 0, then The widget page is open, and the dock and the indicator are hidden.
- **AC-2** (EX-2): Given Page 1 is open, when The user drags right by 199 and releases at speed 0, then Page 1 is open.
- **AC-3** (EX-3): Given The widget page is open, when The user drags right by 300 and releases at speed 800, then The widget page is open.
- **AC-4** (EX-4): Given The widget page is open, when The user goes home, and another time goes back, then Page 1 is open both times.
- **AC-5** (EX-5): Given The widget page has widgets for two screens and is at its top, when The user drags up by 300 and releases at speed 0, then It scrolls by 300.
- **AC-6** (EX-6): Given The widget page is at its top, when The user swipes down from the middle, then It stays at its top and search does not open.
- **AC-7** (EX-7): Given The widget page is scrolled halfway, when The user swipes down from the top left zone, then The notification center opens.
- **AC-8** (EX-8): Given The widget page holds a medium Clock, when The user adds a small Calendar from there, then Calendar is at the top left and Clock is below it.
- **AC-9** (EX-9): Given The order is small Calendar, medium Clock, small Mail, when The user looks at the page, then Mail is to the right of Calendar and Clock is below them.
- **AC-10** (EX-10): Given Edit mode is on and Clock is on the widget page, when The user drags Clock to page 1, then Clock is on page 1, which makes room as FRD-06 says, and is gone from the widget page.
- **AC-11** (EX-11): Given Edit mode is on, on page 1, when The user holds Maps at the left edge and lets go, then Page 1 stays open and Maps is on page 1.
- **AC-12** (EX-12): Given Edit mode is on and the widget page holds only Clock, when The user removes Clock, then The widget page stays, with "No widgets yet"; in Spanish, "Todavía no hay widgets".
- **AC-13** (EX-13): Given The widget page is open, when The user long presses an empty part, then Edit mode is on and the widget page stays open.
- **AC-14** (EX-14): Given The widget page is open, when The user long presses Clock and lifts the finger, then Its menu opens and edit mode is off.
- **AC-15** (EX-17): Given The order is small Clock, small Mail, medium Weather, when The user removes Clock, then Mail is at the top left and Weather is below it.
- **AC-16** (EX-15): Given Vellum has just started for the first time, when The user opens the widget page, then "No widgets yet" and "Add widget" show.
- **AC-17** (EX-16): Given Edit mode is on, when The user opens the page overview, then It shows 3 pages, without the widget page.
- **AC-18** (EX-18): Given The widget page is empty, when The user taps "Add widget", then Edit mode is on and the list of widgets is open.
- **AC-19** (EX-19): Given Edit mode is on; the order is small Calendar, medium Clock, small Mail, when The user lifts Mail, drops it where it was, and then removes Calendar, then Clock is at the top and Mail below it.
- **AC-20** (EX-20): Given Edit mode is on and the page holds only a small Clock, at the left, when The user drops a small Mail to its right, with its center 1 higher than that of Clock, then Clock is at the left and Mail at its right.
- **AC-21** (EX-21): Given Edit mode is on; the order is medium Weather, medium Clock, when The user drops Clock on the middle of Weather, then They form a stack at the top that shows Clock.
- **AC-22** (EX-22): Given Edit mode is on and the page has widgets for two screens, a stack among them, when The user drags up by 200, starting on the stack, and releases at speed 0, then The page scrolls by 200 and the stack shows the same widget.
- **AC-23** (EX-23): Given The widget page is scrolled halfway, when The user swipes to page 1 and back; another time, opens an app from it and goes home, then It shows its top the first time, and the same part as before the second time.
- **AC-24** (EX-24): Given A screen reader is on; the order is medium Clock, medium Weather, medium Mail, when The user picks "Move" on Mail and "Move here" on Clock, then The order is Mail, Clock, Weather, and "Mail moved to the widget page, row 1, column 1" is spoken.
- **AC-25** (EX-25): Given The same page, when The user picks "Move" on Clock and goes to Weather, then to Mail, then "Move to the end" is offered on Mail and not on Weather.
- **AC-26** (EX-26): Given Edit mode is on; small Clock and small Mail are side by side at the top, both with their center 100 down, when The user brings a medium Weather and drops it with its center at 200 across and 60 down, then Weather is at the top, with Clock and Mail below it.
- **AC-27** (EX-27): Given Edit mode is on; the order is small Calendar, medium Clock, small Mail, when The user drops Calendar at the right end of Mail, with its center 380 across and 100 down, then Mail is at the top left, Calendar at its right and Clock below them.
- **AC-28** (ST-1): Given the transition First home page to widget page, then allowed: Yes, by a swipe right, with no folder open.
- **AC-29** (ST-2): Given the transition Widget page to first home page, then allowed: Yes, by a swipe left, going home or going back.
- **AC-30** (ST-3): Given the transition Widget page to App Library, then allowed: No: the home pages are between them.
