# FRD-02: Arranging the home pages

Status: Draft

## Summary

A long press on an empty part of a home page starts edit mode. There the user drags apps, folders and widgets to any place, page or the dock, and empty places stay where the user leaves them. A drop on a taken place moves only the items needed to make room; a full page passes its last item to the next one. The page overview hides, shows, reorders and removes pages. A drag that is interrupted changes nothing.

Last change: 2026-12-24, against what a drop is judged, taps in the overview, and other gaps of the independent review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-7, R-HOME-8, R-HOME-10, R-HOME-20.

## Behavior
**Going home**, **going back**, **long press time** and **touch distance** mean what they mean in [FRD-01](FRD-01-pages-and-dock.md). Other words used below: An **item** is an app, a folder, a widget or a widget stack. A widget stack behaves here as one widget. The **places** of a page are numbered in reading order: 1 is the top left, 4 the top right, 5 starts the second row, 24 is the bottom right. An app or a folder takes one place. A widget takes a block of places, named by its top left one. An item is **in hand** from the moment it lifts until the finger leaves the screen. Its position is that of its center. The **middle** of an app or a folder is the central half of its width; that of a widget is the central half of its width and of its height. Limits are included. The rest is its **sides**. **Lift time** is 0.2 seconds. **Hover time** is 0.6 seconds. The **next page** is the next visible one. Hidden pages are skipped. The **page overview** shows all home pages at once, small, hidden ones included.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-02-1 | WHEN | WHEN the user long-presses an empty part of a home page, the system shall start edit mode. |
| FR-HOME-02-2 | WHILE | WHILE edit mode is on, the system shall make every item wiggle and show the minus badges of FRD-04, a Done button and the Edit button of FRD-08. |
| FR-HOME-02-3 | WHEN | WHEN the user taps Done or an empty part of the page in edit mode, the system shall end edit mode. |
| FR-HOME-02-4 | WHEN | WHEN the user reaches the App Library in edit mode, the system shall end edit mode. |
| FR-HOME-02-5 | WHEN | WHEN edit mode ends, the system shall keep every change made in it. |
| FR-HOME-02-6 | WHEN | WHEN a finger rests on an item for the lift time in edit mode, the system shall put that item in hand. |
| FR-HOME-02-7 | WHEN | WHEN the user long-presses an item outside edit mode and drags without lifting the finger, the system shall close its menu, start edit mode and put the item in hand. |
| FR-HOME-02-8 | WHILE | WHILE an item is in hand, the system shall move it with the finger. |
| FR-HOME-02-9 | WHILE | WHILE an item is in hand, the system shall show what a drop at that point would do, without changing the arrangement. |
| FR-HOME-02-10 | WHEN | WHEN the user drops an item, the system shall act as the decision table says. |
| FR-HOME-02-11 | WHEN | WHEN a drop covers taken places on a page, the system shall make room as RULE-5 to RULE-7 say. |
| FR-HOME-02-12 | WHEN | WHEN an item leaves its place, the system shall leave that place empty, unless making room fills it. |
| FR-HOME-02-13 | WHEN | WHEN an item enters, leaves or moves inside the dock, the system shall close the dock's items up with no empty place between them. |
| FR-HOME-02-14 | WHEN | WHEN the user holds an item in hand at a side edge for the hover time, the system shall open the page on that side. |
| FR-HOME-02-15 | WHEN | WHEN the user holds an item in hand at the right edge of the last page for the hover time, the system shall add an empty page after it, as RULE-9 says. |
| FR-HOME-02-16 | WHEN | WHEN edit mode is off and a page has no items, the system shall remove that page, as RULE-10 says. |
| FR-HOME-02-17 | IF | IF a drag is interrupted THEN the system shall put the item back where it was lifted. |
| FR-HOME-02-18 | IF | IF Vellum stops being in front while edit mode is on, other than for a screen of RULE-2 that it opened itself, THEN the system shall end edit mode. |
| FR-HOME-02-19 | IF | IF nothing is left of the item in hand, because its apps are gone from the phone (FRD-04 RULE-8), THEN the system shall end the drag and leave its place empty. |
| FR-HOME-02-20 | always | The system shall move an item only as a result of the user's own action. |
| FR-HOME-02-21 | WHEN | WHEN the user taps the page indicator in edit mode, the system shall open the page overview. |
| FR-HOME-02-22 | WHEN | WHEN the user clears the check mark under a page, the system shall hide that page. |
| FR-HOME-02-23 | WHEN | WHEN the user sets the check mark under a hidden page, the system shall show that page again. |
| FR-HOME-02-24 | IF | IF only one page is visible THEN the system shall not let the user clear its check mark. |
| FR-HOME-02-25 | WHEN | WHEN the user long-presses a page in the overview and drags it, the system shall move that page to where it is dropped. |
| FR-HOME-02-26 | WHEN | WHEN the user taps the remove button of a hidden page, the system shall ask before removing it. |
| FR-HOME-02-27 | WHEN | WHEN the user confirms, the system shall remove the page with everything on it. |
| FR-HOME-02-28 | WHEN | WHEN the user taps Done, goes home or goes back in the overview, the system shall close it and stay in edit mode. |
| FR-HOME-02-29 | WHERE | WHERE a screen reader is on, the system shall offer every move and page change as an action without dragging, as RULE-16 says. |

