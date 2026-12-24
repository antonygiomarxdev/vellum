# FRD-03: Folders

Status: Draft

## Summary

Dropping one app in the middle of another makes a folder in that place, with a name suggested from the apps' category. The user can rename it, add apps, reorder them and drag them out. A folder shows nine apps per folder page and works the same in the dock. It lives until its last app leaves, then disappears. A drag or a rename that is interrupted never loses an app.

Last change: 2026-12-24, where a drop without moving goes, changing folder page, an interrupted drag, and other gaps of the independent review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-9.

## Behavior
**Going home** and **going back** mean what they mean in [FRD-01](FRD-01-pages-and-dock.md). **Place**, **in hand**, **middle**, **sides** and **hover time** (0.6 seconds) mean what they mean in [FRD-02](FRD-02-arranging.md), and dragging works as it says there. A **folder page** is one of the pages inside a folder: 3 columns by 3 rows, nine positions, numbered in reading order and on across the pages, so position 10 is the first of the second folder page. A closed folder shows small the icons of its first nine apps, 3 by 3, in their order.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-03-1 | WHEN | WHEN the user drops an app in the middle of another app, the system shall put both in a new folder where the other app was. |
| FR-HOME-03-2 | WHEN | WHEN a folder is made, the system shall name it as the decision table says. |
| FR-HOME-03-3 | WHEN | WHEN the user drops an app in the middle of a closed folder, the system shall add the app after the folder's last one. |
| FR-HOME-03-4 | WHEN | WHEN the user holds an app in hand in the middle of a folder or of another app for the hover time, the system shall open that folder, or a new one with both apps. |
| FR-HOME-03-5 | WHEN | WHEN the user drops an app inside an open folder, the system shall put it in that position and shift the others. |
| FR-HOME-03-6 | WHEN | WHEN the user holds an app in hand outside an open folder for the hover time, the system shall close the folder and keep the app in hand. |
| FR-HOME-03-7 | WHEN | WHEN an app leaves a folder, the system shall close the folder's other apps up, keeping their order. |
| FR-HOME-03-8 | WHEN | WHEN the last app leaves a folder, the system shall remove the folder. |
| FR-HOME-03-9 | WHEN | WHEN the user taps a folder, the system shall open it on its first folder page. |
| FR-HOME-03-10 | WHEN | WHEN the user taps outside an open folder, the system shall close it. |
| FR-HOME-03-11 | WHILE | WHILE an open folder has more than one folder page, the system shall show one mark per folder page with the open one highlighted. |
| FR-HOME-03-12 | WHEN | WHEN the user swipes sideways in an open folder, the system shall change folder page as FRD-01 RULE-2 does for pages, with the folder's width in place of the page's. |
| FR-HOME-03-13 | WHEN | WHEN the user picks Rename in a folder's menu or taps the name of an open folder in edit mode, the system shall open the folder with its name ready to be typed over. |
| FR-HOME-03-14 | WHEN | WHEN the user finishes typing, the system shall keep the name as RULE-7 says. |
| FR-HOME-03-15 | IF | IF a drag from or into a folder is interrupted THEN the system shall leave every folder as it was before the drag. |
| FR-HOME-03-16 | always | The system shall never make, name, fill or empty a folder without the user's own action, except when its apps are gone (FRD-04 RULE-8). |
| FR-HOME-03-17 | WHERE | WHERE a screen reader is on, the system shall offer making, filling, reordering, emptying and renaming a folder as actions without dragging. |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | A new folder takes the place of the app that was dropped on, on a page or in the dock, with that app first and the dropped one second. When the new folder opened before the drop, the position of the drop decides (RULE-5). The dropped app's old place stays empty. Only two apps make a folder: a folder or a widget in hand never does, and its drop takes the place as FRD-02 says. | FR-HOME-03-1 |
| RULE-2 | The suggested name is a category name from the table below, in the phone's language at that moment. From then on it is plain text: it changes only when the user renames the folder. Two folders can have the same name. | FR-HOME-03-2, FR-HOME-03-16 |
| RULE-3 | An app dropped in the middle of a closed folder goes last, also when it was lifted from that folder: an app of a folder has no place of its own on the page (FRD-02 DT-1). A folder never holds a folder or a widget. | FR-HOME-03-3 |
| RULE-4 | With an app in hand, a folder opens after the hover time in its middle, on its last folder page, and closes after the hover time with the finger outside it. A drop outside before that time returns the app to where it was lifted. While the finger has not moved beyond the touch distance since the folder opened, it does not count as outside, and a drop puts the app last, wherever the open folder is. While a folder is open the page edges do nothing; their hover time starts once it has closed. Over an app, the new folder opens the same way and exists only if the app is dropped in it. | FR-HOME-03-4, FR-HOME-03-6 |
| RULE-5 | Inside a folder there are no empty positions, on any folder page. A dropped app takes the position its center is over, over none the nearest one, or the end when that position is past the last app, and the others shift with their order kept. With the finger inside the folder and within 5% of its width from a side edge, the folder page on that side opens after the hover time, and one more after each further hover time. A folder page left empty by the app in hand stays until the drop. At the right edge of the last folder page an empty one is added, only when that page is full without the app in hand; it goes if nothing is dropped in it. | FR-HOME-03-5, FR-HOME-03-7 |
| RULE-6 | A folder with one app is still a folder. It disappears when the last app is dropped elsewhere, taken off the home pages or deleted from the phone. On a page its place stays empty; the dock closes up. A folder has no minus badge in edit mode. While its only app is in hand, the folder counts as gone when the drop is worked out, but it stays if the app returns or is dropped in the middle of it. | FR-HOME-03-7, FR-HOME-03-8 |
| RULE-7 | The typed name is kept when the user confirms, taps outside the name, goes back or goes home, or when Vellum stops being in front. Spaces at both ends are taken off and a line break counts as a space. A name with nothing left is not kept: the previous one stays. A name holds up to 50 characters as the user sees them, an emoji counting as one; what goes past them is not entered. While the name is being typed, a tap outside it, inside or outside the folder, only keeps the name and ends the typing. When Vellum stops being in front the typing ends too, and the folder stays open. | FR-HOME-03-13, FR-HOME-03-14 |
| RULE-8 | A tap opens a folder in edit mode and out of it, on a page and in the dock. A tap outside closes only the folder, and edit mode stays as it was. Inside, a tap on an empty spot does nothing and a long press there starts edit mode; Done ends edit mode and leaves the folder open. Each folder page holds nine apps, and there is no limit of folder pages. Swiping past the first or last folder page returns to it. A tap on the left or right half of the marks moves one folder page that way. | FR-HOME-03-9, FR-HOME-03-10, FR-HOME-03-11, FR-HOME-03-12 |
| RULE-9 | A drag from or into a folder is interrupted in the cases of FRD-02 RULE-11. The app returns to the position or place it was lifted from, and a new folder that was only open in the drag does not exist. A folder that closed in the drag stays closed, and one that opened in it closes. | FR-HOME-03-15 |
| RULE-10 | With a screen reader, after "Move" on an app the user can pick "Create folder" on another app, "Add to folder" on a folder, or "Move here" on a position of an open folder. An app in an open folder in edit mode also has "Move out of folder", which closes the folder and leaves the app picked for a destination. On the marks and on each app of an open folder the reader offers "Next page" and "Previous page" ("Página siguiente", "Página anterior"). A move inside a folder is spoken as "Maps moved to position 3 in Work" ("Mapas se movió a la posición 3 en Work"). | FR-HOME-03-17 |

