# FRD-04: App menu, new apps and removing

Status: Draft

## Summary

A long press on an app, a folder or a widget opens a menu; removing an app asks whether to delete it from the phone or only take it off the home pages.
New apps take the first empty place of the last visible home page, unless a setting sends them only to the App Library.
A deleted app disappears with its widgets and nothing else moves; an app that is updating, paused or archived keeps its place.

Last change: 2026-12-24, widgets of an app that came back, apps that came with the phone, and other gaps of the independent review

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-11, R-HOME-12, R-HOME-13, R-HOME-14, R-HOME-21.

## Behavior
**Long press time**, **touch distance**, **going home** and **going back** mean what they mean in [FRD-01](FRD-01-pages-and-dock.md). An app is **placed** when it is on a home page, in the dock or in a folder. The **last page** is the last visible home page. The **first empty place** is found from left to right, then top to bottom. An app is **away** when it is on the phone but cannot run now: it is being updated, archived, paused by the phone or by its work profile, or on storage that is missing. **Dimmed** means the same icon, partly transparent.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-04-1 | WHEN | WHEN the user rests a finger on an app, a folder or a widget for the long press time outside edit mode, the system shall open the menu of that item. |
| FR-HOME-04-2 | always | The system shall show in each menu the entries RULE-2 names, in that order. |
| FR-HOME-04-3 | WHEN | WHEN the user chooses an action of the app in its menu, the system shall open that action. |
| FR-HOME-04-4 | IF | IF the phone refuses to open the action THEN the system shall stay where it was and say which app cannot be opened. |
| FR-HOME-04-5 | WHEN | WHEN the user chooses "Edit Home Screen", the system shall close the menu and start edit mode on the open page. |
| FR-HOME-04-6 | WHEN | WHEN the finger that opened the menu on a home page, the widget page, the dock or a folder rests 1 second more, the system shall close the menu and start edit mode on the open page, and drag the item if that finger then moves beyond the touch distance. |
| FR-HOME-04-7 | WHEN | WHEN the finger that opened the menu moves beyond the touch distance, the system shall close the menu, start edit mode and drag the item (FRD-02). |
| FR-HOME-04-8 | WHEN | WHEN the user touches outside an open menu, the system shall close the menu and do nothing else. |
| FR-HOME-04-9 | WHEN | WHEN the user chooses "Rename" on a folder, the system shall open the folder with its name ready to change (FRD-03). |
| FR-HOME-04-10 | WHEN | WHEN the user chooses "Remove app" or taps the minus badge of an app, the system shall ask what to do, as RULE-4 says. |
| FR-HOME-04-11 | WHEN | WHEN the user chooses "Remove from Home Screen", the system shall take the app off its place and keep it in the App Library. |
| FR-HOME-04-12 | WHEN | WHEN the user chooses "Delete app", the system shall open the phone's own confirmation. |
| FR-HOME-04-13 | IF | IF the user cancels the question or the phone's confirmation THEN the system shall change nothing. |
| FR-HOME-04-14 | IF | IF the phone does not delete an app the user confirmed THEN the system shall keep the app in its place and say that it was not deleted. |
| FR-HOME-04-15 | WHEN | WHEN an app is gone, as RULE-8 says, the system shall remove its icon and its widgets from every home page, the dock and every folder. |
| FR-HOME-04-16 | WHILE | WHILE an app is away, the system shall keep its icon, dimmed, and its widgets in their places (archived ones as FRD-06 RULE-8 says). |
| FR-HOME-04-17 | WHEN | WHEN removing or deleting leaves a folder or a page empty, the system shall remove it as RULE-6 says. |
| FR-HOME-04-18 | WHEN | WHEN a new app is installed, the system shall place it as the decision table says. |
| FR-HOME-04-19 | always | The system shall offer a setting for new apps with two values, "Add to Home Screen", which is the first value, and "App Library only". |
| FR-HOME-04-20 | WHEN | WHEN the user chooses "Add to Home Screen" on an app in the App Library or in search, the system shall put it in the first empty place of the last page, or in place 1 of a new page after it when it is full. |
| FR-HOME-04-21 | WHEN | WHEN the user drags an app out of the App Library or of search to a home page, the system shall open the page RULE-12 names and put the app where the user drops it (FRD-02). |
| FR-HOME-04-22 | WHEN | WHEN the user chooses "Remove widget" or taps the minus badge of a widget, the system shall ask before removing it. |
| FR-HOME-04-23 | WHILE | WHILE the user drags an item, the system shall hold back the changes that come from the phone until the finger lifts, except for the case in RULE-14. |