## Rules and examples
| Rule | Text | Covers |
|---|---|---|
| RULE-1 | Edit mode starts when a finger rests for the long press time where there is no item and no page indicator: an empty place, the space between items, or a free part of the dock. An item's menu also starts it (FRD-04). | FR-HOME-02-1, FR-HOME-02-2 |
| RULE-2 | Edit mode ends by Done, by a tap where there is no item, button or page indicator, by going home or back (FRD-01 RULE-5), by reaching the App Library, or when Vellum stops being in front. One exception: a screen of the phone or of another app that Vellum opened from edit mode (the photo picker, the setup or the phone's question of a widget, the phone's calendar question, the phone's page for notification access, its choice of home app, its question about contacts, the phone's confirmation of a deletion) leaves it on, and it is on when the user comes back from there; going home from that screen ends it, and so does the phone stopping Vellum to free memory meanwhile. The system shade over Vellum does not count as leaving it. Every change is kept, and the page that was open stays open. There is nothing to cancel. | FR-HOME-02-3, FR-HOME-02-4, FR-HOME-02-5 |
| RULE-3 | In edit mode an item lifts when the finger has rested on it for the lift time without going beyond the touch distance. A finger that moves earlier is swiping the page. Only one item is in hand at a time, and other fingers do nothing meanwhile. A folder that lifts and is let go without moving, before the long press time, opens (FRD-03 RULE-8). | FR-HOME-02-6, FR-HOME-02-7, FR-HOME-02-8 |
| RULE-4 | A drop, and what is shown for it, is worked out with the other items where they were before the lift, not where the preview shows them, on a page and in the dock. An app or a folder lands in the place its center is over; over none, in the nearest one, and on a tie in the first in reading order. Empty places stay empty: nothing closes up on a page. | FR-HOME-02-9, FR-HOME-02-10, FR-HOME-02-12 |
| RULE-5 | Making room. The page needs one empty place for each app or folder that is covered, by the dropped item or by a widget that moved for it. Taken in reading order, each covered one uses the nearest empty place after its own, and only without one the nearest before it. The place the item left counts as empty. The covered ones and those between them and these places shift and keep their order. Nothing else moves. | FR-HOME-02-9, FR-HOME-02-11 |
| RULE-6 | When the page has too few empty places, its last apps or folders in reading order go to the next page, never the one just dropped. There they take the first places not held by a widget, in the same order, and that page makes room by RULE-5. What does not fit in the places free of widgets there goes on in the same way: first the rest of those that arrive, then that page's own last ones. After the last visible page a new page is made, before any hidden one that follows it. | FR-HOME-02-11 |
| RULE-7 | A widget lands on the block nearest to where it is held that fits whole on the page, on a tie the first in reading order. Apps and folders flow around widgets. A widget moves for a drop only when the drop covers it: it goes to the first block after its old one, else the nearest before it, that touches neither the dropped item nor another widget; the apps there make room. Covered widgets move one at a time, in reading order; one that has not moved yet does not count as being there. With no such block it goes to the first visible page after this one that has one, in its first such block in reading order, or to a new last page. | FR-HOME-02-11 |
| RULE-8 | The dock takes apps and folders, up to four, and never widgets. An item dropped in the dock goes between the two items it is held between, or at the end it is nearest: before every item whose center is at or right of its own, and after the others. What the dock cannot take goes back to where it was lifted, with no message. | FR-HOME-02-10, FR-HOME-02-13 |
| RULE-9 | With an item in hand and the finger within 5% of the page width from a side edge, the page on that side opens after the hover time, and one more after each further hover time. Past the last page a new page is added, but not when the last page is already empty without the item in hand. Before page 1 only a widget or a stack in hand opens a page, the widget page (FRD-13), whose right edge opens page 1. | FR-HOME-02-14, FR-HOME-02-15 |
| RULE-10 | A page with no items, hidden or not, disappears as soon as edit mode is off. The only visible page stays even when empty, and when all visible pages are empty, the first of them. If the page that disappears was open, the visible page before it opens, or the first one. | FR-HOME-02-16 |
| RULE-11 | A drag is interrupted when Vellum stops being in front (the screen turns off, a call or another app fills the screen), when the user goes home or back, or when the phone takes the finger away. The item returns to where it was lifted, and nothing made room. An app from the App Library or search that returns, here or by the decision table, stays as it was, and the home page stays open. Going home or back then acts as FRD-01 RULE-5 says. | FR-HOME-02-17, FR-HOME-02-18, FR-HOME-02-19 |
| RULE-12 | Using, updating or renaming an app, new notifications, and time never move an item. | FR-HOME-02-20 |
| RULE-13 | A hidden page keeps its position, its items and their places, and comes back the same. If the open page is hidden, the visible page before it is open when the overview closes, or the first one. In the overview a tap on a page or on the background does nothing. An app put back on a visible page meanwhile has left the hidden one (FRD-04 RULE-12). | FR-HOME-02-21, FR-HOME-02-22, FR-HOME-02-23, FR-HOME-02-24, FR-HOME-02-28 |
| RULE-14 | A page dropped at a position in the overview takes it, and the pages between shift by one. Items do not change places inside their pages. The page that was open stays open, wherever it moved. | FR-HOME-02-25 |
| RULE-15 | Only a hidden page can be removed, after a question. Its apps stay in the phone and in the App Library; its folders and widgets are gone. | FR-HOME-02-26, FR-HOME-02-27 |
| RULE-16 | With a screen reader, each item in edit mode has the action "Move". The user then goes to a destination and picks "Move here" (the result of a drop on the sides; on a widget, in its top left place), "Create folder" on an app or "Add to folder" on a folder (the result of a drop in the middle), "Move to a new page" on the last page, or "Cancel move". For a widget the destination is its top left place, or the nearest block that fits, and a widget it can stack with offers "Add to stack" ("Agregar a la pila"). In the dock each item offers "Place before" and "Place after" ("Colocar antes", "Colocar después") instead of "Move here", which an empty dock offers. Only what a drop would do is offered. The result is spoken with page, row and column, and in the dock as "Maps moved to the dock, position 3" ("Mapas se movió al dock, posición 3"). In the overview each page has "Move earlier" and "Move later", its check mark is read as "Show page 2" ("Mostrar página 2") and its remove button as "Remove page 2" ("Quitar página 2"). | FR-HOME-02-29 |