The category is the one each app declares to the phone. These are all the categories the phone knows.

| Category | Name in English | Name in Spanish |
|---|---|---|
| Games | Games | Juegos |
| Audio or music | Music | Música |
| Video or films | Video | Video |
| Images or photos | Photos | Fotos |
| Social | Social | Social |
| News | News | Noticias |
| Maps or navigation | Travel | Viajes |
| Productivity | Productivity | Productividad |
| Accessibility | Accessibility | Accesibilidad |
| None declared | Folder | Carpeta |

In the examples edit mode is on and the phone's language is English, unless something else is said. "B1" to "B12" are the apps of a folder, in order.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Chat is in place 3 and Friends in place 8 of page 1; both are Social | The user drops Friends in the middle of Chat | A folder named "Social" is in place 3 with Chat and Friends in that order, and place 8 is empty |
| EX-2 | RULE-1 | boundary | Chat is in place 2 of a page 400 wide, from 100 to 200 across | The user drops Friends with its center at 125 across, over Chat | A folder with Chat and Friends is in place 2 |
| EX-3 | RULE-1 | negative | Chat is in place 2 of a page 400 wide, from 100 to 200 across, and place 3 is empty | The user drops Friends with its center at 124 across, over Chat | No folder is made: Friends is in place 2 and Chat in place 3 |
| EX-4 | RULE-1 | boundary | The dock holds Phone, Messages, Browser, Camera; Maps is on page 1 | The user drops Maps in the middle of Browser | The dock holds Phone, Messages, a folder with Browser and Maps, and Camera |
| EX-5 | RULE-1 | negative | A folder named Work is in place 1, Chat is in place 2 and place 3 is empty | The user drops the folder in the middle of Chat | Work is in place 2, Chat in place 3, and no app went into Work |
| EX-6 | RULE-2 | positive | The phone's language is Spanish; two apps are Games | The user drops one in the middle of the other | The folder is named "Juegos" |
| EX-7 | RULE-2 | negative | A folder got the suggested name "Games" in English | The user changes the phone's language to Spanish | The folder is still named "Games" |
| EX-8 | RULE-2 | negative | A folder named "Social" holds Chat, Friends and two Games | The user takes Chat and Friends out | The folder is still named "Social" |
| EX-9 | RULE-2 | boundary | A folder named "Social" exists | The user makes another from two Social apps | Both folders are named "Social" |
| EX-10 | RULE-3 | positive | A closed folder holds B1 to B3; Maps is in place 9 | The user drops Maps in the middle of the folder | The folder holds B1, B2, B3, Maps, and place 9 is empty |
| EX-11 | RULE-3 | boundary | A closed folder holds B1 to B9, one full folder page | The user drops Maps in the middle of the folder | Maps is in position 10, alone on the second folder page |
| EX-12 | RULE-3 | negative | Folders Work and Home are in places 1 and 2, and place 3 is empty | The user drops Work in the middle of Home | Work is in place 2, Home in place 3, and both hold the same apps as before |
| EX-13 | RULE-3 | negative | A page holds only a folder in place 1 and a Clock widget in places 9, 10, 13 and 14 | The user drops the widget with its top left on the folder | The widget takes places 1, 2, 5 and 6, and the folder is in place 3 with the same apps |
| EX-14 | RULE-4 | positive | A closed folder holds B1 to B3 and Maps is in hand | The user holds Maps in its middle for 0.6 seconds | The folder opens and Maps is still in hand |
| EX-15 | RULE-4 | boundary | A closed folder holds B1 to B3 and Maps is in hand | The user holds Maps in its middle for 0.5 seconds and moves on | The folder stays closed and holds B1 to B3 |
| EX-16 | RULE-4 | positive | An open folder holds B1 to B3 and B2 is in hand | The user holds B2 outside the folder for 0.6 seconds and drops it on place 9 of the page, which is empty | The folder is closed with B1 and B3, and B2 is in place 9 |
| EX-17 | RULE-4 | negative | An open folder holds B1 to B3 and B2 is in hand | The user drops B2 outside the folder after 0.5 seconds there | The folder stays open with B1, B2, B3 |
| EX-18 | RULE-4 | negative | Maps is in hand from place 9 and a new folder with Chat has opened under it | The user takes Maps out of it, waits for it to close and drops Maps on place 9 | Chat is in its place as an app, Maps is in place 9 and there is no folder |
| EX-19 | RULE-5 | positive | An open folder holds B1 to B5 | The user drops B1 on position 3 | The order is B2, B3, B1, B4, B5 |
| EX-20 | RULE-5 | boundary | An open folder holds B1 to B5 | The user drops B1 on position 9 | The order is B2, B3, B4, B5, B1, with B1 in position 5 |
| EX-21 | RULE-5 | boundary | An open folder holds B1 to B10 | The user drags B1 out to an empty place of the page | The folder has one folder page, with B2 to B10 |
| EX-22 | RULE-5 | negative | An open folder holds B1 to B9 and B1 is in hand | The user holds the finger at the folder's right edge, inside it, for 0.6 seconds | No folder page is added |
| EX-23 | RULE-6 | positive | A folder in place 4 holds only Maps | The user drops Maps on place 9, which is empty | Maps is in place 9 and place 4 is empty |
| EX-24 | RULE-6 | boundary | A folder holds Maps and Notes | The user drags Notes out to a page | The folder stays, with Maps |
| EX-25 | RULE-6 | boundary | The dock holds Phone, Messages, Browser and a folder with only Maps | The user drags Maps out and drops it in the dock before Phone | The dock holds Maps, Phone, Messages, Browser |
| EX-26 | RULE-6 | negative | A folder in place 4 holds only Maps, which is in hand; the dock holds four other items | The user drops Maps in the dock between two of them | The folder is in place 4 and holds Maps |
| EX-27 | RULE-6 | boundary | Edit mode is off and an open folder in the dock holds only Maps; the dock has three more items | Maps is deleted from the phone | The folder closes and disappears, and the dock holds three items with no empty place |
| EX-28 | RULE-7 | positive | Edit mode is off and a folder is named "Social" | The user picks "Rename" in its menu, types "Friends" and confirms; in Spanish the entry is "Cambiar nombre" | The folder is open and named "Friends", and edit mode stays off |
| EX-29 | RULE-7 | positive | A folder named "Social" is open | The user taps its name, types "Friends" and goes home | The folder is closed and named "Friends", and edit mode stays on |
| EX-30 | RULE-7 | negative | A folder is named "Social" and its name is being typed over | The user leaves only three spaces and confirms | The folder is still named "Social" |
| EX-31 | RULE-7 | boundary | The name is being typed over | The user types a space, "My bank" and a space, and confirms | The name is "My bank", with only the space between the words |
| EX-32 | RULE-7 | boundary | The name being typed holds 50 characters | The user types one more | The name still holds the same 50 characters |
| EX-33 | RULE-7 | boundary | A folder is named "Social" and the user has typed "Friends" over it | The screen turns off | The folder is named "Friends" |
| EX-34 | RULE-7 | boundary | A folder is named "Social" and the user has typed "Friends" over it without confirming | Vellum is stopped by force and starts again | The folder is named "Social" and holds the same apps |
| EX-35 | RULE-7 | negative | Edit mode is off and a folder named "Social" is open | The user taps its name | Nothing changes and the folder stays open |
| EX-36 | RULE-8 | positive | Edit mode is off and a folder in the dock holds B1 to B12 | The user taps it | It opens on its first folder page with B1 to B9 and two marks, the first highlighted |
| EX-37 | RULE-8 | positive | That folder is open | The user swipes left by most of the folder's width and releases at speed 0 | B10 to B12 are shown and the second mark is highlighted |
| EX-38 | RULE-8 | negative | The second of its two folder pages is open | The user swipes left | The second folder page stays, and the home page below does not change |
| EX-39 | RULE-8 | boundary | A folder holds B1 to B9 | The user taps it | It has one folder page and shows no marks |
| EX-40 | RULE-8 | boundary | A folder is open | The user taps outside it | The folder closes and edit mode stays on |
| EX-41 | RULE-8 | boundary | Edit mode is off, and Maps is in position 10 of a folder on page 2 | The user opens Maps from there and goes home | Page 2 is open with that folder open on its second folder page |
| EX-42 | RULE-9 | positive | B2 was lifted from a folder with B1 to B3 and is in hand over page 2 | The screen turns off | The folder holds B1, B2, B3 in that order and page 2 has not changed |
| EX-43 | RULE-9 | boundary | Maps was lifted from place 9 and a new folder with Chat has opened under it | A call fills the screen | Maps is in place 9, Chat is in its place as an app and there is no folder |
| EX-44 | RULE-9 | boundary | Maps was lifted from a folder that held only Maps, in place 4 | The user goes home before dropping it | The folder is in place 4 and holds Maps |
| EX-45 | RULE-9 | negative | The user dropped Maps in a folder | The screen turns off 1 second later | Maps is in the folder |
| EX-46 | RULE-10 | positive | A screen reader is on; Friends was picked with "Move" | The user picks "Create folder" on Chat; both are Social | The folder is made and "Folder Social created" is spoken; in Spanish, "Crear carpeta" and "Carpeta Social creada" |
| EX-47 | RULE-10 | positive | A screen reader is on; Maps was picked with "Move" and a folder is named Work | The user picks "Add to folder" on it | Maps is last in it and "Maps added to Work" is spoken; in Spanish, "Agregar a la carpeta" and "Mapas se agregó a Work" |
| EX-48 | RULE-10 | positive | A screen reader is on and an open folder holds B1 to B3 | The user picks "Move out of folder" on B2, goes to place 9 of the page, which is empty, and picks "Move here"; in Spanish, "Sacar de la carpeta" | B2 is in place 9 and the folder holds B1 and B3 |
| EX-49 | RULE-10 | negative | A screen reader is on; a folder named Work was picked with "Move" | The user goes to an app on a page | "Move here" and "Cancel move" are offered; "Create folder" is not |
| EX-50 | RULE-6 | negative | Page 1 holds Maps and a folder | The user looks at the page | Maps has a minus badge and the folder has none |
| EX-51 | RULE-4 | boundary | A folder in the dock holds B1 to B3, and it opens above the finger that holds Maps on it | The user lets go without moving | The folder holds B1, B2, B3, Maps |
| EX-52 | RULE-1 | boundary | Maps was held on Chat until the new folder opened | The user drops Maps on position 1 | The folder holds Maps and then Chat |
| EX-53 | RULE-5 | boundary | A folder with B1 to B9 opened under Maps, which came from the page | The user holds the finger at its right edge, inside it, for 0.6 seconds and drops Maps there | Maps is in position 10, alone on a second folder page |
| EX-54 | RULE-6 | boundary | The folder Work in place 4 holds only Maps; the user dragged Maps out and Work closed | The user drops Maps in the middle of Work | Work is in place 4 and holds Maps |

