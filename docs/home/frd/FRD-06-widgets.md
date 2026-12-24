# FRD-06: Widgets and widget stacks

Status: Draft

## Summary

The user adds any widget an installed app offers, or Vellum's own Clock and Calendar, in up to four sizes, and moves, resizes and removes it. A new widget lands at the top left of the open page and a larger one grows in place; the page makes room for both. An adding that is not finished changes nothing. Up to ten widgets of one size form a stack the user swipes up and down. Calendar shows the next events only with calendar access, and just the date without it.

Last change: 2026-12-24, a widget the phone has forgotten, a restore that takes time, long titles, and other gaps of the independent review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-10, R-HOME-17, R-HOME-18, R-HOME-22.

## Behavior
Words used below, with those of [FRD-01](FRD-01-pages-and-dock.md) and [FRD-02](FRD-02-arranging.md), its **middle** and **sides** included. **c2 r3** is the place in column 2 and row 3; c1 r1 is place 1 of FRD-02 and c4 r6 is place 24. A widget **is at** the place of its top left corner. **Small** is 2 columns by 2 rows, **medium** 4 by 2, **large** 4 by 4, **extra large** 4 by 6, the whole page. An **ordinary drop** is RULE-6 for a widget or a stack, and FRD-02 RULE-4 to RULE-7 for an app or a folder. The page **makes room** as FRD-02 RULE-5 to RULE-7 say. The **setup screen** is the one some apps show to prepare their widget.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-06-1 | WHEN | WHEN the user chooses "Add widget" in edit mode, the system shall show the widgets of RULE-1. |
| FR-HOME-06-2 | WHEN | WHEN the user adds a widget in one of its sizes, the system shall put it where RULE-3 says. |
| FR-HOME-06-3 | IF | IF the phone asks whether Vellum may show widgets and the user refuses THEN the system shall add nothing. |
| FR-HOME-06-4 | WHERE | WHERE a widget cannot work without its setup screen, the system shall open that screen before it places the widget. |
| FR-HOME-06-5 | IF | IF the setup is left unfinished or fails THEN the system shall add nothing. |
| FR-HOME-06-6 | WHERE | WHERE a widget's app lets it be set up again, the system shall offer "Edit widget" in the widget's menu. |
| FR-HOME-06-7 | WHEN | WHEN the user picks another size in a widget's menu, the system shall resize the widget as RULE-5 says. |
| FR-HOME-06-8 | WHEN | WHEN the user drops an item in edit mode and a widget is involved, the system shall respond as the decision table says. |
| FR-HOME-06-9 | WHEN | WHEN the user removes a widget or a stack, by its minus badge or its menu, the system shall ask first, as RULE-7 says. |
| FR-HOME-06-10 | WHEN | WHEN the user taps a widget outside edit mode, the system shall do what its app set for that spot, or open the app when it set nothing. |
| FR-HOME-06-11 | WHILE | WHILE a widget's app is paused, stopped or archived, the system shall keep the widget's place and show the app's name with "Paused", or with "Tap to add again" once it was archived. |
| FR-HOME-06-12 | WHEN | WHEN a widget's app is gone (FRD-04 RULE-8) or stops offering that widget, the system shall take the widget away and leave its places empty. |
| FR-HOME-06-13 | IF | IF a widget cannot be shown THEN the system shall say so in its place and keep everything else working. |
| FR-HOME-06-14 | WHILE | WHILE the user drags up or down on a stack outside edit mode, the system shall move its widgets with the finger. |
| FR-HOME-06-15 | WHEN | WHEN the user ends that drag, the system shall settle on the widget RULE-10 names. |
| FR-HOME-06-16 | WHEN | WHEN the user chooses "Edit stack" in a stack's menu, the system shall list its widgets to reorder, remove or drag out. |
| FR-HOME-06-17 | WHEN | WHEN a stack is left with one widget, the system shall show it as an ordinary widget in the same places. |
| FR-HOME-06-18 | always | The system shall show in the Clock widget the phone's time, in the phone's own format, and the city of its time zone in the phone's language, or only the time when the zone names no city. |
| FR-HOME-06-19 | always | The system shall show today's weekday and date in the Calendar widget. |
| FR-HOME-06-20 | WHERE | WHERE calendar access is granted, the system shall show below the date the events of RULE-14. |
| FR-HOME-06-21 | WHEN | WHEN the user adds a Calendar widget and the access was never asked for, the system shall ask for it once. |
| FR-HOME-06-22 | IF | IF calendar access is refused or taken away THEN the system shall show only the date. |
| FR-HOME-06-23 | WHEN | WHEN the user chooses "Show events" in the menu of a Calendar widget without access, the system shall ask again, or open Vellum's page in the phone's settings if the phone no longer asks. |
| FR-HOME-06-24 | WHEN | WHEN the user taps an event outside edit mode, the system shall open that event in the phone's calendar app. |