In the examples the page is 400 wide and each place is 100 wide and 100 high, measured from the top left of place 1, so place 2 goes from 100 to 200 across and the middle of its app from 125 to 175. "A1" to "A24" are apps that start in the place with that number. A small widget takes 2 columns by 2 rows, a medium one 4 columns by 2 rows. Unless something else is said, edit mode is on, an item is dropped on the sides of the place named, and places not mentioned are empty.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Edit mode is off and place 24 of page 1 is empty | The user rests a finger on place 24 for the long press time | Edit mode is on, every item wiggles and "Done" is shown; in Spanish, "Listo" |
| EX-2 | RULE-1 | negative | Edit mode is off and place 24 of page 1 is empty | The user rests a finger on place 24 and lifts it before the long press time | Edit mode stays off |
| EX-3 | RULE-1 | negative | Edit mode is off and Maps is in place 24 | The user rests a finger on Maps for the long press time and lifts it | The menu of Maps opens (FRD-04) and edit mode stays off |
| EX-4 | RULE-1 | boundary | Edit mode is off and page 1 is full | The user rests a finger between two items for the long press time | Edit mode is on |
| EX-5 | RULE-2 | positive | The user moved Maps from place 1 to place 9 of page 2, and place 20 is empty | The user taps Done, or taps place 20 | Edit mode is off, page 2 is open and Maps is in place 9 |
| EX-6 | RULE-2 | boundary | Page 3 of 3 is open | The user swipes left to the App Library, then right | Page 3 is open and edit mode is off |
| EX-7 | RULE-2 | negative | Edit mode is on, on page 2 | The user opens the system shade and closes it | Edit mode is on and page 2 is open |
| EX-8 | RULE-3 | positive | Maps is in place 1 | The user rests a finger on Maps for 0.2 seconds, then drags | Maps is in hand and follows the finger |
| EX-9 | RULE-3 | boundary | Page 1 of 3 is open and Maps is in place 1 | The user touches Maps, drags left by 200 after 0.1 seconds, and releases at speed 0 | Page 2 is open and Maps stays in place 1 |
| EX-10 | RULE-3 | negative | Maps is in hand | The user touches Notes with a second finger and drags it | Notes stays in its place and Maps stays in hand |
| EX-11 | RULE-4 | positive | Page 1 holds only Maps, in place 1 | The user drops Maps on place 23 | Maps is in place 23 and places 1 to 22 and 24 are empty |
| EX-12 | RULE-4 | negative | Maps is in place 1 | The user lifts Maps and drops it on place 1 | Nothing changes and edit mode stays on |
| EX-13 | RULE-5 | positive | Page 1 holds A1 to A10; Maps is on page 2 | The user drops Maps on place 3 of page 1 | Maps is in place 3, A3 to A10 are in places 4 to 11, and the old place of Maps is empty |
| EX-14 | RULE-5 | boundary | Page 1 holds A1 to A5 and A7 to A10; Maps is on page 2 | The user drops Maps on place 3 of page 1 | Maps is in place 3, A3 to A5 are in places 4 to 6, and A7 to A10 stay |
| EX-15 | RULE-5 | boundary | Page 1 is full with A1 to A24 | The user drops A2 on place 5 | A3, A4 and A5 are in places 2, 3 and 4, A2 is in place 5, and nothing goes to page 2 |
| EX-16 | RULE-5 | boundary | Page 1 holds A1 to A10 | The user drops A2 on place 5 | A2 is in place 5, A5 to A10 are in places 6 to 11, place 2 is empty, and A3 and A4 stay |
| EX-17 | RULE-5 | negative | Page 1 holds A1 to A10; Maps from page 2 is in hand over place 3 and the apps show the room they would make | The user takes Maps back and drops it on its old place | Page 1 holds A1 to A10 in places 1 to 10 |
| EX-18 | RULE-6 | positive | Page 1 is full with A1 to A24; page 2 holds Notes in place 1 and Bank in place 5; Maps is in the dock | The user drops Maps on place 10 of page 1 | Maps is in place 10 and A10 to A23 are in places 11 to 24; on page 2, A24 is in place 1, Notes in place 2 and Bank in place 5 |
| EX-19 | RULE-6 | boundary | Page 1 is full with A1 to A24, and page 2 has empty places; Maps is in the dock | The user drops Maps on place 24 of page 1 | Maps is in place 24 and A24 is in place 1 of page 2 |
| EX-20 | RULE-6 | boundary | Pages 1 and 3 are full of apps, page 2 holds only three medium widgets and page 3 is the last; Maps is in the dock | The user drops Maps on place 1 of page 1 | Page 2 does not change, the last app of page 1 is in place 1 of page 3, and the last of page 3 in place 1 of a new page 4 |
| EX-21 | RULE-6 | boundary | Page 1 is full with A1 to A24, page 2 is hidden and page 3 has empty places; Maps is in the dock | The user drops Maps on place 1 of page 1 | A24 is in place 1 of page 3 and page 2 does not change |
| EX-22 | RULE-6 | negative | Page 1 holds A1 to A23; Maps is in the dock | The user drops Maps on place 1 of page 1 | A1 to A23 are in places 2 to 24 and page 2 does not change |
| EX-23 | RULE-7 | positive | Page 1 holds A1 to A12; a small widget is on page 2 | The user drops the widget on the block of place 1 of page 1 | The widget takes places 1, 2, 5 and 6; A1 and A2 are in places 3 and 4, and A3 to A12 in places 7 to 16 |
| EX-24 | RULE-7 | boundary | Page 1 is full with A1 to A24; page 2 holds only a small widget | The user drops the widget on the block of place 1 of page 1 | A1 to A20 follow in order around the widget, and A21 to A24 are in places 1 to 4 of page 2 |
| EX-25 | RULE-7 | boundary | A small widget is on page 2, and page 1 holds only A1 | The user drops the widget with its center over place 24 of page 1 | The widget takes places 19, 20, 23 and 24, whole on the page |
| EX-26 | RULE-7 | negative | Page 1 holds A1 and A2, and a small widget in places 5, 6, 9 and 10; Maps is in the dock | The user drops Maps on place 1 | Maps is in place 1, A1 in place 2, A2 in place 3, and the widget does not move |
| EX-27 | RULE-7 | boundary | Page 1 holds only a medium Weather at place 1, A9 and A10; Maps is in the dock | The user drops Maps on place 5 | Maps is in place 5, Weather takes places 9 to 16, and A9 and A10 are in places 17 and 18 |
| EX-28 | RULE-7 | boundary | Page 1 holds three medium widgets, at places 1, 9 and 17; page 2 is hidden with Bank; page 3 holds only Notes, in place 1; Maps is in the dock | The user drops Maps on place 17 of page 1 | Maps is in place 17, places 18 to 24 are empty, the third widget is on page 3 in places 1 to 8 with Notes in place 9, and page 2 does not change |
| EX-29 | RULE-7 | boundary | Page 1 holds only a medium Weather at place 1 and a medium Clock at place 9 | The user drops the Clock with its center 200 across and 49 down | They change places: the Clock is at place 1 and Weather at place 9, with no stack |
| EX-30 | RULE-8 | positive | The dock holds Phone, Messages, Browser | The user drops Maps in the dock between Phone and Messages | The dock holds Phone, Maps, Messages, Browser |
| EX-31 | RULE-8 | positive | The dock holds Phone, Messages, Browser, Camera | The user drops Messages on place 9 of page 1, which is empty | The dock holds Phone, Browser, Camera with no empty place, and Messages is in place 9 |
| EX-32 | RULE-8 | negative | The dock holds Phone, Messages, Browser, Camera; Maps is in place 1 | The user drops Maps between Phone and Messages | The dock does not change, Maps is back in place 1 and no message appears |
| EX-33 | RULE-8 | boundary | The dock holds Phone, Messages, Browser, Camera | The user drops Camera before Phone | The dock holds Camera, Phone, Messages, Browser |
| EX-34 | RULE-9 | boundary | Page 1 of 3 is open and Maps is in hand | The user holds the finger at 379 across for 2 seconds | Page 1 stays open |
| EX-35 | RULE-9 | positive | Page 1 of 3 is open and Maps is in hand | The user holds the finger at 380 across for 1.2 seconds | Page 2 opens after 0.6 seconds and page 3 after 1.2, with Maps still in hand |
| EX-36 | RULE-9 | positive | Page 3 of 3 is open and holds Maps and Notes; Maps is in hand | The user holds the finger at 380 across for 0.6 seconds and drops Maps on place 1 | Maps is in place 1 of page 4, Notes is on page 3, and the App Library did not open |
| EX-37 | RULE-9 | negative | Page 3 of 3 is open and holds only Maps, which is in hand | The user holds the finger at 380 across for 2 seconds | No page is added and page 3 stays open |
| EX-38 | RULE-10 | positive | Page 2 of 3 holds only Maps | The user moves Maps to page 1, opens page 2 and taps Done | Page 2 stays, empty, until Done; then 2 pages are left, the old page 3 is page 2, and page 1 is open |
| EX-39 | RULE-10 | boundary | Only page 1 is visible and it holds only Maps; the dock has room | The user moves Maps to the dock and taps Done | Page 1 stays, empty |
| EX-40 | RULE-11 | positive | The user dropped Notes on place 9 of page 1, then lifted Maps from place 1 and holds it over page 2, which is full | The screen turns off, or a call fills it | When the user returns, Maps is in place 1 and Notes in place 9 of page 1, page 2 has not changed and edit mode is off |
| EX-41 | RULE-11 | negative | Maps is in hand | A call shows only a banner over Vellum | Maps stays in hand and edit mode stays on |
| EX-42 | RULE-11 | boundary | Maps was lifted from place 1 of page 1 and is in hand over page 2 | The user goes home | Maps is in place 1 of page 1, edit mode is off and page 2 stays open |
| EX-43 | RULE-11 | boundary | A small Weather was lifted from place 1 of page 1 and is in hand over page 2, which is full | The Weather app is deleted from the phone | Nothing is in hand, the places it left are empty, page 2 has not changed and edit mode stays on |
| EX-44 | RULE-11 | boundary | Maps was lifted from place 1 and is in hand | Vellum is stopped by force and starts again | Maps is in place 1 |
| EX-45 | RULE-12 | positive | Page 1 holds A1 to A5 and A7 to A10 | The user drops A1 on place 6 | A1 is in place 6 and every other app stays |
| EX-46 | RULE-12 | negative | Places 3 and 8 of page 1 are empty and the others are taken | Three apps on page 1 are updated, one of them gets a new name, and the phone restarts | Every item is in the same place, and 3 and 8 are still empty |
| EX-47 | RULE-13 | positive | 3 pages are visible, page 2 is open and the overview is open | The user clears the check mark under page 2 and taps Done | Page 1 is open, edit mode is on, the indicator shows 3 marks, and a swipe left leads to the old page 3 |
| EX-48 | RULE-13 | positive | Page 2 of 3 is hidden with Maps in place 7 | The user sets its check mark | It is page 2 again with Maps in place 7 |
| EX-49 | RULE-13 | negative | Pages 1 and 2 are hidden and page 3 is visible | The user taps the check mark under page 3 | The check mark stays and page 3 stays visible |
| EX-50 | RULE-14 | positive | The overview shows pages 1, 2 and 3, holding Maps, Notes and Bank | The user drops page 3 at the first position | The pages hold, in order, Bank, Maps and Notes |
| EX-51 | RULE-14 | boundary | Page 1 is hidden, and pages 2 and 3 are visible | The user drops page 3 before page 2, leaves edit mode and goes home | The old page 3 is open |
| EX-52 | RULE-14 | negative | The user holds page 3 over the first position | The screen turns off | The order does not change |
| EX-53 | RULE-15 | positive | Page 2 is hidden and holds Maps and a folder with Bank | The user taps its remove button | "Remove this page?" appears with "Its apps stay in the App Library. Its folders and widgets are lost.", "Remove" and "Cancel"; in Spanish, "¿Quitar esta página?", "Sus apps siguen en la Biblioteca de apps. Sus carpetas y widgets se pierden.", "Quitar" and "Cancelar" |
| EX-54 | RULE-15 | positive | That question is open | The user taps Remove | The page is gone, Maps and Bank are in the App Library and still installed, and the overview stays open |
| EX-55 | RULE-15 | negative | That question is open | The user taps Cancel, or goes home | Only the question closes: the page is still there, hidden, with Maps and the folder |
| EX-56 | RULE-16 | positive | A screen reader is on; Maps is in place 1 of page 1 and place 9 of page 2 is empty | The user picks "Move" on Maps, goes to place 9 of page 2 and picks "Move here" | Maps is in place 9 and "Maps moved to page 2, row 3, column 1" is spoken; in Spanish, "Mover", "Mover aquí" and "Mapas se movió a la página 2, fila 3, columna 1" |
| EX-57 | RULE-16 | positive | A screen reader is on and Maps was picked with "Move"; page 3 is the last and holds Notes | The user picks "Move to a new page" on page 3; in Spanish, "Mover a una página nueva" | Maps is in place 1 of page 4 |
| EX-58 | RULE-16 | negative | A screen reader is on; the dock is full and Maps was picked with "Move" from page 1 | The user goes to Phone in the dock and picks "Cancel move" | "Create folder" was offered there, and "Place before" and "Place after" were not; Maps is where it was and edit mode stays on; in Spanish, "Crear carpeta" and "Cancelar movimiento" |
| EX-59 | RULE-16 | positive | A screen reader is on and the overview shows pages 1, 2 and 3 | The user goes to page 3 and picks "Move earlier" | "Move later" was not offered on the last page, and the order is page 1, page 3, page 2; in Spanish, "Mover antes" and "Mover después" |