## Decision table
The name of a new folder. "First" is the app that was dropped on, "second" the dropped one.

| ID | First declares a category | Second declares a category | Same category | Name |
|---|---|---|---|---|
| DT-1 | yes | yes | yes | The name of that category |
| DT-2 | yes | yes | no | The name of the first app's category |
| DT-3 | yes | no | n/a | The name of the first app's category |
| DT-4 | no | yes | n/a | The name of the second app's category |
| DT-5 | no | no | n/a | "Folder"; in Spanish, "Carpeta" |

## States

```mermaid
stateDiagram-v2
  state "No folder" as None
  state "Closed" as Closed
  state "Open" as Open
  state "Being renamed" as Naming
  [*] --> None
  None --> Closed: app dropped on app (ST-1)
  Closed --> Open: tap or hover (ST-2)
  Open --> Closed: tap outside, go home or back (ST-3)
  Open --> Naming: tap the name in edit mode (ST-4)
  Closed --> Naming: Rename in its menu (ST-5)
  Naming --> Open: confirm or go back (ST-6)
  Naming --> Closed: go home (ST-7)
  Closed --> None: last app leaves (ST-8)
  Open --> None: last app leaves (ST-8)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | No folder to a closed folder | Yes, by an app dropped in the middle of another; when it is dropped after the new folder opened, the folder stays open |
| ST-2 | Closed to open | Yes, by a tap, or by the hover time with an app in hand |
| ST-3 | Open to closed | Yes, by a tap outside, going home or going back, or by the hover time outside with an app in hand |
| ST-4 | Open to being renamed | Yes, by a tap on its name in edit mode |
| ST-5 | Closed to being renamed | Yes, by Rename in its menu (FRD-04) |
| ST-6 | Being renamed to open | Yes, by confirming, tapping outside the name, going back, or when Vellum stops being in front |
| ST-7 | Being renamed to closed | Yes, by going home; the typed name is kept |
| ST-8 | Closed or open to no folder | Yes, when its last app leaves |
| ST-9 | A folder with one app or more to no folder, without the user taking its apps out or removing its page, or its apps being gone (FRD-04 RULE-8) | No |

## Invariants
- INV-7: a folder always holds at least one app.
- INV-8: a folder holds only apps, and each app once (FRD-04 RULE-12).
- INV-9: an interrupted drag or rename never changes which apps a folder holds.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 54 examples, 5 decision rows and 9 state rows pass in the automated run: 68 of 68. |
| QC-2 | Performance efficiency | 100 openings and closings of a folder with 30 apps run at 120 Hz with under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | n/a: a folder uses nothing of other apps beyond what FRD-01 checks. |
| QC-4 | Interaction capability | With the screen reader on and no dragging, the user can make, open, fill, reorder, empty and rename a folder: 6 of 6 checked by hand. |
| QC-5 | Reliability | 100 forced stops, each 1 second after a folder changed, lose 0 apps and 0 names. |
| QC-6 | Security | The feature asks for 0 permissions the user must grant, checked on the installed app. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest and in both languages, a name of 50 characters overlaps 0 other items; what does not fit ends in "…", checked on screenshots. |
| QC-9 | Safety | After 10,000 random moves into, inside and out of folders, 0 apps are missing and 0 folders are empty, checked in the automated run. |

## Cross-cutting
- CC-1 applies: no access is asked for (QC-6).
- CC-2 n/a: this feature handles no notification content.
- CC-3 applies: RULE-10, QC-4 and QC-8; with animations removed, folders open and close without movement.
- CC-4 applies: the category names and the texts of the examples exist in both languages, among them EX-28 and EX-46.
- CC-5 applies: QC-2 is the budget.
- CC-6 applies. Apple's pages were read again on 2026-12-21:
  - An app dragged onto another makes a folder; it can have several pages; Rename is in its touch and hold menu; an emptied folder is deleted by itself; an app is dragged out to the page: [Organize your apps in folders](https://support.apple.com/guide/iphone/organize-your-apps-in-folders-iph822ece7dd/ios).
  - Creating a folder and adding to one without dragging: [VoiceOver gestures](https://support.apple.com/guide/iphone/operate-iphone-using-voiceover-gestures-iph3e2e2329/ios).
  - Holding an item over a control to open it: [Drag and drop guideline](https://developer.apple.com/design/human-interface-guidelines/drag-and-drop).
  - Not verified on an iPhone, from the lead's knowledge of iOS: the name when the two apps differ in category; nine apps per folder page and no empty positions (RULE-5, RULE-8); the times and the middle half; the new folder that opens under the app in hand (RULE-4); a dropped app going last (RULE-3); tapping the name in edit mode; a blank name leaving the old one, and going home or back keeping the typed one (RULE-7); a folder without a minus badge (RULE-6); a folder with one app staying (Apple says only that an empty one is deleted); the interruptions of RULE-9.
  - Difference: the category names are Vellum's own words for the categories apps declare on Android (R-HOME-9), not Apple's.
  - Difference: the limit of 50 characters is Vellum's own. Apple states none.

## Information
For each folder: its name, its apps in order, and its place on a page or in the dock. For each app: the category it declares. Which folder and folder page are open is kept only while Vellum runs.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Chat is in place 3 and Friends in place 8 of page 1; both are Social, when The user drops Friends in the middle of Chat, then A folder named "Social" is in place 3 with Chat and Friends in that order, and place 8 is empty.
- **AC-2** (EX-2): Given Chat is in place 2 of a page 400 wide, from 100 to 200 across, when The user drops Friends with its center at 125 across, over Chat, then A folder with Chat and Friends is in place 2.
- **AC-3** (EX-3): Given Chat is in place 2 of a page 400 wide, from 100 to 200 across, and place 3 is empty, when The user drops Friends with its center at 124 across, over Chat, then No folder is made: Friends is in place 2 and Chat in place 3.
- **AC-4** (EX-4): Given The dock holds Phone, Messages, Browser, Camera; Maps is on page 1, when The user drops Maps in the middle of Browser, then The dock holds Phone, Messages, a folder with Browser and Maps, and Camera.
- **AC-5** (EX-5): Given A folder named Work is in place 1, Chat is in place 2 and place 3 is empty, when The user drops the folder in the middle of Chat, then Work is in place 2, Chat in place 3, and no app went into Work.
- **AC-6** (EX-6): Given The phone's language is Spanish; two apps are Games, when The user drops one in the middle of the other, then The folder is named "Juegos".
- **AC-7** (EX-7): Given A folder got the suggested name "Games" in English, when The user changes the phone's language to Spanish, then The folder is still named "Games".
- **AC-8** (EX-8): Given A folder named "Social" holds Chat, Friends and two Games, when The user takes Chat and Friends out, then The folder is still named "Social".
- **AC-9** (EX-9): Given A folder named "Social" exists, when The user makes another from two Social apps, then Both folders are named "Social".
- **AC-10** (EX-10): Given A closed folder holds B1 to B3; Maps is in place 9, when The user drops Maps in the middle of the folder, then The folder holds B1, B2, B3, Maps, and place 9 is empty.
- **AC-11** (EX-11): Given A closed folder holds B1 to B9, one full folder page, when The user drops Maps in the middle of the folder, then Maps is in position 10, alone on the second folder page.
- **AC-12** (EX-12): Given Folders Work and Home are in places 1 and 2, and place 3 is empty, when The user drops Work in the middle of Home, then Work is in place 2, Home in place 3, and both hold the same apps as before.
- **AC-13** (EX-13): Given A page holds only a folder in place 1 and a Clock widget in places 9, 10, 13 and 14, when The user drops the widget with its top left on the folder, then The widget takes places 1, 2, 5 and 6, and the folder is in place 3 with the same apps.
- **AC-14** (EX-14): Given A closed folder holds B1 to B3 and Maps is in hand, when The user holds Maps in its middle for 0.6 seconds, then The folder opens and Maps is still in hand.
- **AC-15** (EX-15): Given A closed folder holds B1 to B3 and Maps is in hand, when The user holds Maps in its middle for 0.5 seconds and moves on, then The folder stays closed and holds B1 to B3.
- **AC-16** (EX-16): Given An open folder holds B1 to B3 and B2 is in hand, when The user holds B2 outside the folder for 0.6 seconds and drops it on place 9 of the page, which is empty, then The folder is closed with B1 and B3, and B2 is in place 9.
- **AC-17** (EX-17): Given An open folder holds B1 to B3 and B2 is in hand, when The user drops B2 outside the folder after 0.5 seconds there, then The folder stays open with B1, B2, B3.
- **AC-18** (EX-18): Given Maps is in hand from place 9 and a new folder with Chat has opened under it, when The user takes Maps out of it, waits for it to close and drops Maps on place 9, then Chat is in its place as an app, Maps is in place 9 and there is no folder.
- **AC-19** (EX-19): Given An open folder holds B1 to B5, when The user drops B1 on position 3, then The order is B2, B3, B1, B4, B5.
- **AC-20** (EX-20): Given An open folder holds B1 to B5, when The user drops B1 on position 9, then The order is B2, B3, B4, B5, B1, with B1 in position 5.
- **AC-21** (EX-21): Given An open folder holds B1 to B10, when The user drags B1 out to an empty place of the page, then The folder has one folder page, with B2 to B10.
- **AC-22** (EX-22): Given An open folder holds B1 to B9 and B1 is in hand, when The user holds the finger at the folder's right edge, inside it, for 0.6 seconds, then No folder page is added.
- **AC-23** (EX-23): Given A folder in place 4 holds only Maps, when The user drops Maps on place 9, which is empty, then Maps is in place 9 and place 4 is empty.
- **AC-24** (EX-24): Given A folder holds Maps and Notes, when The user drags Notes out to a page, then The folder stays, with Maps.
- **AC-25** (EX-25): Given The dock holds Phone, Messages, Browser and a folder with only Maps, when The user drags Maps out and drops it in the dock before Phone, then The dock holds Maps, Phone, Messages, Browser.
- **AC-26** (EX-26): Given A folder in place 4 holds only Maps, which is in hand; the dock holds four other items, when The user drops Maps in the dock between two of them, then The folder is in place 4 and holds Maps.
- **AC-27** (EX-27): Given Edit mode is off and an open folder in the dock holds only Maps; the dock has three more items, when Maps is deleted from the phone, then The folder closes and disappears, and the dock holds three items with no empty place.
- **AC-28** (EX-28): Given Edit mode is off and a folder is named "Social", when The user picks "Rename" in its menu, types "Friends" and confirms; in Spanish the entry is "Cambiar nombre", then The folder is open and named "Friends", and edit mode stays off.
- **AC-29** (EX-29): Given A folder named "Social" is open, when The user taps its name, types "Friends" and goes home, then The folder is closed and named "Friends", and edit mode stays on.
- **AC-30** (EX-30): Given A folder is named "Social" and its name is being typed over, when The user leaves only three spaces and confirms, then The folder is still named "Social".
- **AC-31** (EX-31): Given The name is being typed over, when The user types a space, "My bank" and a space, and confirms, then The name is "My bank", with only the space between the words.
- **AC-32** (EX-32): Given The name being typed holds 50 characters, when The user types one more, then The name still holds the same 50 characters.
- **AC-33** (EX-33): Given A folder is named "Social" and the user has typed "Friends" over it, when The screen turns off, then The folder is named "Friends".
- **AC-34** (EX-34): Given A folder is named "Social" and the user has typed "Friends" over it without confirming, when Vellum is stopped by force and starts again, then The folder is named "Social" and holds the same apps.
- **AC-35** (EX-35): Given Edit mode is off and a folder named "Social" is open, when The user taps its name, then Nothing changes and the folder stays open.
- **AC-36** (EX-36): Given Edit mode is off and a folder in the dock holds B1 to B12, when The user taps it, then It opens on its first folder page with B1 to B9 and two marks, the first highlighted.
- **AC-37** (EX-37): Given That folder is open, when The user swipes left by most of the folder's width and releases at speed 0, then B10 to B12 are shown and the second mark is highlighted.
- **AC-38** (EX-38): Given The second of its two folder pages is open, when The user swipes left, then The second folder page stays, and the home page below does not change.
- **AC-39** (EX-39): Given A folder holds B1 to B9, when The user taps it, then It has one folder page and shows no marks.
- **AC-40** (EX-40): Given A folder is open, when The user taps outside it, then The folder closes and edit mode stays on.
- **AC-41** (EX-41): Given Edit mode is off, and Maps is in position 10 of a folder on page 2, when The user opens Maps from there and goes home, then Page 2 is open with that folder open on its second folder page.
- **AC-42** (EX-42): Given B2 was lifted from a folder with B1 to B3 and is in hand over page 2, when The screen turns off, then The folder holds B1, B2, B3 in that order and page 2 has not changed.
- **AC-43** (EX-43): Given Maps was lifted from place 9 and a new folder with Chat has opened under it, when A call fills the screen, then Maps is in place 9, Chat is in its place as an app and there is no folder.
- **AC-44** (EX-44): Given Maps was lifted from a folder that held only Maps, in place 4, when The user goes home before dropping it, then The folder is in place 4 and holds Maps.
- **AC-45** (EX-45): Given The user dropped Maps in a folder, when The screen turns off 1 second later, then Maps is in the folder.
- **AC-46** (EX-46): Given A screen reader is on; Friends was picked with "Move", when The user picks "Create folder" on Chat; both are Social, then The folder is made and "Folder Social created" is spoken; in Spanish, "Crear carpeta" and "Carpeta Social creada".
- **AC-47** (EX-47): Given A screen reader is on; Maps was picked with "Move" and a folder is named Work, when The user picks "Add to folder" on it, then Maps is last in it and "Maps added to Work" is spoken; in Spanish, "Agregar a la carpeta" and "Mapas se agregó a Work".
- **AC-48** (EX-48): Given A screen reader is on and an open folder holds B1 to B3, when The user picks "Move out of folder" on B2, goes to place 9 of the page, which is empty, and picks "Move here"; in Spanish, "Sacar de la carpeta", then B2 is in place 9 and the folder holds B1 and B3.
- **AC-49** (EX-49): Given A screen reader is on; a folder named Work was picked with "Move", when The user goes to an app on a page, then "Move here" and "Cancel move" are offered; "Create folder" is not.
- **AC-50** (EX-50): Given Page 1 holds Maps and a folder, when The user looks at the page, then Maps has a minus badge and the folder has none.
- **AC-51** (EX-51): Given A folder in the dock holds B1 to B3, and it opens above the finger that holds Maps on it, when The user lets go without moving, then The folder holds B1, B2, B3, Maps.
- **AC-52** (EX-52): Given Maps was held on Chat until the new folder opened, when The user drops Maps on position 1, then The folder holds Maps and then Chat.
- **AC-53** (EX-53): Given A folder with B1 to B9 opened under Maps, which came from the page, when The user holds the finger at its right edge, inside it, for 0.6 seconds and drops Maps there, then Maps is in position 10, alone on a second folder page.
- **AC-54** (EX-54): Given The folder Work in place 4 holds only Maps; the user dragged Maps out and Work closed, when The user drops Maps in the middle of Work, then Work is in place 4 and holds Maps.
- **AC-55** (DT-1): Given first declares a category: yes, second declares a category: yes, same category: yes, then The name of that category.
- **AC-56** (DT-2): Given first declares a category: yes, second declares a category: yes, same category: no, then The name of the first app's category.
- **AC-57** (DT-3): Given first declares a category: yes, second declares a category: no, same category: n/a, then The name of the first app's category.
- **AC-58** (DT-4): Given first declares a category: no, second declares a category: yes, same category: n/a, then The name of the second app's category.
- **AC-59** (DT-5): Given first declares a category: no, second declares a category: no, same category: n/a, then "Folder"; in Spanish, "Carpeta".
- **AC-60** (ST-1): Given the transition No folder to a closed folder, then allowed: Yes, by an app dropped in the middle of another; when it is dropped after the new folder opened, the folder stays open.
- **AC-61** (ST-2): Given the transition Closed to open, then allowed: Yes, by a tap, or by the hover time with an app in hand.
- **AC-62** (ST-3): Given the transition Open to closed, then allowed: Yes, by a tap outside, going home or going back, or by the hover time outside with an app in hand.
- **AC-63** (ST-4): Given the transition Open to being renamed, then allowed: Yes, by a tap on its name in edit mode.
- **AC-64** (ST-5): Given the transition Closed to being renamed, then allowed: Yes, by Rename in its menu (FRD-04).
- **AC-65** (ST-6): Given the transition Being renamed to open, then allowed: Yes, by confirming, tapping outside the name, going back, or when Vellum stops being in front.
- **AC-66** (ST-7): Given the transition Being renamed to closed, then allowed: Yes, by going home; the typed name is kept.
- **AC-67** (ST-8): Given the transition Closed or open to no folder, then allowed: Yes, when its last app leaves.
- **AC-68** (ST-9): Given the transition A folder with one app or more to no folder, without the user taking its apps out or removing its page, or its apps being gone (FRD-04 RULE-8), then allowed: No.