| Text | English | Spanish |
|---|---|---|
| Menus | "Edit Home Screen", "Remove app", "Rename", "Remove widget" | "Editar pantalla de inicio", "Quitar app", "Cambiar nombre", "Quitar widget" |
| App question | "Remove Maps?" "Off the Home Screen, it stays in the App Library. Deleted, it loses its data too." | "¿Quitar Mapas?" "Fuera del inicio, sigue en la Biblioteca de apps. Eliminada, pierde también sus datos." |
| The same, when it cannot be deleted | "Remove Camera?" "It stays in the App Library. The phone does not allow deleting it." | "¿Quitar Cámara?" "Sigue en la Biblioteca de apps. El teléfono no permite eliminarla." |
| Choices | "Delete app", "Remove from Home Screen", "Cancel" | "Eliminar app", "Quitar del inicio", "Cancelar" |
| Widget question | "Remove this widget?" "The apps and their data stay on the phone" "Remove", "Cancel" | "¿Quitar este widget?" "Las apps y sus datos siguen en el teléfono" "Quitar", "Cancelar" |
| Failure | "Couldn't delete Maps" | "No se pudo eliminar Mapas" |
| App Library entry | "Add to Home Screen" | "Agregar al inicio" |
| Setting | "New apps": "Add to Home Screen", "App Library only" | "Apps nuevas": "Agregar al inicio", "Solo en la Biblioteca de apps" |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The menu opens at the long press time, with the finger still down, and stays open when the finger lifts. It never opens in edit mode, nor when the finger moved beyond the touch distance first. In the App Library and in search a finger that rests longer leaves the menu open. | FR-HOME-04-1, FR-HOME-04-5, FR-HOME-04-6, FR-HOME-04-7, FR-HOME-04-8 |
| RULE-2 | In the App Library and in search, an app's menu is that of R-LIBRARY-10, and with no entry to show none opens. Elsewhere it has its actions, then "Edit Home Screen", then "Remove app". A folder's has "Rename", then "Edit Home Screen". The menu of a widget or a widget stack has the entries of the menu table of FRD-06, in its order. | FR-HOME-04-2, FR-HOME-04-9 |
| RULE-3 | An app shows at most four actions: first the ones it always has, then the ones it changes while in use, each in the app's own order. An app that is away, one the user locked in the phone's settings (a tap on it asks for the phone's own unlock, by the phone), and every app while Vellum is not the phone's chosen home app, shows none. | FR-HOME-04-2, FR-HOME-04-3, FR-HOME-04-4 |
| RULE-4 | The question offers "Delete app", "Remove from Home Screen" and "Cancel"; without "Delete app" when the phone is known not to allow it, when the app came with the phone, updated or not, or when it is on its way, whose question is in FRD-11. Going home, going back or touching outside counts as "Cancel". | FR-HOME-04-10, FR-HOME-04-13 |
| RULE-5 | Taking an app off empties its place, and no other item on the page moves. In the dock and in a folder the items after it close the space. Only the icon goes: the app's widgets stay. | FR-HOME-04-11 |
| RULE-6 | A folder left with no app disappears; one left with a single app stays. A page left with no item disappears at once, or when edit mode ends if it is on, unless it is the only visible one; when all visible pages are empty, the first stays. If it was the open page, the page before it opens, or the next one when there is none before. | FR-HOME-04-17 |
| RULE-7 | Vellum asks the phone to delete and adds no second question of its own. The icon stays until the phone says the app is gone. Edit mode, and whatever was open behind the phone's confirmation, search and its text included, stay as they were (FRD-01 RULE-8). | FR-HOME-04-12, FR-HOME-04-13, FR-HOME-04-14 |
| RULE-8 | An app is gone when it was deleted from anywhere, its work profile was removed, the user turned it off in the phone's settings, or it no longer has anything to open. One that went and came back while Vellum was stopped is not gone: its icon keeps its place, and its widgets follow FRD-06 RULE-8. Icons and widgets go within 1 second, or at the next start if Vellum was stopped. A personal app and its work copy are two apps. An open menu or question of an item that is gone closes. | FR-HOME-04-15 |
| RULE-9 | An app that is away, or that changes its icon or name, keeps its place, however long it takes and across restarts. A tap on it does what R-LIBRARY-14 says for the App Library. | FR-HOME-04-16 |
| RULE-10 | An app is new when, as far as Vellum has seen, the phone did not have it before: installed, installed again after being deleted, or turned on again. Several at once are placed in the order the phone announced them (FRD-11), or installed them when it announced none, and alphabetically when that is the same. | FR-HOME-04-18, FR-HOME-04-19 |
| RULE-11 | A new app never goes to the dock, to a folder or to a hidden page, and never changes the page that is open. The setting acts only on apps whose install starts after it changes; one whose install is not announced, or that is turned on again, follows the value at the moment it appears. | FR-HOME-04-18, FR-HOME-04-19 |
| RULE-12 | An app is placed at most once. A private app cannot be dragged out of the App Library. The App Library offers "Add to Home Screen" only for an app that is not private (R-LIBRARY-29), not in the dock nor on a visible page, folders included. Putting back an app of a hidden page moves it. From search the same entry is offered, and search stays open after it. An app in hand in the App Library or in search opens the last visible page, with edit mode on and search closed; if it was placed, the dock and folders included, the drop moves it from there. | FR-HOME-04-20, FR-HOME-04-21 |
| RULE-13 | Removing a widget asks first, and never deletes its app or that app's icon. | FR-HOME-04-22 |
| RULE-14 | A drag is not disturbed: new apps are placed and deleted ones disappear when the finger lifts. Only when nothing is left of the dragged item, because its app, or every app in it, is gone, the drag ends and the item disappears at once. | FR-HOME-04-23 |

In the examples the long press time is 500 milliseconds, every page is visible, no app but the ones named matters, and the phone's language is English, unless stated.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | Maps is on page 2 | The user rests a finger on Maps for 500 milliseconds and lifts it | The menu of Maps is open and stays open |
| EX-2 | RULE-1 | negative | Maps is on page 2 | The user rests a finger on Maps for 499 milliseconds and lifts it | No menu opens; Maps opens, as in FRD-01 RULE-4 |
| EX-3 | RULE-1 | negative | Edit mode is on | The user rests a finger on Maps for 500 milliseconds and lifts it | No menu opens and edit mode stays on |
| EX-4 | RULE-1 | boundary | The menu of Maps opened under the finger | The finger stays down 1 second more without moving, and then moves by 100 | The menu closes and edit mode is on, on the same page; then Maps follows the finger |
| EX-5 | RULE-1 | boundary | The menu of Maps opened under the finger | The finger moves beyond the touch distance | The menu closes, edit mode is on and Maps follows the finger |
| EX-6 | RULE-1 | negative | The menu of Maps is open | The user taps Mail, outside the menu | The menu closes, and Mail does not open |
| EX-7 | RULE-1 | positive | The menu of Maps is open on page 2 | The user taps "Edit Home Screen" | The menu closes and edit mode is on, on page 2 |
| EX-8 | RULE-2 | positive | Notes offers one action, "New note" | The user opens the menu of Notes | It shows "New note", "Edit Home Screen", "Remove app"; in Spanish the last two are "Editar pantalla de inicio" and "Quitar app" |
| EX-9 | RULE-2 | positive | The folder Work is on page 1 | The user opens its menu and taps "Rename" | The menu showed only "Rename" and "Edit Home Screen"; the folder opens with the name Work ready to change |
| EX-10 | RULE-2 | negative | The Clock widget is on page 1 | The user opens its menu | It shows "Small", "Medium", "Edit Home Screen" and "Remove widget", in that order, and not "Remove app" |
| EX-11 | RULE-3 | boundary | Mail always has the actions A, B and C, and now adds D and E | The user opens the menu of Mail | It shows A, B, C, D, "Edit Home Screen", "Remove app" |
| EX-12 | RULE-3 | positive | The menu of Notes shows "New note" | The user taps "New note" | Notes opens on a new note |
| EX-13 | RULE-3 | negative | Work Mail offers 2 actions and the work profile is paused; Bank offers 2 and is locked in the phone's settings | The user opens the menu of each | Both show only "Edit Home Screen" and "Remove app" |
| EX-14 | RULE-3 | negative | The menu of Maps shows "Go home", and the phone refuses to open it | The user taps "Go home" | The same page stays open and shows "Can't open Maps"; in Spanish, "No se puede abrir Mapas" |
| EX-15 | RULE-4 | positive | Maps can be deleted; edit mode is on | The user taps the minus badge of Maps | "Remove Maps?" offers "Delete app", "Remove from Home Screen" and "Cancel" |
| EX-16 | RULE-4 | negative | Camera came with the phone, which does not allow deleting it | The user chooses "Remove app" on Camera | "Remove Camera?" offers only "Remove from Home Screen" and "Cancel" |
| EX-17 | RULE-4 | boundary | "Remove Maps?" is open over edit mode, on page 2 | The user goes back | The question closes, Maps is in its place, and edit mode and page 2 stay |
| EX-18 | RULE-4 | negative | "Remove Maps?" is open | The phone reports that Maps was deleted elsewhere | The question closes and Maps disappears |
| EX-19 | RULE-5 | positive | Page 2 has Mail, Maps and Notes in places 1, 2 and 3 | The user removes Maps from the Home Screen | Mail is in place 1, place 2 is empty, Notes is in place 3, and Maps is in the App Library |
| EX-20 | RULE-5 | boundary | The dock holds Phone, Messages, Browser, Camera | The user removes Messages from the Home Screen | The dock holds Phone, Browser, Camera with no empty place between them |
| EX-21 | RULE-5 | boundary | The open folder Work has Mail, Chat and Notes | The user removes Mail from the Home Screen | The folder stays open with Chat first and Notes second |
| EX-22 | RULE-5 | negative | The Weather app and a Weather widget are on page 1 | The user removes the Weather app from the Home Screen | The icon is gone and the widget stays in its place |
| EX-23 | RULE-6 | positive | The folder Work has only Mail; its page has other apps | The user removes Mail from the Home Screen | The folder is gone and its place is empty |
| EX-24 | RULE-6 | negative | The folder Work has Mail and Chat | The user removes Mail from the Home Screen | The folder Work stays, with Chat in it |
| EX-25 | RULE-6 | positive | Page 3 of 3 is open, has only Maps, and edit mode is off | The user removes Maps from the Home Screen | There are 2 pages and page 2 is open |
| EX-26 | RULE-6 | boundary | Page 3 of 3 is open, has only Maps, and edit mode is on | The user removes Maps from the Home Screen, then ends edit mode | Page 3 stays, empty, until edit mode ends; then there are 2 pages and page 2 is open |
| EX-27 | RULE-6 | boundary | Page 1 of 3 is open and has only Maps; edit mode is off | The user removes Maps from the Home Screen | There are 2 pages, and the old page 2 is open as page 1 |
| EX-28 | RULE-6 | negative | Page 1 is the only visible page and has only Maps; another page is hidden | The user removes Maps from the Home Screen | Page 1 stays, empty and open, and the other page stays hidden |
| EX-29 | RULE-7 | positive | Maps is in place 5 of page 2; edit mode is on | The user chooses "Delete app" and confirms on the phone's screen | Vellum asks nothing more; Maps is gone from the home pages and the App Library, place 5 is empty and edit mode is on |
| EX-30 | RULE-7 | negative | Maps is in place 5 of page 2 | The user chooses "Delete app" and cancels on the phone's screen | Maps is in place 5, not dimmed, and no message appears |
| EX-31 | RULE-7 | negative | The company that manages the phone blocks deleting Maps, and Vellum could not know | The user chooses "Delete app" and the phone refuses | Maps stays in its place and "Couldn't delete Maps" appears; in Spanish, "No se pudo eliminar Mapas" |
| EX-32 | RULE-8 | positive | Weather is in the dock and has a widget on page 1 and another on page 2, in a widget stack with Clock | The user deletes Weather from the phone's settings | Within 1 second the icon and both widgets are gone, Clock stays where the stack was, and nothing on the pages moved |
| EX-33 | RULE-8 | boundary | Maps is in place 5 of page 2 and Vellum is stopped | Maps is deleted, then Vellum starts | Place 5 of page 2 is empty and no message appears |
| EX-34 | RULE-8 | negative | Personal Mail and work Mail are on page 1 | The user deletes work Mail | Work Mail is gone and personal Mail stays in its place |
| EX-35 | RULE-8 | positive | The work profile has 5 apps, all on page 3, with 2 personal ones | The work profile is removed from the phone | The 5 work apps are gone, and the 2 personal ones stay in their places |
| EX-36 | RULE-8 | boundary | Browser came with the phone and is in the dock | The user turns Browser off in the phone's settings | Browser is gone from the dock |
| EX-37 | RULE-9 | positive | Maps is in place 5 of page 2 | Maps is updated, and for 20 seconds the phone cannot open it | Maps is dimmed in place 5 for those 20 seconds, then normal in place 5 |
| EX-38 | RULE-9 | boundary | Maps is in the folder Travel and is being updated | Vellum restarts before the update ends | Maps is dimmed in the folder Travel, and normal there when the update ends |
| EX-39 | RULE-9 | positive | Maps is in place 5 of page 2 | The phone archives Maps, and 30 days later the user taps it and the phone restores it | Maps is dimmed in place 5 while archived, and normal in place 5 once restored |
| EX-40 | RULE-9 | positive | Work Mail is in the dock | The work profile is paused, then turned on | Work Mail is dimmed in the dock while paused, then normal in the same place |
| EX-41 | RULE-9 | boundary | Notes is in place 7 of page 1 and changes its own icon | The phone reports the new icon | Notes is in place 7 with the new icon, and appears once |
| EX-42 | RULE-9 | negative | Maps is being updated in place 5 of page 2 | The update fails and the phone reports that Maps is no longer installed | Maps is gone and place 5 is empty |
| EX-43 | RULE-10 | positive | Page 3 is the last page and is empty from place 4 on; Vellum is stopped | Zoom, a keyboard with nothing to open, and Bank are installed in that order, and Vellum starts | Zoom is in place 4 and Bank in place 5 of page 3; the keyboard is on no home page |
| EX-44 | RULE-10 | boundary | Maps was in place 5 of page 1 and was deleted; page 3 is the last page, with place 4 its first empty one | The user installs Maps again | Maps is in place 4 of page 3, and place 5 of page 1 stays empty |
| EX-45 | RULE-10 | negative | The user removed Maps from the Home Screen | Maps is updated, and Vellum restarts | Maps is on no home page and stays in the App Library |
| EX-46 | RULE-11 | positive | The last page has apps in places 1, 2, 4 and 5; page 1 is open; the dock holds 3 apps | The user installs Taxi | Taxi is in place 3 of the last page, the dock holds 3 apps and page 1 stays open |
| EX-47 | RULE-11 | boundary | Pages 1 and 2 are visible, and a third one is hidden with 5 apps; page 2 is full | The user installs Taxi | There are 3 visible pages, with Taxi in place 1 of page 3; the hidden page still has its 5 apps |
| EX-48 | RULE-11 | negative | The setting is "App Library only" and Taxi was installed under it | The user changes the setting to "Add to Home Screen", then installs Bank | Bank is on the last page and Taxi stays only in the App Library |
| EX-49 | RULE-12 | positive | Maps is only in the App Library; place 3 is the first empty one on the last page | The user chooses "Add to Home Screen" on Maps | Maps is in place 3 of the last page, and the App Library stays open |
| EX-50 | RULE-12 | boundary | Maps is only in the App Library and the last page, page 2, is full | The user chooses "Add to Home Screen" on Maps | Page 3 exists with Maps in place 1 |
| EX-51 | RULE-12 | negative | Maps is in a folder on page 1 | The user opens the menu of Maps in the App Library | "Add to Home Screen" is not in the menu |
| EX-52 | RULE-12 | boundary | Maps is in place 2 of a hidden page that has other apps | The user chooses "Add to Home Screen" on Maps | Maps is on the last page, and place 2 of the hidden page is empty |
| EX-53 | RULE-12 | positive | Maps is in the dock, page 3 is the last visible page and its place 9 is empty | The user drags Maps out of the App Library and drops it on place 9 of the page that opens | Page 3 opened with edit mode on; Maps is in its place 9, no longer in the dock, and still in the App Library |
| EX-54 | RULE-13 | positive | The Clock widget and the Clock app are on page 1 | The user chooses "Remove widget" and then "Remove" | The widget is gone, its places are empty and the Clock app stays |
| EX-55 | RULE-13 | negative | "Remove this widget?" is open over the Clock widget | The user taps "Cancel" | The widget stays in its place |
| EX-56 | RULE-14 | positive | The user lifted Mail from page 1 and drags it over page 3, the last one, whose first empty place is 4 | Taxi is installed, and then the user drops Mail in place 4 | Nothing moves during the drag; then Mail is in place 4 and Taxi in place 5 |
| EX-57 | RULE-14 | boundary | The user is dragging Maps | Maps is deleted from the phone | The drag ends, Maps is gone and no other item moved |

## Decision table
What the home pages do when the phone reports a change in an app that can be opened. The first row that matches wins, top to bottom.

| ID | The phone reports | The app was placed | New apps go to | The last page has an empty place | Result |
|---|---|---|---|---|---|
| DT-1 | A change in the private space | any | any | any | Nothing changes on the home pages: the app is never shown there (FRD-01 RULE-7) |
| DT-2 | A new app | no | the App Library only, or the user took it off while it was on its way (FRD-11 RULE-5) | any | It is placed nowhere, and is in the App Library |
| DT-3 | A new app | no | the Home Screen | yes | It is in the first empty place of the last page |
| DT-4 | A new app | no | the Home Screen | no | It is in place 1 of a new page right after the last one |
| DT-5 | A change in an app that is still installed and not gone (RULE-8), or a new app placed while on its way (FRD-11) | yes | any | any | It keeps its place, dimmed while it is away |
| DT-6 | A change in an app that is still installed and not gone (RULE-8) | no | any | any | It stays only in the App Library |
| DT-7 | An app that is gone | yes | any | any | Its icon and widgets disappear, and the space they leave follows RULE-5 and RULE-6 |
| DT-8 | An app that is gone | no | any | any | Its widgets disappear and no icon changes |

## States
Where one app is, for the home pages.

```mermaid
stateDiagram-v2
  state "Not on the phone" as None
  state "Placed and away" as Away
  state "Only in the App Library" as Library
  None --> Placed: new app (ST-1)
  None --> Library: new app, by the setting (ST-2)
  Placed --> Library: remove from Home Screen (ST-3)
  Away --> Library: remove from Home Screen (ST-3)
  Library --> Placed: put back (ST-4)
  Placed --> Away: update, pause, archive (ST-5)
  Away --> Placed: it can run again (ST-5)
  Placed --> None: gone (ST-6)
  Away --> None: gone (ST-6)
  Library --> None: gone (ST-6)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | Not on the phone to placed | Yes, when new apps go to the Home Screen |
| ST-2 | Not on the phone to only in the App Library | Yes, when the setting says so |
| ST-3 | Placed, away or not, to only in the App Library | Yes, only by the user's choice |
| ST-4 | Only in the App Library to placed | Yes, by the menu entry or by dragging |
| ST-5 | Placed to away, and back | Yes, always in the same place |
| ST-6 | Any state to not on the phone | Yes, when the phone says the app is gone, never before |
| ST-7 | Only in the App Library to placed without the user | No: an update, a restore, a restart or the setting never does it |

## Invariants
- INV-41: an app that can be opened and is not in the private space is always in the App Library, placed or not.
- INV-42: an app is placed at most once, counting hidden pages; its work copy is another app.
- INV-43: installing, removing or deleting an app never moves another item to a different page.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 57 examples, 8 decision rows and 7 state rows pass in the automated run: 72 of 72. |
| QC-2 | Performance efficiency | The menu is on screen within 100 milliseconds of the long press time in 95 of 100 tries, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | Deleting works from Vellum, the phone's settings and the phone's app store: 3 of 3 routes leave no icon and no widget, checked on the Pixel 9 Pro XL. |
| QC-4 | Interaction capability | With a screen reader the user can open a menu, remove an app, delete it, put it back and remove a widget without dragging: 5 of 5 checked by hand. |
| QC-5 | Reliability | 100 updates of a placed app, 20 of them with Vellum restarted halfway, move or lose 0 icons. |
| QC-6 | Security | Vellum deletes 0 apps without the phone's own confirmation, tested in EX-29 and EX-30. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest and in both languages, 0 entries of a menu or a question are cut, checked on screenshots. |
| QC-9 | Safety | "Delete app" is the only choice that can lose the user's data, and it is never the one already selected when the question opens, checked by hand. |

## Cross-cutting
- CC-1 applies: the user grants no access for this; the phone confirms every deletion (QC-6).
- CC-2 n/a: this feature handles no notification content.
- CC-3 applies: QC-4 and QC-8; a dimmed app is read as its name and "not available now", in Spanish "no disponible ahora"; with animations removed, menus appear without movement.
- CC-4 applies: every text of the Behavior section exists in both languages.
- CC-5 applies: QC-2, and the page swipes of FRD-01 stay in budget while an app is placed or removed.
- CC-6 applies, pages read on 2026-12-21 through the [iOS behavior reference](../../research/ios-reference.md):
  - The menu, up to four actions, and edit mode when the finger rests too long: [Quick actions](https://support.apple.com/guide/iphone/perform-quick-actions-iphcc8f419db/ios) and [its guideline](https://developer.apple.com/design/human-interface-guidelines/home-screen-quick-actions).
  - The question, the second confirmation before deleting, and apps that cannot be deleted: [Remove or delete apps](https://support.apple.com/guide/iphone/remove-or-delete-apps-iph248b543ca/ios). Renaming from a folder's menu, and an empty folder going away: [Folders](https://support.apple.com/guide/iphone/organize-your-apps-in-folders-iph822ece7dd/ios). Asking before removing a widget: [Widgets](https://support.apple.com/en-us/118610).
  - The setting for new apps, and dragging an app out of the App Library: [App Library](https://support.apple.com/guide/iphone/find-and-use-your-apps-in-app-library-iph87abad19a/ios) and [Organize the Home Screen](https://support.apple.com/en-us/108324).
  - Not verified on an iPhone: the order of the entries and of the actions, the 1 second of FR-HOME-04-6, dragging straight from the menu, the first empty place for a new app, the empty place left by a removed one, a folder that keeps a single app, when an empty page goes away, dimming during an update, the entry "Add to Home Screen" in the App Library, and which page opens when an app is dragged out of it.
  - Difference: the second confirmation is the phone's own, because Android asks by itself. Archived, paused, turned off and work apps are Android's; RULE-8 and RULE-9 settle them.
  - Difference: Apple says that with hidden pages a new app may go only to the App Library. Here R-HOME-11 decides: it goes to the last visible page. Also, an iPhone can hold the same app in several places (not verified); here it has one; copies are left for later (D-36).
  - Not covered by the PRD, so absent here: turning an icon into a widget from its menu (D-36), sharing or locking an app from its menu ([backlog](../../BACKLOG.md) B-8 and B-9), and hiding an app (a non-goal). The options of a widget belong to FRD-06.

## Information
For each app: which app it is, its name, personal or work, whether it is away, whether the phone allows deleting it, its actions, and when it was installed. For the arrangement: the places of FRD-01, plus the apps already known, so that an app the user took off is never taken for a new one. The setting for new apps.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given Maps is on page 2, when The user rests a finger on Maps for 500 milliseconds and lifts it, then The menu of Maps is open and stays open.
- **AC-2** (EX-2): Given Maps is on page 2, when The user rests a finger on Maps for 499 milliseconds and lifts it, then No menu opens; Maps opens, as in FRD-01 RULE-4.
- **AC-3** (EX-3): Given Edit mode is on, when The user rests a finger on Maps for 500 milliseconds and lifts it, then No menu opens and edit mode stays on.
- **AC-4** (EX-4): Given The menu of Maps opened under the finger, when The finger stays down 1 second more without moving, and then moves by 100, then The menu closes and edit mode is on, on the same page; then Maps follows the finger.
- **AC-5** (EX-5): Given The menu of Maps opened under the finger, when The finger moves beyond the touch distance, then The menu closes, edit mode is on and Maps follows the finger.
- **AC-6** (EX-6): Given The menu of Maps is open, when The user taps Mail, outside the menu, then The menu closes, and Mail does not open.
- **AC-7** (EX-7): Given The menu of Maps is open on page 2, when The user taps "Edit Home Screen", then The menu closes and edit mode is on, on page 2.
- **AC-8** (EX-8): Given Notes offers one action, "New note", when The user opens the menu of Notes, then It shows "New note", "Edit Home Screen", "Remove app"; in Spanish the last two are "Editar pantalla de inicio" and "Quitar app".
- **AC-9** (EX-9): Given The folder Work is on page 1, when The user opens its menu and taps "Rename", then The menu showed only "Rename" and "Edit Home Screen"; the folder opens with the name Work ready to change.
- **AC-10** (EX-10): Given The Clock widget is on page 1, when The user opens its menu, then It shows "Small", "Medium", "Edit Home Screen" and "Remove widget", in that order, and not "Remove app".
- **AC-11** (EX-11): Given Mail always has the actions A, B and C, and now adds D and E, when The user opens the menu of Mail, then It shows A, B, C, D, "Edit Home Screen", "Remove app".
- **AC-12** (EX-12): Given The menu of Notes shows "New note", when The user taps "New note", then Notes opens on a new note.
- **AC-13** (EX-13): Given Work Mail offers 2 actions and the work profile is paused; Bank offers 2 and is locked in the phone's settings, when The user opens the menu of each, then Both show only "Edit Home Screen" and "Remove app".
- **AC-14** (EX-14): Given The menu of Maps shows "Go home", and the phone refuses to open it, when The user taps "Go home", then The same page stays open and shows "Can't open Maps"; in Spanish, "No se puede abrir Mapas".
- **AC-15** (EX-15): Given Maps can be deleted; edit mode is on, when The user taps the minus badge of Maps, then "Remove Maps?" offers "Delete app", "Remove from Home Screen" and "Cancel".
- **AC-16** (EX-16): Given Camera came with the phone, which does not allow deleting it, when The user chooses "Remove app" on Camera, then "Remove Camera?" offers only "Remove from Home Screen" and "Cancel".
- **AC-17** (EX-17): Given "Remove Maps?" is open over edit mode, on page 2, when The user goes back, then The question closes, Maps is in its place, and edit mode and page 2 stay.
- **AC-18** (EX-18): Given "Remove Maps?" is open, when The phone reports that Maps was deleted elsewhere, then The question closes and Maps disappears.
- **AC-19** (EX-19): Given Page 2 has Mail, Maps and Notes in places 1, 2 and 3, when The user removes Maps from the Home Screen, then Mail is in place 1, place 2 is empty, Notes is in place 3, and Maps is in the App Library.
- **AC-20** (EX-20): Given The dock holds Phone, Messages, Browser, Camera, when The user removes Messages from the Home Screen, then The dock holds Phone, Browser, Camera with no empty place between them.
- **AC-21** (EX-21): Given The open folder Work has Mail, Chat and Notes, when The user removes Mail from the Home Screen, then The folder stays open with Chat first and Notes second.
- **AC-22** (EX-22): Given The Weather app and a Weather widget are on page 1, when The user removes the Weather app from the Home Screen, then The icon is gone and the widget stays in its place.
- **AC-23** (EX-23): Given The folder Work has only Mail; its page has other apps, when The user removes Mail from the Home Screen, then The folder is gone and its place is empty.
- **AC-24** (EX-24): Given The folder Work has Mail and Chat, when The user removes Mail from the Home Screen, then The folder Work stays, with Chat in it.
- **AC-25** (EX-25): Given Page 3 of 3 is open, has only Maps, and edit mode is off, when The user removes Maps from the Home Screen, then There are 2 pages and page 2 is open.
- **AC-26** (EX-26): Given Page 3 of 3 is open, has only Maps, and edit mode is on, when The user removes Maps from the Home Screen, then ends edit mode, then Page 3 stays, empty, until edit mode ends; then there are 2 pages and page 2 is open.
- **AC-27** (EX-27): Given Page 1 of 3 is open and has only Maps; edit mode is off, when The user removes Maps from the Home Screen, then There are 2 pages, and the old page 2 is open as page 1.
- **AC-28** (EX-28): Given Page 1 is the only visible page and has only Maps; another page is hidden, when The user removes Maps from the Home Screen, then Page 1 stays, empty and open, and the other page stays hidden.
- **AC-29** (EX-29): Given Maps is in place 5 of page 2; edit mode is on, when The user chooses "Delete app" and confirms on the phone's screen, then Vellum asks nothing more; Maps is gone from the home pages and the App Library, place 5 is empty and edit mode is on.
- **AC-30** (EX-30): Given Maps is in place 5 of page 2, when The user chooses "Delete app" and cancels on the phone's screen, then Maps is in place 5, not dimmed, and no message appears.
- **AC-31** (EX-31): Given The company that manages the phone blocks deleting Maps, and Vellum could not know, when The user chooses "Delete app" and the phone refuses, then Maps stays in its place and "Couldn't delete Maps" appears; in Spanish, "No se pudo eliminar Mapas".
- **AC-32** (EX-32): Given Weather is in the dock and has a widget on page 1 and another on page 2, in a widget stack with Clock, when The user deletes Weather from the phone's settings, then Within 1 second the icon and both widgets are gone, Clock stays where the stack was, and nothing on the pages moved.
- **AC-33** (EX-33): Given Maps is in place 5 of page 2 and Vellum is stopped, when Maps is deleted, then Vellum starts, then Place 5 of page 2 is empty and no message appears.
- **AC-34** (EX-34): Given Personal Mail and work Mail are on page 1, when The user deletes work Mail, then Work Mail is gone and personal Mail stays in its place.
- **AC-35** (EX-35): Given The work profile has 5 apps, all on page 3, with 2 personal ones, when The work profile is removed from the phone, then The 5 work apps are gone, and the 2 personal ones stay in their places.
- **AC-36** (EX-36): Given Browser came with the phone and is in the dock, when The user turns Browser off in the phone's settings, then Browser is gone from the dock.
- **AC-37** (EX-37): Given Maps is in place 5 of page 2, when Maps is updated, and for 20 seconds the phone cannot open it, then Maps is dimmed in place 5 for those 20 seconds, then normal in place 5.
- **AC-38** (EX-38): Given Maps is in the folder Travel and is being updated, when Vellum restarts before the update ends, then Maps is dimmed in the folder Travel, and normal there when the update ends.
- **AC-39** (EX-39): Given Maps is in place 5 of page 2, when The phone archives Maps, and 30 days later the user taps it and the phone restores it, then Maps is dimmed in place 5 while archived, and normal in place 5 once restored.
- **AC-40** (EX-40): Given Work Mail is in the dock, when The work profile is paused, then turned on, then Work Mail is dimmed in the dock while paused, then normal in the same place.
- **AC-41** (EX-41): Given Notes is in place 7 of page 1 and changes its own icon, when The phone reports the new icon, then Notes is in place 7 with the new icon, and appears once.
- **AC-42** (EX-42): Given Maps is being updated in place 5 of page 2, when The update fails and the phone reports that Maps is no longer installed, then Maps is gone and place 5 is empty.
- **AC-43** (EX-43): Given Page 3 is the last page and is empty from place 4 on; Vellum is stopped, when Zoom, a keyboard with nothing to open, and Bank are installed in that order, and Vellum starts, then Zoom is in place 4 and Bank in place 5 of page 3; the keyboard is on no home page.
- **AC-44** (EX-44): Given Maps was in place 5 of page 1 and was deleted; page 3 is the last page, with place 4 its first empty one, when The user installs Maps again, then Maps is in place 4 of page 3, and place 5 of page 1 stays empty.
- **AC-45** (EX-45): Given The user removed Maps from the Home Screen, when Maps is updated, and Vellum restarts, then Maps is on no home page and stays in the App Library.
- **AC-46** (EX-46): Given The last page has apps in places 1, 2, 4 and 5; page 1 is open; the dock holds 3 apps, when The user installs Taxi, then Taxi is in place 3 of the last page, the dock holds 3 apps and page 1 stays open.
- **AC-47** (EX-47): Given Pages 1 and 2 are visible, and a third one is hidden with 5 apps; page 2 is full, when The user installs Taxi, then There are 3 visible pages, with Taxi in place 1 of page 3; the hidden page still has its 5 apps.
- **AC-48** (EX-48): Given The setting is "App Library only" and Taxi was installed under it, when The user changes the setting to "Add to Home Screen", then installs Bank, then Bank is on the last page and Taxi stays only in the App Library.
- **AC-49** (EX-49): Given Maps is only in the App Library; place 3 is the first empty one on the last page, when The user chooses "Add to Home Screen" on Maps, then Maps is in place 3 of the last page, and the App Library stays open.
- **AC-50** (EX-50): Given Maps is only in the App Library and the last page, page 2, is full, when The user chooses "Add to Home Screen" on Maps, then Page 3 exists with Maps in place 1.
- **AC-51** (EX-51): Given Maps is in a folder on page 1, when The user opens the menu of Maps in the App Library, then "Add to Home Screen" is not in the menu.
- **AC-52** (EX-52): Given Maps is in place 2 of a hidden page that has other apps, when The user chooses "Add to Home Screen" on Maps, then Maps is on the last page, and place 2 of the hidden page is empty.
- **AC-53** (EX-53): Given Maps is in the dock, page 3 is the last visible page and its place 9 is empty, when The user drags Maps out of the App Library and drops it on place 9 of the page that opens, then Page 3 opened with edit mode on; Maps is in its place 9, no longer in the dock, and still in the App Library.
- **AC-54** (EX-54): Given The Clock widget and the Clock app are on page 1, when The user chooses "Remove widget" and then "Remove", then The widget is gone, its places are empty and the Clock app stays.
- **AC-55** (EX-55): Given "Remove this widget?" is open over the Clock widget, when The user taps "Cancel", then The widget stays in its place.
- **AC-56** (EX-56): Given The user lifted Mail from page 1 and drags it over page 3, the last one, whose first empty place is 4, when Taxi is installed, and then the user drops Mail in place 4, then Nothing moves during the drag; then Mail is in place 4 and Taxi in place 5.
- **AC-57** (EX-57): Given The user is dragging Maps, when Maps is deleted from the phone, then The drag ends, Maps is gone and no other item moved.
- **AC-58** (DT-1): Given the phone reports: A change in the private space, the app was placed: any, new apps go to: any, the last page has an empty place: any, then Nothing changes on the home pages: the app is never shown there (FRD-01 RULE-7).
- **AC-59** (DT-2): Given the phone reports: A new app, the app was placed: no, new apps go to: the App Library only, or the user took it off while it was on its way (FRD-11 RULE-5), the last page has an empty place: any, then It is placed nowhere, and is in the App Library.
- **AC-60** (DT-3): Given the phone reports: A new app, the app was placed: no, new apps go to: the Home Screen, the last page has an empty place: yes, then It is in the first empty place of the last page.
- **AC-61** (DT-4): Given the phone reports: A new app, the app was placed: no, new apps go to: the Home Screen, the last page has an empty place: no, then It is in place 1 of a new page right after the last one.
- **AC-62** (DT-5): Given the phone reports: A change in an app that is still installed and not gone (RULE-8), or a new app placed while on its way (FRD-11), the app was placed: yes, new apps go to: any, the last page has an empty place: any, then It keeps its place, dimmed while it is away.
- **AC-63** (DT-6): Given the phone reports: A change in an app that is still installed and not gone (RULE-8), the app was placed: no, new apps go to: any, the last page has an empty place: any, then It stays only in the App Library.
- **AC-64** (DT-7): Given the phone reports: An app that is gone, the app was placed: yes, new apps go to: any, the last page has an empty place: any, then Its icon and widgets disappear, and the space they leave follows RULE-5 and RULE-6.
- **AC-65** (DT-8): Given the phone reports: An app that is gone, the app was placed: no, new apps go to: any, the last page has an empty place: any, then Its widgets disappear and no icon changes.
- **AC-66** (ST-1): Given the transition Not on the phone to placed, then allowed: Yes, when new apps go to the Home Screen.
- **AC-67** (ST-2): Given the transition Not on the phone to only in the App Library, then allowed: Yes, when the setting says so.
- **AC-68** (ST-3): Given the transition Placed, away or not, to only in the App Library, then allowed: Yes, only by the user's choice.
- **AC-69** (ST-4): Given the transition Only in the App Library to placed, then allowed: Yes, by the menu entry or by dragging.
- **AC-70** (ST-5): Given the transition Placed to away, and back, then allowed: Yes, always in the same place.
- **AC-71** (ST-6): Given the transition Any state to not on the phone, then allowed: Yes, when the phone says the app is gone, never before.
- **AC-72** (ST-7): Given the transition Only in the App Library to placed without the user, then allowed: No: an update, a restore, a restart or the setting never does it.