## Decision table
What a drop does. The first row that matches wins, top to bottom. "Room in the dock" is yes when it holds fewer than four items or the item is already in it, wherever it was lifted; an app of a folder of the dock is already in it only when it is the folder's only app.

| ID | In hand | Dropped on | Room in the dock | Result |
|---|---|---|---|---|
| DT-1 | anything | its own place, or for a widget nearest to its own block | any | Nothing changes |
| DT-2 | an app | the middle of another app, on a page or in the dock | any | Both go into a new folder (FRD-03) |
| DT-3 | an app | the middle of a folder, on a page or in the dock | any | The app goes into the folder (FRD-03) |
| DT-4 | a widget | the middle of a widget of the same size, with ten widgets or fewer together | any | They form a widget stack (FRD-06) |
| DT-5 | an app or a folder | an empty place of a page | any | It takes that place and nothing else moves |
| DT-6 | an app or a folder | any other taken place of a page | any | It takes that place and the page makes room (RULE-5 to RULE-7) |
| DT-7 | a widget | anywhere else on a page | any | It takes the nearest block that fits and the page makes room (RULE-7) |
| DT-8 | an app or a folder | anywhere else in the dock | yes | It goes between the items it is held between (RULE-8) |
| DT-9 | an app or a folder | anywhere else in the dock | no | It returns to where it was lifted |
| DT-10 | a widget | the dock | any | It returns to where it was lifted |