| Menu entry, in this order | Spanish | Shown for |
|---|---|---|
| "Edit widget" | "Editar widget" | A widget that can be set up again, alone or as the one shown in a stack |
| "Show events" | "Mostrar eventos" | A Calendar without calendar access, alone or as the one shown in a stack |
| "Small", "Medium", "Large", "Extra large" | "Pequeño", "Mediano", "Grande", "Extra grande" | A widget alone, when RULE-2 offers it a size other than its own; its own is marked |
| "Edit stack" | "Editar pila" | A stack |
| "Edit Home Screen", then "Remove widget" or "Remove stack" | "Editar pantalla de inicio", "Quitar widget", "Quitar pila" | Every widget, every stack |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The list shows Vellum's Clock and Calendar first, then the apps that offer widgets for a home page, in the alphabetical order of the phone's language, the widgets of one app in the order it declares them; of two apps with the same name, the personal one first. Each widget shows its name and the sizes of RULE-2, smallest first. Work and private space apps follow RULE-7 of FRD-01; the entries of work apps carry the work mark. Going home or back closes the list, as it does a menu. | FR-HOME-06-1 |
| RULE-2 | Another app's widget is offered in each of the four sizes that lies between the smallest and the largest size the widget accepts, both limits included. What it accepts is compared with the measures of FRD-12 RULE-5 on this screen; a side that cannot be resized accepts only its own length, and on a short screen the measures are those after FRD-12 RULE-8. The examples give these limits in places. If none does, it is offered only in the smallest of the four that holds its smallest accepted size, drawn as large as that space and its largest accepted size allow, and centered. If not even extra large holds it, the list shows it with "Too big for a home page" and it cannot be added. Clock comes in small and medium, Calendar in small, medium and large. | FR-HOME-06-1, FR-HOME-06-2 |
| RULE-3 | A new widget goes to c1 r1 of the open page, as if the user had dropped it there: the page makes room, and what does not fit goes to the next pages. It never forms a stack. The open page stays open. | FR-HOME-06-2 |
| RULE-4 | A widget is on a page only after the phone's question is accepted and the setup is finished. Refusing, going back, going home, an error or a restart of the phone before that leaves no widget and moves nothing; the phone stopping Vellum to free memory does not end the adding: room is made only at the end. An optional setup screen does not open. If the screen of "Edit widget" cannot open, the widget stays as it is, with the message of EX-53 and its app's name. Edit mode stays on, also behind the phone's question and a setup screen, unless the user goes home (FRD-02 RULE-2). | FR-HOME-06-3, FR-HOME-06-4, FR-HOME-06-5, FR-HOME-06-6 |
| RULE-5 | A resized widget keeps its top left place if the new size fits whole on the page there; if not, it takes the nearest block that does. The page makes room as for a drop there, and stays open. A smaller size leaves the freed places empty. A stack offers no other size. | FR-HOME-06-7 |
| RULE-6 | A dropped widget keeps its size and takes the nearest block that fits whole on the page, in any column, and the page makes room. | FR-HOME-06-8 |
| RULE-7 | Vellum asks "Remove this widget?" or "Remove this stack?", with "The apps and their data stay on the phone", "Remove" and "Cancel". Only "Remove" removes, and no other item moves. | FR-HOME-06-9 |
| RULE-8 | Only two things take a widget away without the user removing it: its app is gone, as FRD-04 RULE-8 says (deleted, or turned off in the phone's settings), or a new version of the app no longer offers it. It does not come back by itself. In any other case it keeps its place and size, and also its setup, showing its content again when it can. The exception is a widget the phone has forgotten while its app is there or archived, as when the app was archived, or went and came back while Vellum was stopped: it shows "Tap to add again". A tap then restores the app if it is still archived, and adds the widget again in the same place, as RULE-4 says; until that is finished the place stays kept. When the restore ends, the rest goes on by itself only if Vellum is in front on that page; otherwise, or if it fails, the next tap does it. A tap on the widget of a paused app does what R-LIBRARY-14 says, and on that of a stopped app opens the app. One whose app is being updated or on missing storage shows what the phone still draws, or "Can't show this widget", and a tap does what R-LIBRARY-14 says. A tap on Clock or Calendar opens the phone's own clock or calendar app. | FR-HOME-06-10, FR-HOME-06-11, FR-HOME-06-12, FR-HOME-06-13 |
| RULE-9 | A stack holds 2 to 10 widgets of the same size, of any apps, the same widget twice included. What is dropped goes on top and is the one shown; the rest keep their order below. When two join, the order of each is read from the widget it shows, on past the last to the first: first the dropped one, then the lower one. Swiping does not change the order that is kept. | FR-HOME-06-8 |
| RULE-10 | One swipe changes one widget: up shows the next, down the one before, and after the last comes the first. The change happens from half the stack's height, or at a speed of one stack height per second or more; a fast release against the drag's direction goes back. A drag that catches a moving stack follows FRD-01 RULE-2, with widgets in place of pages. The swipe belongs to the stack, even over a list that could scroll, except down from either top zone and up from the bottom edge (FRD-01). A restart keeps the widget that was shown. A list in a widget that is alone scrolls instead (FRD-01, D-33). | FR-HOME-06-14, FR-HOME-06-15 |
| RULE-11 | "Edit stack" lists the order that is kept, whatever widget shows. With a screen reader a stack offers "Next widget" and "Previous widget" ("Widget siguiente", "Widget anterior"), and each widget of the list "Move up", "Move down" and "Take out of stack" ("Subir", "Bajar", "Sacar de la pila"), which leaves it picked for a destination (FRD-02 RULE-16). Order changes are kept at once and do not change the widget shown. Dragging a widget out turns edit mode on, and its drop on the open page follows the decision table; A drop whose nearest block is that of its stack, on the middle or the sides, returns it; a widget that returns goes back to its position in the stack, which shows what it showed. Its remove button asks as RULE-7 says. If the shown widget leaves, the next one is shown, or the first if it was the last. | FR-HOME-06-16, FR-HOME-06-17 |
| RULE-12 | The Clock and the date follow the phone within 1 second of a new minute, a new day, or a change of time, time zone, language or 12 or 24-hour format. | FR-HOME-06-18, FR-HOME-06-19 |
| RULE-13 | Vellum asks for calendar access by itself only once; closing the question counts as refusing. The widget is added whatever the answer. Without access no event stays on screen. Other widgets, Clock included, never need it. | FR-HOME-06-20, FR-HOME-06-21, FR-HOME-06-22, FR-HOME-06-23 |
| RULE-14 | Events shown are today's that have not ended, then tomorrow's under "Tomorrow". An event among today's is not repeated under "Tomorrow". In each day all-day events go first, then by start time, then by title. Small shows up to 2, medium 3 and large 8, or fewer if larger text needs the room; "2 more today" counts today's events left out. With none left today it says "No events left today". Events the user declined, and calendars hidden in the calendar app, do not appear. | FR-HOME-06-20, FR-HOME-06-24 |
| RULE-15 | Each event shows its title, in one line cut with "…", or "No title", and its start and end in the phone's time zone and format, or "All day". An all-day event belongs to its date in every time zone. An event leaves at the minute it ends. A change in the calendar shows within 5 seconds. | FR-HOME-06-20 |

The phone is in English, with the 24-hour format, unless an example says otherwise. A stack is 200 high, and a speed is in the same units per second.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Weather and Mail offer widgets; Notes offers none | The user chooses "Add widget" in edit mode | The list is Clock, Calendar, Mail, Weather |
| EX-2 | RULE-1 | negative | Diary, in the private space, offers a widget; Keys offers one for the lock screen only | The user opens the list | Neither Diary nor Keys is in it |
| EX-3 | RULE-2 | positive | A Weather widget accepts from 2 by 1 to 4 by 3 | The user looks at its sizes | Small and medium are offered, large is not |
| EX-4 | RULE-2 | boundary | A Search widget is always 4 by 1, a Steps widget always 3 by 3 and a Planner widget always 4 by 5 | The user looks at their sizes | Search is offered only in medium, Steps only in large and Planner only in extra large, each centered at its own size |
| EX-5 | RULE-2 | negative | A Board widget needs at least 5 by 2 | The user looks at the list | Board shows "Too big for a home page" (in Spanish, "No cabe en una página de inicio") and cannot be added |
| EX-6 | RULE-3 | positive | Page 1 is open in edit mode with 8 apps in rows 1 and 2 | The user adds a medium Clock | The Clock is at c1 r1, the 8 apps are in rows 3 and 4 in the same order, and edit mode is on |
| EX-7 | RULE-3 | boundary | Page 1 is open and full with 24 apps; page 2, the last, holds medium widgets at c1 r1 and c1 r3 and a small one at c1 r5 | The user adds a medium Clock | The Clock is at c1 r1 of page 1, with the first 16 apps in rows 3 to 6; the next 4 are at c3 r5, c4 r5, c3 r6 and c4 r6 of page 2, the last 4 in row 1 of a new page 3, and page 1 stays open |
| EX-8 | RULE-3 | boundary | Page 1 holds a small Weather at c1 r1 and Maps at c3 r1 | The user adds a small Clock | The Clock is at c1 r1, Weather at c3 r1 and Maps at c1 r3; there is no stack |
| EX-9 | RULE-4 | positive | A Mail widget needs setup, and the phone asks before Vellum may show it | The user accepts, picks a mailbox and finishes | The Mail widget is on the page and shows that mailbox |
| EX-10 | RULE-4 | negative | The phone asks whether Vellum may show the Mail widget | The user refuses | There is no Mail widget, every page is as it was and edit mode is on |
| EX-11 | RULE-4 | negative | The setup screen of the Mail widget is open | The user goes back, goes home or restarts the phone without finishing | There is no Mail widget and every page is as it was; edit mode is on after going back and off after the other two |
| EX-12 | RULE-4 | negative | The setup screen of the Mail widget cannot be opened | The user adds the widget | Nothing is added, with "Can't add this widget" (in Spanish, "No se puede agregar este widget") |
| EX-13 | RULE-4 | boundary | A Mail widget on the page shows Inbox and can be set up again | The user chooses "Edit widget" and goes back without finishing | The widget still shows Inbox, in the same places |
| EX-14 | RULE-5 | positive | A small Weather is at c1 r1, Maps at c3 r1 and Notes at c4 r1; the rest of the page is empty | The user picks medium | Weather is medium at c1 r1, Maps is at c1 r3 and Notes at c2 r3 |
| EX-15 | RULE-5 | boundary | Page 1 is the last page, with a small Weather at c1 r1 and apps in the other 20 places | The user picks medium | Weather is medium at c1 r1, the first 16 apps fill rows 3 to 6 in order, the last 4 are in row 1 of a new page 2, and page 1 stays open |
| EX-16 | RULE-6 | positive | A small Clock is at c1 r1 of page 1; page 2 is empty from row 3 down | The user drags it to page 2 and drops it with its corner on c2 r3 | The Clock is at c2 r3 of page 2, and c1 r1 to c2 r2 of page 1 are empty |
| EX-17 | RULE-6 | boundary | A small Clock is at c1 r1; the rest of the page is empty | The user drops it with its corner on c4 r6 | The Clock is at c3 r5, wholly on the page |
| EX-18 | RULE-7 | positive | A small Clock is at c1 r1 and Maps at c3 r1 | The user taps the Clock's minus badge and then "Remove" | c1 r1 to c2 r2 are empty and Maps is still at c3 r1 |
| EX-19 | RULE-7 | negative | The phone's language is Spanish and a stack is at c1 r1 | The user taps its minus badge and then "Cancelar" | The question was "¿Quitar esta pila?", "Las apps y sus datos siguen en el teléfono", "Quitar" and "Cancelar" (for a widget, "¿Quitar este widget?"); the stack is unchanged |
| EX-20 | RULE-8 | positive | A Mail widget with a mailbox set up is on page 1 | Mail is updated and still offers the widget | The widget has the same places, size and mailbox |
| EX-21 | RULE-8 | boundary | Work apps are paused and a work Mail widget is at c1 r1 | The user looks at the page, then turns work apps on | c1 r1 shows "Mail" and "Paused" (in Spanish, "En pausa"), then the mailbox again |
| EX-22 | RULE-8 | boundary | A Mail widget with a mailbox set up is at c1 r1 and the phone archives Mail | The user taps the widget, the phone restores Mail, and the user finishes its setup | c1 r1 showed "Mail" and "Tap to add again" (in Spanish, "Toca para volver a agregar"); then the Mail widget is there, in the same size |
| EX-23 | RULE-8 | positive | A small Weather is at c1 r1 and Maps at c3 r1 | Weather is deleted from the phone, or turned off in its settings and later on again | c1 r1 to c2 r2 are empty and Maps is still at c3 r1; the widget does not come back |
| EX-24 | RULE-8 | negative | Weather is installed but its widget fails to show | The user looks at the page | Its places show "Can't show this widget" (in Spanish, "No se puede mostrar este widget"), and the other items work |
| EX-25 | RULE-8 | negative | Edit mode is on | The user taps a Weather widget | Weather does not open and edit mode stays on |
| EX-26 | RULE-9 | positive | A small Clock is at c1 r1 and a small Weather at c3 r1 | The user drops Weather on the middle of the Clock | A stack is at c1 r1 with Weather shown and the Clock second; c3 r1 to c4 r2 are empty |
| EX-27 | RULE-9 | boundary | A small stack at c1 r1 holds 9 widgets, Clock, Mail and Notes the first three, and shows Mail | The user drops a small Weather on its middle | The stack holds 10 with Weather shown; the next ones are Mail and Notes, and the last of all is the Clock |
| EX-28 | RULE-9 | boundary | A medium Weather is at c1 r1 and a medium Clock at c1 r3; each place is 100 wide and 100 high | The user drops the Clock with its center 200 across and 50 down the page | A stack is at c1 r1 with the Clock shown and Weather second |
| EX-29 | RULE-9 | negative | A small stack of 10 is at c1 r1, a small Weather at c1 r5, and the page has nothing else | The user drops Weather on the exact center of the stack | Weather is at c1 r1, and the stack is at c3 r1 with its 10 widgets |
| EX-30 | RULE-9 | negative | A medium Weather is at c1 r1, a small Clock at c1 r5, and the page has nothing else | The user drops the Clock on the exact center of Weather | There is no stack: the Clock is at c2 r1 and Weather at c1 r3 |
| EX-31 | RULE-10 | positive | A stack of Clock, Weather, Mail shows the Clock | The user drags up by 100 and releases at speed 0 | Weather is shown |
| EX-32 | RULE-10 | boundary | The same stack shows the Clock | The user drags up by 99 and releases at speed 199 | The Clock is shown |
| EX-33 | RULE-10 | boundary | The same stack shows Mail, the last one | The user drags up by 20 and releases at speed 200 | The Clock is shown |
| EX-34 | RULE-10 | boundary | A stack of a Mail list and the Clock, outside both top zones, shows the list, which could scroll | The user swipes down on it by 150 | The Clock is shown, the list did not scroll and search did not open |
| EX-35 | RULE-10 | negative | A stack is at c1 r1 | The user swipes down on it from the top left zone | The notification center opens and the stack does not change |
| EX-36 | RULE-11 | positive | "Edit stack" lists Clock, Weather, Mail, and the stack shows the Clock | The user drags Mail to the top, removes Weather and confirms, and the phone restarts | The stack holds Mail and then the Clock, still shows the Clock, and the Weather app stays installed |
| EX-37 | RULE-11 | boundary | Edit mode is off; a small stack of Clock and Weather is at c1 r1 and a small Mail at c3 r5 | The user opens "Edit stack", drags Weather out and drops it on the middle of Mail | The Clock is an ordinary widget at c1 r1, a stack at c3 r5 shows Weather with Mail second, and edit mode is on |
| EX-38 | RULE-11 | boundary | A stack of Clock, Weather, Mail shows Mail | Mail is deleted from the phone | The stack holds Clock and Weather and shows the Clock |
| EX-39 | RULE-12 | positive | It is 14:05 in Managua | The user looks at the Clock | It shows "14:05" and "Managua"; with the 12-hour format, "2:05 PM" |
| EX-40 | RULE-12 | boundary | It is Monday 2026-12-21, 23:59 | One minute passes | The Clock shows "00:00" ("12:00 AM" with 12 hours), and Calendar "Tuesday, December 22" (in Spanish, "martes, 22 de diciembre") |
| EX-41 | RULE-12 | boundary | It is 23:30 on Monday 2026-12-21 in Managua | The phone's time zone changes to Madrid | The Clock shows "06:30" and "Madrid", and Calendar "Tuesday, December 22" |
| EX-42 | RULE-13 | positive | The access was never asked for; today has one event, Review, 10:30 to 11:30, and it is 09:00 | The user adds a Calendar widget and grants the access | The widget shows "Monday, December 21" and "Review", "10:30 – 11:30", and edit mode is on |
| EX-43 | RULE-13 | negative | The access was never asked for | The user adds a Calendar widget and refuses | The widget is on the page with "Monday, December 21" and nothing else; a second Calendar widget asks nothing |
| EX-44 | RULE-13 | negative | A Calendar widget shows events | The user takes the access away in the phone's settings and goes home | The widget is in the same place with only the date |
| EX-45 | RULE-13 | boundary | The user refused twice and the phone no longer asks | The user chooses "Show events" (in Spanish, "Mostrar eventos"), grants the access in the settings that open and goes home | The widget shows the date and the events |
| EX-46 | RULE-14 | positive | It is 09:00; today has Holiday (all day), Review 10:30, Lunch 13:00, Gym 18:00 and Dinner 20:00 | The user looks at a medium Calendar | It shows Holiday, Review, Lunch and "2 more today" (in Spanish, "2 más hoy") |
| EX-47 | RULE-14 | boundary | It is 21:00; today's events have ended; tomorrow has Dentist at 09:00 | The user looks at a small Calendar | It shows "No events left today" and, under "Tomorrow", Dentist (in Spanish, "No quedan eventos hoy" and "Mañana") |
| EX-48 | RULE-14 | negative | Today has only an event the user declined and one in a hidden calendar; tomorrow has none | The user looks at the widget | It shows the date and "No events left today" only |
| EX-49 | RULE-15 | boundary | Review runs from 10:30 to 11:30 | It is 11:29, then 11:30 | Review is shown at 11:29 and gone at 11:30 |
| EX-50 | RULE-15 | positive | Holiday is all day on 2026-12-21 and Call starts at 15:00 and ends at 16:00 in Managua | The phone's time zone changes to Mexico City, 0 hours apart, and then to Bogotá, 1 hour ahead | Holiday stays on December 21 with "All day" (in Spanish, "Todo el día"); Call shows "15:00 – 16:00", then "16:00 – 17:00" |
| EX-51 | RULE-8 | positive | A To-do widget has a check box that marks a task done | The user taps the box, and then an empty part of the widget | The task is done and To-do does not open; then To-do opens |
| EX-52 | RULE-8 | boundary | A small Weather is at c1 r1 | Weather is updated and no longer offers that widget | c1 r1 to c2 r2 are empty and the Weather app stays where it is |
| EX-53 | RULE-8 | negative | No calendar app is installed | The user taps the Calendar widget | The same page stays open with "Can't open Calendar" (in Spanish, "No se puede abrir Calendario") |
| EX-54 | RULE-9 | boundary | A small stack of 4 is at c1 r1 and one of 6 at c3 r1 | The user drops the stack of 6 on the middle of the other | One stack of 10 is at c1 r1: the 6 on top in their order, then the 4 |
| EX-55 | RULE-9 | negative | A small Clock is at c1 r1, Maps at c1 r6, and the page has nothing else | The user drops Maps on c1 r1 | There is no stack and no folder: Maps is at c1 r1 and the Clock at c2 r1 |
| EX-56 | RULE-10 | boundary | A stack of Clock, Weather, Mail shows the Clock | The user drags up by 120, then releases moving down at speed 200 | The Clock is shown |
| EX-57 | RULE-10 | negative | Edit mode is on and the same stack shows the Clock | The user swipes up on it by 150 | The Clock is shown |
| EX-58 | RULE-5 | negative | A small stack shows a Weather that can be set up again, over a Clock | The user opens its menu | It shows "Edit widget", "Edit stack", "Edit Home Screen" and "Remove stack", in that order, and no size |
| EX-59 | RULE-14 | positive | A Calendar widget shows Review | The user taps Review | The phone's calendar app opens on Review |
| EX-60 | RULE-15 | boundary | An event without a title runs from 23:00 on December 20 to 01:00 on December 21 | It is 00:30 on December 21 | It is among today's events as "No title" (in Spanish, "Sin título"), "23:00 – 01:00" |
| EX-61 | RULE-3 | boundary | Page 1 is the last page and holds three medium widgets: Weather at c1 r1, Mail at c1 r3 and Steps at c1 r5 | The user adds a medium Clock | The Clock is at c1 r1 of page 1, Mail and Steps do not move, and Weather is at c1 r1 of a new page 2 |
| EX-62 | RULE-5 | boundary | A small Weather is at c3 r5 and the page has nothing else | The user picks medium, and then small | Weather is medium at c1 r5; then small at c1 r5, with c3 r5 to c4 r6 empty |

## Decision table
For a drop on a page or the dock in edit mode. "Together" is how many widgets both items hold. The first row that matches wins, top to bottom.

| ID | Dropped item | Dropped on | Same size | Together | Result |
|---|---|---|---|---|---|
| DT-1 | widget or stack | the dock | any | any | It returns to the places it came from |
| DT-2 | widget or stack | the middle of a widget or stack | yes | 2 to 10 | One stack in the places of the lower item, as RULE-9 says |
| DT-3 | widget or stack | the middle of a widget or stack | yes | 11 or more | No stack: an ordinary drop |
| DT-4 | widget or stack | the middle of a widget or stack | no | any | No stack: an ordinary drop |
| DT-5 | widget or stack | an app, a folder, an empty place or the sides of a widget | any | any | No stack and no folder: an ordinary drop |
| DT-6 | app or folder | a widget or stack | any | any | No stack and no folder: an ordinary drop |

## States
The life of one widget.

```mermaid
stateDiagram-v2
  state "Being added" as Adding
  state "On a page" as Page
  state "In a stack" as Stack
  state "Paused" as Paused
  [*] --> Adding: chosen (ST-1)
  Adding --> Page: accepted and set up (ST-2)
  Adding --> [*]: refused, left or restarted (ST-3)
  Page --> Stack: dropped on one of its size (ST-4)
  Stack --> Page: taken out or left alone (ST-4)
  Page --> Paused: app paused (ST-5)
  Paused --> Page: app back (ST-5)
  Page --> [*]: removed, or app deleted (ST-6)
  Stack --> [*]: removed, or app deleted (ST-6)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | Chosen in the list to being added | Yes, only by the user |
| ST-2 | Being added to on a page | Yes, once RULE-4 is met |
| ST-3 | Being added to gone | Yes, leaving nothing behind |
| ST-4 | On a page to in a stack, and back | Yes, only by the user, or when the other widgets of its stack are gone |
| ST-5 | On a page or in a stack to paused, and back | Yes, in the same places and the same position in its stack; back from archived only by the tap of RULE-8 |
| ST-6 | On a page, in a stack or paused to gone | Yes, only in the cases of RULE-7 and RULE-8 |
| ST-7 | Gone to on a page without the user adding it, such as when its app is installed or turned on again | No |

## Invariants
- INV-61: a stack holds from 2 to 10 widgets, all of the same size.
- INV-62: every widget lies wholly on one page, and none is in the dock or a folder.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 62 examples, 6 decision rows and 7 state rows pass in the automated run: 75 of 75. |
| QC-2 | Performance efficiency | 100 swipes on a stack of ten and 100 page swipes over pages full of widgets run at 120 Hz with under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | The widgets of the 10 most used apps on the owner's phone that offer one can be added, set up, tapped and removed: 10 of 10 checked by hand. |
| QC-4 | Interaction capability | Adding, moving, resizing, stacking, changing the shown widget, reordering and removing each have a way without a drag for a screen reader user, 7 of 7 checked by hand with the screen reader on. |
| QC-5 | Reliability | With 30 widgets on 5 pages, two stacks of ten among them, the phone stops Vellum for its use of memory 0 times in 24 hours, read from the phone's record of stopped apps. |
| QC-6 | Security | Calendar access, to read only, is the 1 permission asked for, and 0 event titles are found in Vellum's kept files and logs after the EX-46 test. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest and in both languages, 0 texts of Clock and Calendar but the titles of events are cut in any size, checked on screenshots. |
| QC-9 | Safety | A widget that fails on every try leaves the phone app one tap away: Vellum starts and opens it 10 of 10 times. |

## Cross-cutting
- CC-1 applies: calendar access only, optional (RULE-13). The phone's question about widgets is its own.
- CC-2 applies: events never leave the phone and are not written down (QC-6).
- CC-3 applies: QC-4 and QC-8; with animations removed, stacks change without movement.
- CC-4 applies: every text here exists in both languages; the one not in the rules, the examples or the menu table is "Add widget" ("Agregar widget").
- CC-5 applies: QC-2 is the budget.
- CC-6 applies. Apple's pages, read again on 2026-12-21:
  - Adding, sizes, "Edit widget", removing with a question, stacks of up to ten and "Edit Stack": [Widgets article](https://support.apple.com/en-us/118610) and [Add widgets](https://support.apple.com/guide/iphone/add-edit-and-remove-widgets-iphb8f1bf206/ios). Changing the size from the menu: [Customize widgets](https://support.apple.com/guide/iphone/customize-apps-and-widgets-on-the-home-screen-iph385473442/27/ios/27). Tapping: [Widgets guideline](https://developer.apple.com/design/human-interface-guidelines/widgets).
  - Not stated by Apple and not verified on an iPhone: that a new widget lands exactly at c1 r1 (RULE-3), how a resized one keeps its place and the page makes room (RULE-5), RULE-6, the order of the menu, edit mode after dragging a widget out of "Edit stack" (RULE-11), RULE-9's order on top and joining two stacks, RULE-10's thresholds and going round, a full stack or another size making room (DT-3, DT-4), and what Clock and Calendar show (RULE-12, RULE-14, RULE-15).
  - Difference: iOS turns an app icon into its widget; that is left for later (D-36). Automatic rotation and suggestions are PRD non-goals. Apple has an extra large size and gives no measures; 4 by 6 is Vellum's own (D-32).
  - Difference, from Android: the phone's question, setup screens, paused apps and sizes other than the four do not exist on iOS ([home apps and widgets](https://developer.android.com/develop/ui/views/appwidgets/host), [setup](https://developer.android.com/develop/ui/compose/glance/configuration)). The phone treats the widgets of an archived app as removed ([its widget service](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/appwidget/java/com/android/server/appwidget/AppWidgetServiceImpl.java)); not tried on a phone.

## Information
For each widget: which widget of which app, personal or work, its size, its page and place, and its own setup, which its app keeps. For each stack: its widgets in order and the one shown. Whether calendar access was already asked for. Events are read when shown and not kept.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Weather and Mail offer widgets; Notes offers none, when The user chooses "Add widget" in edit mode, then The list is Clock, Calendar, Mail, Weather.
- **AC-2** (EX-2): Given Diary, in the private space, offers a widget; Keys offers one for the lock screen only, when The user opens the list, then Neither Diary nor Keys is in it.
- **AC-3** (EX-3): Given A Weather widget accepts from 2 by 1 to 4 by 3, when The user looks at its sizes, then Small and medium are offered, large is not.
- **AC-4** (EX-4): Given A Search widget is always 4 by 1, a Steps widget always 3 by 3 and a Planner widget always 4 by 5, when The user looks at their sizes, then Search is offered only in medium, Steps only in large and Planner only in extra large, each centered at its own size.
- **AC-5** (EX-5): Given A Board widget needs at least 5 by 2, when The user looks at the list, then Board shows "Too big for a home page" (in Spanish, "No cabe en una página de inicio") and cannot be added.
- **AC-6** (EX-6): Given Page 1 is open in edit mode with 8 apps in rows 1 and 2, when The user adds a medium Clock, then The Clock is at c1 r1, the 8 apps are in rows 3 and 4 in the same order, and edit mode is on.
- **AC-7** (EX-7): Given Page 1 is open and full with 24 apps; page 2, the last, holds medium widgets at c1 r1 and c1 r3 and a small one at c1 r5, when The user adds a medium Clock, then The Clock is at c1 r1 of page 1, with the first 16 apps in rows 3 to 6; the next 4 are at c3 r5, c4 r5, c3 r6 and c4 r6 of page 2, the last 4 in row 1 of a new page 3, and page 1 stays open.
- **AC-8** (EX-8): Given Page 1 holds a small Weather at c1 r1 and Maps at c3 r1, when The user adds a small Clock, then The Clock is at c1 r1, Weather at c3 r1 and Maps at c1 r3; there is no stack.
- **AC-9** (EX-9): Given A Mail widget needs setup, and the phone asks before Vellum may show it, when The user accepts, picks a mailbox and finishes, then The Mail widget is on the page and shows that mailbox.
- **AC-10** (EX-10): Given The phone asks whether Vellum may show the Mail widget, when The user refuses, then There is no Mail widget, every page is as it was and edit mode is on.
- **AC-11** (EX-11): Given The setup screen of the Mail widget is open, when The user goes back, goes home or restarts the phone without finishing, then There is no Mail widget and every page is as it was; edit mode is on after going back and off after the other two.
- **AC-12** (EX-12): Given The setup screen of the Mail widget cannot be opened, when The user adds the widget, then Nothing is added, with "Can't add this widget" (in Spanish, "No se puede agregar este widget").
- **AC-13** (EX-13): Given A Mail widget on the page shows Inbox and can be set up again, when The user chooses "Edit widget" and goes back without finishing, then The widget still shows Inbox, in the same places.
- **AC-14** (EX-14): Given A small Weather is at c1 r1, Maps at c3 r1 and Notes at c4 r1; the rest of the page is empty, when The user picks medium, then Weather is medium at c1 r1, Maps is at c1 r3 and Notes at c2 r3.
- **AC-15** (EX-15): Given Page 1 is the last page, with a small Weather at c1 r1 and apps in the other 20 places, when The user picks medium, then Weather is medium at c1 r1, the first 16 apps fill rows 3 to 6 in order, the last 4 are in row 1 of a new page 2, and page 1 stays open.
- **AC-16** (EX-16): Given A small Clock is at c1 r1 of page 1; page 2 is empty from row 3 down, when The user drags it to page 2 and drops it with its corner on c2 r3, then The Clock is at c2 r3 of page 2, and c1 r1 to c2 r2 of page 1 are empty.
- **AC-17** (EX-17): Given A small Clock is at c1 r1; the rest of the page is empty, when The user drops it with its corner on c4 r6, then The Clock is at c3 r5, wholly on the page.
- **AC-18** (EX-18): Given A small Clock is at c1 r1 and Maps at c3 r1, when The user taps the Clock's minus badge and then "Remove", then c1 r1 to c2 r2 are empty and Maps is still at c3 r1.
- **AC-19** (EX-19): Given The phone's language is Spanish and a stack is at c1 r1, when The user taps its minus badge and then "Cancelar", then The question was "¿Quitar esta pila?", "Las apps y sus datos siguen en el teléfono", "Quitar" and "Cancelar" (for a widget, "¿Quitar este widget?"); the stack is unchanged.
- **AC-20** (EX-20): Given A Mail widget with a mailbox set up is on page 1, when Mail is updated and still offers the widget, then The widget has the same places, size and mailbox.
- **AC-21** (EX-21): Given Work apps are paused and a work Mail widget is at c1 r1, when The user looks at the page, then turns work apps on, then c1 r1 shows "Mail" and "Paused" (in Spanish, "En pausa"), then the mailbox again.
- **AC-22** (EX-22): Given A Mail widget with a mailbox set up is at c1 r1 and the phone archives Mail, when The user taps the widget, the phone restores Mail, and the user finishes its setup, then c1 r1 showed "Mail" and "Tap to add again" (in Spanish, "Toca para volver a agregar"); then the Mail widget is there, in the same size.
- **AC-23** (EX-23): Given A small Weather is at c1 r1 and Maps at c3 r1, when Weather is deleted from the phone, or turned off in its settings and later on again, then c1 r1 to c2 r2 are empty and Maps is still at c3 r1; the widget does not come back.
- **AC-24** (EX-24): Given Weather is installed but its widget fails to show, when The user looks at the page, then Its places show "Can't show this widget" (in Spanish, "No se puede mostrar este widget"), and the other items work.
- **AC-25** (EX-25): Given Edit mode is on, when The user taps a Weather widget, then Weather does not open and edit mode stays on.
- **AC-26** (EX-26): Given A small Clock is at c1 r1 and a small Weather at c3 r1, when The user drops Weather on the middle of the Clock, then A stack is at c1 r1 with Weather shown and the Clock second; c3 r1 to c4 r2 are empty.
- **AC-27** (EX-27): Given A small stack at c1 r1 holds 9 widgets, Clock, Mail and Notes the first three, and shows Mail, when The user drops a small Weather on its middle, then The stack holds 10 with Weather shown; the next ones are Mail and Notes, and the last of all is the Clock.
- **AC-28** (EX-28): Given A medium Weather is at c1 r1 and a medium Clock at c1 r3; each place is 100 wide and 100 high, when The user drops the Clock with its center 200 across and 50 down the page, then A stack is at c1 r1 with the Clock shown and Weather second.
- **AC-29** (EX-29): Given A small stack of 10 is at c1 r1, a small Weather at c1 r5, and the page has nothing else, when The user drops Weather on the exact center of the stack, then Weather is at c1 r1, and the stack is at c3 r1 with its 10 widgets.
- **AC-30** (EX-30): Given A medium Weather is at c1 r1, a small Clock at c1 r5, and the page has nothing else, when The user drops the Clock on the exact center of Weather, then There is no stack: the Clock is at c2 r1 and Weather at c1 r3.
- **AC-31** (EX-31): Given A stack of Clock, Weather, Mail shows the Clock, when The user drags up by 100 and releases at speed 0, then Weather is shown.
- **AC-32** (EX-32): Given The same stack shows the Clock, when The user drags up by 99 and releases at speed 199, then The Clock is shown.
- **AC-33** (EX-33): Given The same stack shows Mail, the last one, when The user drags up by 20 and releases at speed 200, then The Clock is shown.
- **AC-34** (EX-34): Given A stack of a Mail list and the Clock, outside both top zones, shows the list, which could scroll, when The user swipes down on it by 150, then The Clock is shown, the list did not scroll and search did not open.
- **AC-35** (EX-35): Given A stack is at c1 r1, when The user swipes down on it from the top left zone, then The notification center opens and the stack does not change.
- **AC-36** (EX-36): Given "Edit stack" lists Clock, Weather, Mail, and the stack shows the Clock, when The user drags Mail to the top, removes Weather and confirms, and the phone restarts, then The stack holds Mail and then the Clock, still shows the Clock, and the Weather app stays installed.
- **AC-37** (EX-37): Given Edit mode is off; a small stack of Clock and Weather is at c1 r1 and a small Mail at c3 r5, when The user opens "Edit stack", drags Weather out and drops it on the middle of Mail, then The Clock is an ordinary widget at c1 r1, a stack at c3 r5 shows Weather with Mail second, and edit mode is on.
- **AC-38** (EX-38): Given A stack of Clock, Weather, Mail shows Mail, when Mail is deleted from the phone, then The stack holds Clock and Weather and shows the Clock.
- **AC-39** (EX-39): Given It is 14:05 in Managua, when The user looks at the Clock, then It shows "14:05" and "Managua"; with the 12-hour format, "2:05 PM".
- **AC-40** (EX-40): Given It is Monday 2026-12-21, 23:59, when One minute passes, then The Clock shows "00:00" ("12:00 AM" with 12 hours), and Calendar "Tuesday, December 22" (in Spanish, "martes, 22 de diciembre").
- **AC-41** (EX-41): Given It is 23:30 on Monday 2026-12-21 in Managua, when The phone's time zone changes to Madrid, then The Clock shows "06:30" and "Madrid", and Calendar "Tuesday, December 22".
- **AC-42** (EX-42): Given The access was never asked for; today has one event, Review, 10:30 to 11:30, and it is 09:00, when The user adds a Calendar widget and grants the access, then The widget shows "Monday, December 21" and "Review", "10:30 – 11:30", and edit mode is on.
- **AC-43** (EX-43): Given The access was never asked for, when The user adds a Calendar widget and refuses, then The widget is on the page with "Monday, December 21" and nothing else; a second Calendar widget asks nothing.
- **AC-44** (EX-44): Given A Calendar widget shows events, when The user takes the access away in the phone's settings and goes home, then The widget is in the same place with only the date.
- **AC-45** (EX-45): Given The user refused twice and the phone no longer asks, when The user chooses "Show events" (in Spanish, "Mostrar eventos"), grants the access in the settings that open and goes home, then The widget shows the date and the events.
- **AC-46** (EX-46): Given It is 09:00; today has Holiday (all day), Review 10:30, Lunch 13:00, Gym 18:00 and Dinner 20:00, when The user looks at a medium Calendar, then It shows Holiday, Review, Lunch and "2 more today" (in Spanish, "2 más hoy").
- **AC-47** (EX-47): Given It is 21:00; today's events have ended; tomorrow has Dentist at 09:00, when The user looks at a small Calendar, then It shows "No events left today" and, under "Tomorrow", Dentist (in Spanish, "No quedan eventos hoy" and "Mañana").
- **AC-48** (EX-48): Given Today has only an event the user declined and one in a hidden calendar; tomorrow has none, when The user looks at the widget, then It shows the date and "No events left today" only.
- **AC-49** (EX-49): Given Review runs from 10:30 to 11:30, when It is 11:29, then 11:30, then Review is shown at 11:29 and gone at 11:30.
- **AC-50** (EX-50): Given Holiday is all day on 2026-12-21 and Call starts at 15:00 and ends at 16:00 in Managua, when The phone's time zone changes to Mexico City, 0 hours apart, and then to Bogotá, 1 hour ahead, then Holiday stays on December 21 with "All day" (in Spanish, "Todo el día"); Call shows "15:00 – 16:00", then "16:00 – 17:00".
- **AC-51** (EX-51): Given A To-do widget has a check box that marks a task done, when The user taps the box, and then an empty part of the widget, then The task is done and To-do does not open; then To-do opens.
- **AC-52** (EX-52): Given A small Weather is at c1 r1, when Weather is updated and no longer offers that widget, then c1 r1 to c2 r2 are empty and the Weather app stays where it is.
- **AC-53** (EX-53): Given No calendar app is installed, when The user taps the Calendar widget, then The same page stays open with "Can't open Calendar" (in Spanish, "No se puede abrir Calendario").
- **AC-54** (EX-54): Given A small stack of 4 is at c1 r1 and one of 6 at c3 r1, when The user drops the stack of 6 on the middle of the other, then One stack of 10 is at c1 r1: the 6 on top in their order, then the 4.
- **AC-55** (EX-55): Given A small Clock is at c1 r1, Maps at c1 r6, and the page has nothing else, when The user drops Maps on c1 r1, then There is no stack and no folder: Maps is at c1 r1 and the Clock at c2 r1.
- **AC-56** (EX-56): Given A stack of Clock, Weather, Mail shows the Clock, when The user drags up by 120, then releases moving down at speed 200, then The Clock is shown.
- **AC-57** (EX-57): Given Edit mode is on and the same stack shows the Clock, when The user swipes up on it by 150, then The Clock is shown.
- **AC-58** (EX-58): Given A small stack shows a Weather that can be set up again, over a Clock, when The user opens its menu, then It shows "Edit widget", "Edit stack", "Edit Home Screen" and "Remove stack", in that order, and no size.
- **AC-59** (EX-59): Given A Calendar widget shows Review, when The user taps Review, then The phone's calendar app opens on Review.
- **AC-60** (EX-60): Given An event without a title runs from 23:00 on December 20 to 01:00 on December 21, when It is 00:30 on December 21, then It is among today's events as "No title" (in Spanish, "Sin título"), "23:00 – 01:00".
- **AC-61** (EX-61): Given Page 1 is the last page and holds three medium widgets: Weather at c1 r1, Mail at c1 r3 and Steps at c1 r5, when The user adds a medium Clock, then The Clock is at c1 r1 of page 1, Mail and Steps do not move, and Weather is at c1 r1 of a new page 2.
- **AC-62** (EX-62): Given A small Weather is at c3 r5 and the page has nothing else, when The user picks medium, and then small, then Weather is medium at c1 r5; then small at c1 r5, with c3 r5 to c4 r6 empty.
- **AC-63** (DT-1): Given dropped item: widget or stack, dropped on: the dock, same size: any, together: any, then It returns to the places it came from.
- **AC-64** (DT-2): Given dropped item: widget or stack, dropped on: the middle of a widget or stack, same size: yes, together: 2 to 10, then One stack in the places of the lower item, as RULE-9 says.
- **AC-65** (DT-3): Given dropped item: widget or stack, dropped on: the middle of a widget or stack, same size: yes, together: 11 or more, then No stack: an ordinary drop.
- **AC-66** (DT-4): Given dropped item: widget or stack, dropped on: the middle of a widget or stack, same size: no, together: any, then No stack: an ordinary drop.
- **AC-67** (DT-5): Given dropped item: widget or stack, dropped on: an app, a folder, an empty place or the sides of a widget, same size: any, together: any, then No stack and no folder: an ordinary drop.
- **AC-68** (DT-6): Given dropped item: app or folder, dropped on: a widget or stack, same size: any, together: any, then No stack and no folder: an ordinary drop.
- **AC-69** (ST-1): Given the transition Chosen in the list to being added, then allowed: Yes, only by the user.
- **AC-70** (ST-2): Given the transition Being added to on a page, then allowed: Yes, once RULE-4 is met.
- **AC-71** (ST-3): Given the transition Being added to gone, then allowed: Yes, leaving nothing behind.
- **AC-72** (ST-4): Given the transition On a page to in a stack, and back, then allowed: Yes, only by the user, or when the other widgets of its stack are gone.
- **AC-73** (ST-5): Given the transition On a page or in a stack to paused, and back, then allowed: Yes, in the same places and the same position in its stack; back from archived only by the tap of RULE-8.
- **AC-74** (ST-6): Given the transition On a page, in a stack or paused to gone, then allowed: Yes, only in the cases of RULE-7 and RULE-8.
- **AC-75** (ST-7): Given the transition Gone to on a page without the user adding it, such as when its app is installed or turned on again, then allowed: No.