## States
```mermaid
stateDiagram-v2
  [*] --> EditModeOff
  EditModeOff --> EditMode: long press on an empty part (ST-1)
  EditMode --> EditModeOff: Done, tap, go home (ST-2)
  EditMode --> ItemInHand: rest on an item (ST-3)
  EditModeOff --> ItemInHand: long press an item and drag (ST-4)
  ItemInHand --> EditMode: drop (ST-5)
  ItemInHand --> EditModeOff: interrupted (ST-6)
  EditMode --> PageOverview: tap the indicator (ST-7)
  PageOverview --> EditMode: Done, go home or back (ST-8)
  PageOverview --> EditModeOff: Vellum is no longer in front (ST-9)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | Edit mode off to edit mode | Yes, by a long press on an empty part of a home page, or from an item's menu (FRD-04) |
| ST-2 | Edit mode to edit mode off | Yes, in the ways of RULE-2, with every change kept |
| ST-3 | Edit mode to item in hand | Yes, after the lift time on an item |
| ST-4 | Edit mode off to item in hand | Yes, by a long press on an item followed by a drag, or by dragging an app out of the App Library or of search (FRD-04 RULE-12); edit mode is then on |
| ST-5 | Item in hand to edit mode | Yes, by a drop, by an item that returns, or when nothing is left of the item in hand |
| ST-6 | Item in hand to edit mode off | Yes, only when RULE-11 ends edit mode; the item returns first |
| ST-7 | Edit mode to page overview | Yes, by a tap on the page indicator |
| ST-8 | Page overview to edit mode | Yes, by Done, going home or going back |
| ST-9 | Page overview to edit mode off | Yes, only when Vellum stops being in front |
| ST-10 | Edit mode off, or an item in hand, to page overview | No: with edit mode off the tap changes page (FR-HOME-01-8) |

## Invariants
- INV-4: making room never loses or copies an item.
- INV-5: with edit mode off, no page is empty unless it is the only visible one.
- INV-6: at least one home page is visible. INV-1 and INV-2 of FRD-01 hold here too.

## Quality criteria
| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 59 examples, 10 decision rows and 10 state rows pass in the automated run: 79 of 79. |
| QC-2 | Performance efficiency | 100 drags across 3 full pages run at 120 Hz with under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | With the phone's gestures and with its buttons, an item can be dragged to both side edges without going back: 4 of 4 checked on the Pixel 9 Pro XL. |
| QC-4 | Interaction capability | With the screen reader on and no dragging, the user can start and end edit mode, move an item on a page, to another page, to a new page and into the dock, and hide, show, reorder and remove a page: 10 of 10 checked by hand. |
| QC-5 | Reliability | 100 forced stops with an item in hand lose 0 items and leave 0 items in a new place (EX-44). |
| QC-6 | Security | The feature asks for 0 permissions the user must grant, checked on the installed app. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest and in both languages, 0 texts of edit mode, the overview and its question are cut, checked on screenshots. |
| QC-9 | Safety | After 10,000 random drops over 5 pages with apps, folders and widgets, 0 items are missing, repeated or overlapping, checked in the automated run. |

## Cross-cutting
- CC-1 applies: no access is asked for (QC-6).
- CC-2 n/a: this feature handles no notification content.
- CC-3 applies: RULE-16, QC-4 and QC-8; with animations removed, items do not wiggle or slide, and Done shows that edit mode is on.
- CC-4 applies: the texts of the examples exist in both languages, among them EX-53 and EX-56.
- CC-5 applies: QC-2 is the budget.
- CC-6 applies. Apple's pages were read again on 2026-12-21:
  - Edit mode by touching and holding the background; items go anywhere on the page or to another page through the right edge after a moment; a tap on the background ends it: [Move apps and widgets](https://support.apple.com/guide/iphone/move-apps-and-widgets-on-the-home-screen-iphd2fc8ce30/ios). Done ends edit mode, and widgets move as apps do: [Widgets](https://support.apple.com/en-us/118610). The page overview from the page indicator; hiding, showing and reordering pages; removing one through the mark under it, a remove button and a confirmation; its apps stay in the App Library: [Organize the Home Screen](https://support.apple.com/en-us/108324).
  - Moving without dragging, by a Move action and actions at the destination: [VoiceOver gestures](https://support.apple.com/guide/iphone/operate-iphone-using-voiceover-gestures-iph3e2e2329/ios). An item dropped where it is not allowed can go back, and a drag shows where it can be dropped: [Drag and drop guideline](https://developer.apple.com/design/human-interface-guidelines/drag-and-drop).
  - Not verified on an iPhone, from the lead's knowledge of iOS: the long press on a free part of the dock; the lift and hover times, the 5% edge and the middle half (RULE-3, RULE-9 and "middle"); a long press on an item followed by a drag; which items shift, where the last one lands on the next page, and a page full of widgets being passed over (RULE-5, RULE-6); how widgets give way, and in which order (RULE-7); edit mode staying on behind the system shade and the phone's own screens (RULE-2); a full dock returning the item without a message (RULE-8); an empty page staying until edit mode ends (RULE-10); every interruption of RULE-11; edit mode ending at the App Library; the overview closing back into edit mode; the last visible page that cannot be hidden (RULE-13); removing only hidden pages (RULE-15).
  - Difference: on iOS other fingers can add more apps to the one in hand. R-HOME-8 names one item at a time, so Vellum moves one (D-36).
  - Difference: iOS names its destinations Move Before and Move After. Vellum says "Move here", because its result is the same as that of a drop in that place (R-HOME-8). iOS can also tie a page to a Focus. Vellum leaves it for later (D-36). Resetting the layout is a PRD non-goal. The words of the question in RULE-15 are Vellum's own (PRODUCT principle 2) and say that folders and widgets are lost.

## Information
For each home page: its order, whether it is visible, and the item in each of its 24 places. For each widget: its size and top left place. For the dock: its items in order. Edit mode, the item in hand and the open overview are not kept.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Edit mode is off and place 24 of page 1 is empty, when The user rests a finger on place 24 for the long press time, then Edit mode is on, every item wiggles and "Done" is shown; in Spanish, "Listo".
- **AC-2** (EX-2): Given Edit mode is off and place 24 of page 1 is empty, when The user rests a finger on place 24 and lifts it before the long press time, then Edit mode stays off.
- **AC-3** (EX-3): Given Edit mode is off and Maps is in place 24, when The user rests a finger on Maps for the long press time and lifts it, then The menu of Maps opens (FRD-04) and edit mode stays off.
- **AC-4** (EX-4): Given Edit mode is off and page 1 is full, when The user rests a finger between two items for the long press time, then Edit mode is on.
- **AC-5** (EX-5): Given The user moved Maps from place 1 to place 9 of page 2, and place 20 is empty, when The user taps Done, or taps place 20, then Edit mode is off, page 2 is open and Maps is in place 9.
- **AC-6** (EX-6): Given Page 3 of 3 is open, when The user swipes left to the App Library, then right, then Page 3 is open and edit mode is off.
- **AC-7** (EX-7): Given Edit mode is on, on page 2, when The user opens the system shade and closes it, then Edit mode is on and page 2 is open.
- **AC-8** (EX-8): Given Maps is in place 1, when The user rests a finger on Maps for 0.2 seconds, then drags, then Maps is in hand and follows the finger.
- **AC-9** (EX-9): Given Page 1 of 3 is open and Maps is in place 1, when The user touches Maps, drags left by 200 after 0.1 seconds, and releases at speed 0, then Page 2 is open and Maps stays in place 1.
- **AC-10** (EX-10): Given Maps is in hand, when The user touches Notes with a second finger and drags it, then Notes stays in its place and Maps stays in hand.
- **AC-11** (EX-11): Given Page 1 holds only Maps, in place 1, when The user drops Maps on place 23, then Maps is in place 23 and places 1 to 22 and 24 are empty.
- **AC-12** (EX-12): Given Maps is in place 1, when The user lifts Maps and drops it on place 1, then Nothing changes and edit mode stays on.
- **AC-13** (EX-13): Given Page 1 holds A1 to A10; Maps is on page 2, when The user drops Maps on place 3 of page 1, then Maps is in place 3, A3 to A10 are in places 4 to 11, and the old place of Maps is empty.
- **AC-14** (EX-14): Given Page 1 holds A1 to A5 and A7 to A10; Maps is on page 2, when The user drops Maps on place 3 of page 1, then Maps is in place 3, A3 to A5 are in places 4 to 6, and A7 to A10 stay.
- **AC-15** (EX-15): Given Page 1 is full with A1 to A24, when The user drops A2 on place 5, then A3, A4 and A5 are in places 2, 3 and 4, A2 is in place 5, and nothing goes to page 2.
- **AC-16** (EX-16): Given Page 1 holds A1 to A10, when The user drops A2 on place 5, then A2 is in place 5, A5 to A10 are in places 6 to 11, place 2 is empty, and A3 and A4 stay.
- **AC-17** (EX-17): Given Page 1 holds A1 to A10; Maps from page 2 is in hand over place 3 and the apps show the room they would make, when The user takes Maps back and drops it on its old place, then Page 1 holds A1 to A10 in places 1 to 10.
- **AC-18** (EX-18): Given Page 1 is full with A1 to A24; page 2 holds Notes in place 1 and Bank in place 5; Maps is in the dock, when The user drops Maps on place 10 of page 1, then Maps is in place 10 and A10 to A23 are in places 11 to 24; on page 2, A24 is in place 1, Notes in place 2 and Bank in place 5.
- **AC-19** (EX-19): Given Page 1 is full with A1 to A24, and page 2 has empty places; Maps is in the dock, when The user drops Maps on place 24 of page 1, then Maps is in place 24 and A24 is in place 1 of page 2.
- **AC-20** (EX-20): Given Pages 1 and 3 are full of apps, page 2 holds only three medium widgets and page 3 is the last; Maps is in the dock, when The user drops Maps on place 1 of page 1, then Page 2 does not change, the last app of page 1 is in place 1 of page 3, and the last of page 3 in place 1 of a new page 4.
- **AC-21** (EX-21): Given Page 1 is full with A1 to A24, page 2 is hidden and page 3 has empty places; Maps is in the dock, when The user drops Maps on place 1 of page 1, then A24 is in place 1 of page 3 and page 2 does not change.
- **AC-22** (EX-22): Given Page 1 holds A1 to A23; Maps is in the dock, when The user drops Maps on place 1 of page 1, then A1 to A23 are in places 2 to 24 and page 2 does not change.
- **AC-23** (EX-23): Given Page 1 holds A1 to A12; a small widget is on page 2, when The user drops the widget on the block of place 1 of page 1, then The widget takes places 1, 2, 5 and 6; A1 and A2 are in places 3 and 4, and A3 to A12 in places 7 to 16.
- **AC-24** (EX-24): Given Page 1 is full with A1 to A24; page 2 holds only a small widget, when The user drops the widget on the block of place 1 of page 1, then A1 to A20 follow in order around the widget, and A21 to A24 are in places 1 to 4 of page 2.
- **AC-25** (EX-25): Given A small widget is on page 2, and page 1 holds only A1, when The user drops the widget with its center over place 24 of page 1, then The widget takes places 19, 20, 23 and 24, whole on the page.
- **AC-26** (EX-26): Given Page 1 holds A1 and A2, and a small widget in places 5, 6, 9 and 10; Maps is in the dock, when The user drops Maps on place 1, then Maps is in place 1, A1 in place 2, A2 in place 3, and the widget does not move.
- **AC-27** (EX-27): Given Page 1 holds only a medium Weather at place 1, A9 and A10; Maps is in the dock, when The user drops Maps on place 5, then Maps is in place 5, Weather takes places 9 to 16, and A9 and A10 are in places 17 and 18.
- **AC-28** (EX-28): Given Page 1 holds three medium widgets, at places 1, 9 and 17; page 2 is hidden with Bank; page 3 holds only Notes, in place 1; Maps is in the dock, when The user drops Maps on place 17 of page 1, then Maps is in place 17, places 18 to 24 are empty, the third widget is on page 3 in places 1 to 8 with Notes in place 9, and page 2 does not change.
- **AC-29** (EX-29): Given Page 1 holds only a medium Weather at place 1 and a medium Clock at place 9, when The user drops the Clock with its center 200 across and 49 down, then They change places: the Clock is at place 1 and Weather at place 9, with no stack.
- **AC-30** (EX-30): Given The dock holds Phone, Messages, Browser, when The user drops Maps in the dock between Phone and Messages, then The dock holds Phone, Maps, Messages, Browser.
- **AC-31** (EX-31): Given The dock holds Phone, Messages, Browser, Camera, when The user drops Messages on place 9 of page 1, which is empty, then The dock holds Phone, Browser, Camera with no empty place, and Messages is in place 9.
- **AC-32** (EX-32): Given The dock holds Phone, Messages, Browser, Camera; Maps is in place 1, when The user drops Maps between Phone and Messages, then The dock does not change, Maps is back in place 1 and no message appears.
- **AC-33** (EX-33): Given The dock holds Phone, Messages, Browser, Camera, when The user drops Camera before Phone, then The dock holds Camera, Phone, Messages, Browser.
- **AC-34** (EX-34): Given Page 1 of 3 is open and Maps is in hand, when The user holds the finger at 379 across for 2 seconds, then Page 1 stays open.
- **AC-35** (EX-35): Given Page 1 of 3 is open and Maps is in hand, when The user holds the finger at 380 across for 1.2 seconds, then Page 2 opens after 0.6 seconds and page 3 after 1.2, with Maps still in hand.
- **AC-36** (EX-36): Given Page 3 of 3 is open and holds Maps and Notes; Maps is in hand, when The user holds the finger at 380 across for 0.6 seconds and drops Maps on place 1, then Maps is in place 1 of page 4, Notes is on page 3, and the App Library did not open.
- **AC-37** (EX-37): Given Page 3 of 3 is open and holds only Maps, which is in hand, when The user holds the finger at 380 across for 2 seconds, then No page is added and page 3 stays open.
- **AC-38** (EX-38): Given Page 2 of 3 holds only Maps, when The user moves Maps to page 1, opens page 2 and taps Done, then Page 2 stays, empty, until Done; then 2 pages are left, the old page 3 is page 2, and page 1 is open.
- **AC-39** (EX-39): Given Only page 1 is visible and it holds only Maps; the dock has room, when The user moves Maps to the dock and taps Done, then Page 1 stays, empty.
- **AC-40** (EX-40): Given The user dropped Notes on place 9 of page 1, then lifted Maps from place 1 and holds it over page 2, which is full, when The screen turns off, or a call fills it, then When the user returns, Maps is in place 1 and Notes in place 9 of page 1, page 2 has not changed and edit mode is off.
- **AC-41** (EX-41): Given Maps is in hand, when A call shows only a banner over Vellum, then Maps stays in hand and edit mode stays on.
- **AC-42** (EX-42): Given Maps was lifted from place 1 of page 1 and is in hand over page 2, when The user goes home, then Maps is in place 1 of page 1, edit mode is off and page 2 stays open.
- **AC-43** (EX-43): Given A small Weather was lifted from place 1 of page 1 and is in hand over page 2, which is full, when The Weather app is deleted from the phone, then Nothing is in hand, the places it left are empty, page 2 has not changed and edit mode stays on.
- **AC-44** (EX-44): Given Maps was lifted from place 1 and is in hand, when Vellum is stopped by force and starts again, then Maps is in place 1.
- **AC-45** (EX-45): Given Page 1 holds A1 to A5 and A7 to A10, when The user drops A1 on place 6, then A1 is in place 6 and every other app stays.
- **AC-46** (EX-46): Given Places 3 and 8 of page 1 are empty and the others are taken, when Three apps on page 1 are updated, one of them gets a new name, and the phone restarts, then Every item is in the same place, and 3 and 8 are still empty.
- **AC-47** (EX-47): Given 3 pages are visible, page 2 is open and the overview is open, when The user clears the check mark under page 2 and taps Done, then Page 1 is open, edit mode is on, the indicator shows 3 marks, and a swipe left leads to the old page 3.
- **AC-48** (EX-48): Given Page 2 of 3 is hidden with Maps in place 7, when The user sets its check mark, then It is page 2 again with Maps in place 7.
- **AC-49** (EX-49): Given Pages 1 and 2 are hidden and page 3 is visible, when The user taps the check mark under page 3, then The check mark stays and page 3 stays visible.
- **AC-50** (EX-50): Given The overview shows pages 1, 2 and 3, holding Maps, Notes and Bank, when The user drops page 3 at the first position, then The pages hold, in order, Bank, Maps and Notes.
- **AC-51** (EX-51): Given Page 1 is hidden, and pages 2 and 3 are visible, when The user drops page 3 before page 2, leaves edit mode and goes home, then The old page 3 is open.
- **AC-52** (EX-52): Given The user holds page 3 over the first position, when The screen turns off, then The order does not change.
- **AC-53** (EX-53): Given Page 2 is hidden and holds Maps and a folder with Bank, when The user taps its remove button, then "Remove this page?" appears with "Its apps stay in the App Library. Its folders and widgets are lost.", "Remove" and "Cancel"; in Spanish, "¿Quitar esta página?", "Sus apps siguen en la Biblioteca de apps. Sus carpetas y widgets se pierden.", "Quitar" and "Cancelar".
- **AC-54** (EX-54): Given That question is open, when The user taps Remove, then The page is gone, Maps and Bank are in the App Library and still installed, and the overview stays open.
- **AC-55** (EX-55): Given That question is open, when The user taps Cancel, or goes home, then Only the question closes: the page is still there, hidden, with Maps and the folder.
- **AC-56** (EX-56): Given A screen reader is on; Maps is in place 1 of page 1 and place 9 of page 2 is empty, when The user picks "Move" on Maps, goes to place 9 of page 2 and picks "Move here", then Maps is in place 9 and "Maps moved to page 2, row 3, column 1" is spoken; in Spanish, "Mover", "Mover aquí" and "Mapas se movió a la página 2, fila 3, columna 1".
- **AC-57** (EX-57): Given A screen reader is on and Maps was picked with "Move"; page 3 is the last and holds Notes, when The user picks "Move to a new page" on page 3; in Spanish, "Mover a una página nueva", then Maps is in place 1 of page 4.
- **AC-58** (EX-58): Given A screen reader is on; the dock is full and Maps was picked with "Move" from page 1, when The user goes to Phone in the dock and picks "Cancel move", then "Create folder" was offered there, and "Place before" and "Place after" were not; Maps is where it was and edit mode stays on; in Spanish, "Crear carpeta" and "Cancelar movimiento".
- **AC-59** (EX-59): Given A screen reader is on and the overview shows pages 1, 2 and 3, when The user goes to page 3 and picks "Move earlier", then "Move later" was not offered on the last page, and the order is page 1, page 3, page 2; in Spanish, "Mover antes" and "Mover después".
- **AC-60** (DT-1): Given in hand: anything, dropped on: its own place, or for a widget nearest to its own block, room in the dock: any, then Nothing changes.
- **AC-61** (DT-2): Given in hand: an app, dropped on: the middle of another app, on a page or in the dock, room in the dock: any, then Both go into a new folder (FRD-03).
- **AC-62** (DT-3): Given in hand: an app, dropped on: the middle of a folder, on a page or in the dock, room in the dock: any, then The app goes into the folder (FRD-03).
- **AC-63** (DT-4): Given in hand: a widget, dropped on: the middle of a widget of the same size, with ten widgets or fewer together, room in the dock: any, then They form a widget stack (FRD-06).
- **AC-64** (DT-5): Given in hand: an app or a folder, dropped on: an empty place of a page, room in the dock: any, then It takes that place and nothing else moves.
- **AC-65** (DT-6): Given in hand: an app or a folder, dropped on: any other taken place of a page, room in the dock: any, then It takes that place and the page makes room (RULE-5 to RULE-7).
- **AC-66** (DT-7): Given in hand: a widget, dropped on: anywhere else on a page, room in the dock: any, then It takes the nearest block that fits and the page makes room (RULE-7).
- **AC-67** (DT-8): Given in hand: an app or a folder, dropped on: anywhere else in the dock, room in the dock: yes, then It goes between the items it is held between (RULE-8).
- **AC-68** (DT-9): Given in hand: an app or a folder, dropped on: anywhere else in the dock, room in the dock: no, then It returns to where it was lifted.
- **AC-69** (DT-10): Given in hand: a widget, dropped on: the dock, room in the dock: any, then It returns to where it was lifted.
- **AC-70** (ST-1): Given the transition Edit mode off to edit mode, then allowed: Yes, by a long press on an empty part of a home page, or from an item's menu (FRD-04).
- **AC-71** (ST-2): Given the transition Edit mode to edit mode off, then allowed: Yes, in the ways of RULE-2, with every change kept.
- **AC-72** (ST-3): Given the transition Edit mode to item in hand, then allowed: Yes, after the lift time on an item.
- **AC-73** (ST-4): Given the transition Edit mode off to item in hand, then allowed: Yes, by a long press on an item followed by a drag, or by dragging an app out of the App Library or of search (FRD-04 RULE-12); edit mode is then on.
- **AC-74** (ST-5): Given the transition Item in hand to edit mode, then allowed: Yes, by a drop, by an item that returns, or when nothing is left of the item in hand.
- **AC-75** (ST-6): Given the transition Item in hand to edit mode off, then allowed: Yes, only when RULE-11 ends edit mode; the item returns first.
- **AC-76** (ST-7): Given the transition Edit mode to page overview, then allowed: Yes, by a tap on the page indicator.
- **AC-77** (ST-8): Given the transition Page overview to edit mode, then allowed: Yes, by Done, going home or going back.
- **AC-78** (ST-9): Given the transition Page overview to edit mode off, then allowed: Yes, only when Vellum stops being in front.
- **AC-79** (ST-10): Given the transition Edit mode off, or an item in hand, to page overview, then allowed: No: with edit mode off the tap changes page (FR-HOME-01-8).
