# FRD-01: Home pages and dock

Status: Draft

## Summary

The user swipes between home pages, opens apps with a tap and keeps up to four items in a dock that every home page shows. On first start every app is placed: the usual four in the dock, the rest in alphabetical order, 24 per page. Going home closes whatever is open and otherwise leads to the first page. Everything stays where it was after a restart.

Last change: 2026-12-24, what a screen reader offers in edit mode, and apps opened from search

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-1, R-HOME-2, R-HOME-3, R-HOME-4, R-HOME-5, R-HOME-6.

## Behavior
Words used below. **Going home** and **going back** are the phone's own gestures or buttons. **Long press time** is how long a finger rests before the phone counts it as a long press. **Touch distance** is how far a finger moves before the phone counts it as a drag and not a tap. The **top left zone** is the left half of the page, from the lower edge of the status bar down to 15% of the full page height below it (L-6); the **top right zone** is the right half, just as high. **Quick settings** are the phone's own panel of controls.

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-01-1 | WHEN | WHEN Vellum starts with no kept arrangement, the system shall place every app that can be opened in the dock or on a home page, in the order of RULE-1. |
| FR-HOME-01-2 | WHILE | WHILE the user drags sideways, the system shall move the pages with the finger. |
| FR-HOME-01-3 | WHEN | WHEN the user ends a sideways drag, the system shall settle on the page RULE-2 names. |
| FR-HOME-01-4 | WHEN | WHEN the user touches the pages while they are still moving, the system shall stop them under the finger and follow it. |
| FR-HOME-01-5 | WHEN | WHEN the user goes past the last home page, the system shall show the App Library. |
| FR-HOME-01-6 | WHEN | WHEN the user goes past the first home page, the system shall show the widget page (FRD-13). |
| FR-HOME-01-7 | always | The system shall show one mark per visible home page and one for the App Library, with the one of the open page highlighted, and hide the indicator on the App Library and the widget page. |
| FR-HOME-01-8 | WHEN | WHEN the user taps the left or right half of the page indicator outside edit mode, the system shall move one page that way. |
| FR-HOME-01-9 | always | The system shall show the same dock, with at most four apps or folders of any kind the user chooses, on every home page and not on the App Library. |
| FR-HOME-01-10 | WHEN | WHEN the user taps an app on a home page, in the dock or in an open folder outside edit mode, the system shall open that app. |
| FR-HOME-01-11 | IF | IF the phone refuses to open an app THEN the system shall stay where it was and say which app cannot be opened. |
| FR-HOME-01-12 | WHEN | WHEN the user goes home from any app, the system shall show what Vellum last showed, as RULE-8 says. |
| FR-HOME-01-13 | WHEN | WHEN the user goes home while Vellum is in front, the system shall act as RULE-5 says. |
| FR-HOME-01-14 | WHEN | WHEN the user swipes up or down on a home page, the system shall respond as the decision table says. |
| FR-HOME-01-15 | WHEN | WHEN an arrangement changes, the system shall keep it within 1 second, without the user saving it. |
| FR-HOME-01-16 | WHEN | WHEN the phone restarts or Vellum starts after a failure, the system shall show the first home page with the kept arrangement. |
| FR-HOME-01-17 | IF | IF the kept arrangement is damaged THEN the system shall use the last good one, or without one build the first arrangement again, and tell the user in both cases. |
| FR-HOME-01-18 | WHEN | WHEN the user goes back while Vellum is in front, the system shall close the topmost open thing in the order of RULE-5, or return from the App Library to the last home page. |
| FR-HOME-01-19 | IF | IF the user goes back on a home page with nothing open THEN the system shall do nothing. |
| FR-HOME-01-20 | always | The system shall show each app with the icon that app gives the phone, changing only its outline and size to the ones all icons share. |
| FR-HOME-01-21 | always | The system shall keep what it shows upright, however the phone is held. |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | The first arrangement puts four apps in the dock, in this order: the phone app and the messages app the user chose in the phone's settings, the chosen browser, and the camera app that came with the phone. An app that fills two of these roles appears once, and a missing one leaves no gap. All other apps follow on the home pages, 24 per page: first those that came with the phone, then those the user installed, each part in the alphabetical order of the phone's language; of two with the same name, the personal one goes first. | FR-HOME-01-1, FR-HOME-01-9 |
| RULE-2 | On release beyond the touch distance, at a speed of one page width per second or more, the next page in the finger's direction opens. Slower than that, the page that covers most of the screen opens; at exactly half, the one being dragged in. A fast release against the drag's own direction reopens the page where the drag began. A drag that starts with the pages still never ends more than one page away. When a drag interrupts a move, a fast release the same way opens the page after the one the move was heading to; a fast release the other way opens the page where the move began. | FR-HOME-01-2, FR-HOME-01-3, FR-HOME-01-4, FR-HOME-01-5, FR-HOME-01-6 |
| RULE-3 | The indicator counts only visible home pages, plus the App Library. The widget page has no mark, and no tap on the indicator opens it. | FR-HOME-01-7, FR-HOME-01-8 |
| RULE-4 | A tap opens the app only when the finger moved less than the touch distance, left before the long press time, the pages were still when it began, and edit mode is off. | FR-HOME-01-4, FR-HOME-01-10, FR-HOME-01-11 |
| RULE-5 | Going home or back closes only the topmost open thing: a menu, a list, a question, the settings (FRD-08) or the wallpaper preview (FRD-07), then search, the notification center, or the A to Z list or open category of the App Library (R-LIBRARY-24), then the page overview (FRD-02), then a folder, then edit mode. With nothing open, going home leads to the first home page; going back leads from the App Library to the last home page and from the widget page (FRD-13) to the first, and on a home page does nothing. | FR-HOME-01-13, FR-HOME-01-18, FR-HOME-01-19 |
| RULE-6 | A restart changes nothing the user arranged. | FR-HOME-01-15, FR-HOME-01-16, FR-HOME-01-17 |
| RULE-7 | Apps of a work profile count as apps of their own. Apps in the phone's private space never appear on home pages. | FR-HOME-01-1 |
| RULE-8 | Going home from an app shows what Vellum last showed, wherever that app was opened: the home page, the open folder, the widget page or the App Library. Whenever Vellum stops being in front, everything open over the page closes: search, the notification center, the A to Z list and an open category (R-LIBRARY-6), the settings, menus, lists, questions, the wallpaper preview, the page overview and edit mode. Only an open folder stays. The system shade does not count as leaving, nor does a question, confirmation, unlock or screen of the phone or of another app that Vellum asked for and that returns to it, unless the user goes home from it (FRD-02 RULE-2, FRD-08 RULE-5). An app the user opens is not such a screen, nor is a contact, an event or the web search. Going back out of an app does the same. If the phone stopped Vellum meanwhile to free memory, the same home page, widget page or App Library shows, from its top; an open folder does not come back. | FR-HOME-01-12 |
| RULE-9 | When the phone uses gestures, a swipe inward from a side edge is going back, never a drag of the pages. | FR-HOME-01-2, FR-HOME-01-18 |
| RULE-10 | A point is in the top left zone when it is left of half the page width and at most 15% of the full page height below the status bar; in the top right zone when it is at half or right of it, at most as low. Vellum only opens the quick settings: what they show and do is the phone's. | FR-HOME-01-14 |
| RULE-11 | Vellum never replaces, redraws or recolors an app's icon. An app that cannot run now shows the same icon, partly transparent (FRD-04). When the app changes its icon, Vellum shows the new one. | FR-HOME-01-20 |
| RULE-12 | With a folder open, a swipe up or down, and a sideways swipe that starts outside the folder, do nothing. The phone's own gestures still work. | FR-HOME-01-2, FR-HOME-01-14 |
| RULE-13 | Turning the phone sideways changes nothing in Vellum: pages, dock and places stay as they are. | FR-HOME-01-21 |

In the examples the page is 400 wide and 800 high, and a speed is in the same units per second.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | 64 apps can be opened, among them the chosen phone, messages and browser apps and the phone's camera app | Vellum starts for the first time | The dock holds Phone, Messages, Browser, Camera in that order; page 1 has 24 apps, page 2 has 24 and page 3 has 12 |
| EX-2 | RULE-1 | boundary | The phone has no app chosen for messages; 28 apps can be opened | Vellum starts for the first time | The dock holds Phone, Browser, Camera and no empty place between them; page 1 has 24 apps and page 2 has 1 |
| EX-3 | RULE-1 | boundary | The phone's language is Spanish; Zoom came with the phone; the user installed Banco and Ábaco | Vellum starts for the first time | The order is Zoom, Ábaco, Banco |
| EX-4 | RULE-1 | negative | An installed keyboard has nothing to open | Vellum starts for the first time | The keyboard is on no home page and not in the dock |
| EX-5 | RULE-2 | positive | Page 1 of 3 is open | The user drags left by 200 and releases at speed 0 | Page 2 is open |
| EX-6 | RULE-2 | boundary | Page 1 of 3 is open | The user drags left by 199 and releases at speed 0 | Page 1 is open |
| EX-7 | RULE-2 | positive | Page 1 of 3 is open | The user drags left by 40 and releases at speed 400 | Page 2 is open, not page 3 |
| EX-8 | RULE-2 | positive | Page 3 of 3 is open | The user drags left by 100 and releases at speed 800 | The App Library is open and the dock is hidden |
| EX-9 | RULE-2 | negative | Page 1 of 3 is open | The user drags right by 40 and releases at speed 399 | Page 1 is open, not the widget page |
| EX-10 | RULE-2 | boundary | The pages are moving from page 1 to page 2 and are halfway | The user touches, drags right by 250 and releases at speed 0 | The pages stop under the finger, follow it, and page 1 is open |
| EX-11 | RULE-3 | positive | 3 home pages are visible and page 2 is open | The user looks at the indicator | It shows 4 marks and the second one is highlighted |
| EX-12 | RULE-3 | boundary | 3 home pages exist, one of them is hidden, and page 1 is open | The user looks at the indicator | It shows 3 marks and the first one is highlighted |
| EX-13 | RULE-3 | positive | Page 2 of 3 is open | The user taps the right half of the indicator | Page 3 is open |
| EX-14 | RULE-3 | negative | Page 1 of 3 is open | The user taps the left half of the indicator | Page 1 stays open |
| EX-15 | RULE-4 | positive | Maps is on page 2 | The user taps Maps | Maps opens |
| EX-16 | RULE-4 | negative | Maps is on page 2 of 3 | The user touches Maps, drags left by 200 and releases at speed 0 | Maps does not open and page 3 is open |
| EX-17 | RULE-4 | negative | Edit mode is on | The user taps Maps | Maps does not open and edit mode stays on |
| EX-18 | RULE-4 | negative | The phone refuses to open Maps; the phone's language is English | The user taps Maps | The same page stays open and shows "Can't open Maps"; in Spanish, "No se puede abrir Mapas" |
| EX-19 | RULE-5 | positive | Page 3 is open and nothing else is | The user goes home | Page 1 is open |
| EX-20 | RULE-5 | boundary | Page 2 is open with a folder open on it | The user goes home | The folder closes and page 2 stays open |
| EX-21 | RULE-5 | boundary | Edit mode is on, on page 2 | The user goes home | Edit mode is off, page 2 stays open and every change is kept |
| EX-22 | RULE-8 | positive | The user opened Maps from page 2 | The user goes home from Maps | Page 2 is open |
| EX-23 | RULE-5 | positive | The App Library is open | The user goes home | Page 1 is open |
| EX-24 | RULE-5 | negative | Page 1 is open and nothing else is | The user goes home | Page 1 stays open and nothing changes |
| EX-25 | RULE-6 | positive | The user moved Maps to the last place of page 2 and page 2 is open | The phone restarts | Page 1 is open, and Maps is in the last place of page 2 |
| EX-26 | RULE-6 | boundary | The user drops Maps in a new place | The phone loses power 1 second later and starts again | Maps is in the new place |
| EX-27 | RULE-6 | negative | The kept arrangement is damaged and an earlier good one exists; the phone's language is English | Vellum starts | The earlier arrangement is shown with "Your latest changes could not be recovered"; in Spanish, "No se pudieron recuperar tus últimos cambios" |
| EX-28 | RULE-6 | boundary | The kept arrangement is damaged and there is no good one; the phone's language is English | Vellum starts | The first arrangement of RULE-1 is shown with "Your home pages could not be recovered"; in Spanish, "No se pudieron recuperar tus páginas de inicio" |
| EX-29 | RULE-7 | positive | Mail is installed both for personal use and in the work profile | Vellum starts for the first time | Two Mail apps are placed, the personal one first, and the work one is marked as work |
| EX-30 | RULE-7 | negative | Diary is in the phone's private space, locked or not | Vellum starts for the first time | Diary is on no home page and not in the dock |
| EX-31 | RULE-1 | boundary | One app is chosen for both phone and messages; 28 apps can be opened | Vellum starts for the first time | The dock holds that app once, then Browser and Camera; page 1 has 24 apps and page 2 has 1 |
| EX-32 | RULE-2 | boundary | Page 1 of 3 is open | The user drags left by 40 and releases at speed 399 | Page 1 is open |
| EX-33 | RULE-2 | boundary | Page 2 of 3 is open | The user drags left by 250, then releases moving right at speed 400 | Page 2 is open |
| EX-34 | RULE-2 | negative | The App Library is open | The user drags left by 300 and releases at speed 800 | The App Library stays open |
| EX-35 | RULE-3 | boundary | Page 3 of 3 is open | The user taps the right half of the indicator | The App Library is open and the indicator is hidden |
| EX-36 | RULE-4 | negative | Maps is on page 2, which is still | The user rests a finger on Maps until the long press time and lifts it | Maps does not open (its menu does, FRD-04) |
| EX-37 | RULE-4 | negative | The pages are 300 of 400 of the way from page 1 to page 2, and Maps is under the finger | The user touches Maps and lifts the finger at once | Maps does not open and page 2 is open |
| EX-38 | RULE-5 | boundary | Edit mode is on and a folder is open on page 2 | The user goes home | The folder closes, and edit mode and page 2 stay |
| EX-39 | RULE-5 | positive | A folder is open on page 2 | The user goes back | The folder closes and page 2 stays open |
| EX-40 | RULE-5 | positive | The App Library is open, with 3 home pages | The user goes back | Page 3 is open |
| EX-41 | RULE-5 | negative | Page 2 is open and nothing else is | The user goes back | Page 2 stays open and nothing changes |
| EX-42 | RULE-6 | positive | The dock holds 3 apps and a folder; page 1 has a folder named Work and a Clock widget; the user picked a wallpaper | The phone restarts | The dock, the folder with its name and apps, the widget and the wallpaper are the same and in the same places |
| EX-43 | RULE-8 | positive | The user opened Maps from the A to Z list of the App Library | The user goes home from Maps | The App Library is open and the list is closed |
| EX-44 | RULE-8 | boundary | The user opened Maps from a folder on page 2 | The user goes home from Maps | Page 2 is open with that folder open |
| EX-45 | RULE-8 | boundary | The user opened Maps from search, over page 2 | The user goes home from Maps | Page 2 is open and search is closed |
| EX-46 | RULE-8 | boundary | The user opened Maps from page 2, and the phone stopped Vellum meanwhile to free memory | The user goes home from Maps | Page 2 is open, not page 1 |
| EX-47 | RULE-9 | positive | Page 1 of 3 is open and the phone uses gestures | The user swipes left from outside the side edges by 200 and releases at speed 0 | Page 2 is open |
| EX-48 | RULE-9 | negative | Page 2 of 3 is open and the phone uses gestures | The user swipes inward from the right side edge | It counts as going back: page 2 stays open |
| EX-49 | RULE-10 | positive | Page 1 is open and edit mode is off | The user swipes down from 199 across and 120 below the status bar | The notification center opens |
| EX-50 | RULE-10 | negative | Page 1 is open and edit mode is off | The user swipes down from 200 across and 120 below the status bar | The phone's quick settings open, and the notification center does not |
| EX-51 | RULE-10 | negative | Page 1 is open and edit mode is off | The user swipes down from 199 across and 121 below the status bar, and another time from 200 across and 121 below | Search opens both times |
| EX-52 | RULE-11 | positive | Maps gives the phone a round icon and Notes a square one | The user looks at the home page | Both show their own picture and colors, with the same outline and size |
| EX-53 | RULE-11 | negative | The phone is set to recolor icons to match the wallpaper | The user looks at the home page | Maps keeps its own colors |
| EX-54 | RULE-2 | boundary | The pages are 300 of 400 of the way from page 1 to page 2 of 3 | The user touches, drags left by 40 and releases at speed 400 | Page 3 is open |
| EX-55 | RULE-8 | positive | Page 3 was open in Vellum when the user locked the phone | The user opens Chat from a notification on the lock screen, then goes home | Page 3 is open |
| EX-56 | RULE-12 | positive | Edit mode is off and a folder is open on page 2 | The user swipes down by 200 | The folder stays open and search does not open |
| EX-57 | RULE-12 | negative | A folder is open on page 2 of 3 | The user swipes left by 300 outside the folder | The folder and page 2 stay open |
| EX-58 | RULE-13 | positive | Page 2 is open | The user turns the phone sideways | Page 2 stays upright, with every item in its place |
| EX-59 | RULE-13 | negative | The user opened Video from page 2 and it plays sideways | The user goes home with the phone still sideways | Page 2 is open and upright |
| EX-60 | RULE-10 | boundary | A single Mail widget shows a list at its first message, below the top left zone | The user swipes down on the list by 200 | The list stays at its first message and search does not open |
| EX-61 | RULE-10 | negative | A single Mail widget with a list covers the top left zone | The user swipes down on it from 100 across and 100 below the status bar | The notification center opens and the list does not scroll |
| EX-62 | RULE-10 | negative | The phone does not let Vellum open the quick settings | The user swipes down from the top right zone | Page 1 stays open, search does not open, no message shows, and a swipe from the status bar still opens the system shade |

## Decision table
A swipe is vertical when it goes further up or down than sideways, beyond the touch distance. The first row that matches wins, top to bottom. Outside edit mode, a swipe up or down that starts on a widget stack, or on a part of a single widget that its app made to scroll, belongs to that widget (FRD-06, D-33), except down from either top zone and up from the bottom edge. With a folder open, RULE-12 applies to DT-4 to DT-7.

| ID | Edit mode | Starts in | Direction | Result |
|---|---|---|---|---|
| DT-1 | any | the status bar | down | The system shade opens; Vellum does nothing |
| DT-2 | any | the bottom edge, when the phone uses gestures | up | It is the phone's own gesture for going home: RULE-5 applies |
| DT-3 | on | anywhere else | up or down | Nothing; the widget page scrolls (FRD-13) |
| DT-4 | off | the top left zone | down | The notification center opens |
| DT-7 | off | the top right zone | down | The phone's quick settings open |
| DT-5 | off | anywhere else on the page or the dock | down | Search opens |
| DT-6 | off | anywhere else | up | Nothing |

## States
What the user sees in Vellum. Edit mode, menus and folders have their own FRDs.

```mermaid
stateDiagram-v2
  state "Home page" as Page
  state "App Library" as Library
  state "Search" as Search
  state "Notification center" as Center
  state "An app" as App
  [*] --> Page: start (ST-1)
  Page --> Library: past the last page (ST-2)
  Library --> Page: swipe, go back or go home (ST-3)
  Page --> Search: swipe down (ST-4)
  Page --> Center: swipe down, top left (ST-5)
  Search --> Page: go home or back (ST-6)
  Center --> Page: go home or back (ST-6)
  Page --> App: tap (ST-7)
  Library --> App: tap (ST-7)
  Search --> App: tap (ST-7)
  App --> Page: go home (ST-8)
  App --> Library: go home (ST-8)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | Start to home page 1 | Yes, on every start, except after the phone stopped Vellum to free memory (RULE-8) |
| ST-2 | Last home page to App Library | Yes, by one swipe |
| ST-3 | App Library to a home page | Yes: a swipe right or going back leads to the last home page, going home leads to page 1 |
| ST-4 | Home page to search | Yes, when the decision table says so |
| ST-5 | Home page to notification center | Yes, when the decision table says so |
| ST-6 | Search or notification center to the page below it | Yes, by going home or back, and search also by its close button or a swipe up: the page that was open stays open |
| ST-7 | Home page, widget page, App Library or search to an app | Yes, by a tap outside edit mode |
| ST-8 | App to what Vellum last showed | Yes, by going home, as RULE-8 says |
| ST-9 | Search to notification center, or back, without passing by a home page | No |

## Invariants
- INV-1: the dock never holds more than four items.
- INV-2: two items never share a place on a page.
- INV-3: a restart never loses or moves an item.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 62 examples, 7 decision rows and 9 state rows pass in the automated run: 78 of 78. |
| QC-2 | Performance efficiency | 100 page swipes over 5 full pages and 100 app opens run at 120 Hz with under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | Vellum can be chosen as the phone's home app, and the system shade, quick settings and recent apps keep working: 4 of 4 checked on the Pixel 9 Pro XL. |
| QC-4 | Interaction capability | Every action here has a way without a swipe for a screen reader user: "Next page", "Previous page", "Search", "Notification center", "Quick settings", "Widget page" and "App Library" are actions the reader offers on the page indicator and on every item of a home page (on the widget page, those of FRD-13 RULE-7); the first two do what a swipe does, the widget page included; in edit mode "Search", "Notification center" and "Quick settings" are not offered; 7 of 7 checked by hand with the screen reader on. |
| QC-5 | Reliability | 100 forced stops, each 1 second after a change, lose 0 changes. |
| QC-6 | Security | The feature asks for 0 permissions the user must grant, checked on the installed app. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | With the system font at its largest and in both languages, 0 labels overlap another item on a full page, checked on screenshots. |
| QC-9 | Safety | The user can always reach an app for calls: with a damaged arrangement the phone app is on screen within 3 seconds of the start, measured in the EX-28 test. |

## Cross-cutting
- CC-1 applies: no access is asked for (QC-6).
- CC-2 n/a: this feature handles no notification content.
- CC-3 applies: QC-4 and QC-8; with animations removed, pages change without movement.
- CC-4 applies: the messages of EX-18, EX-27 and EX-28 exist in both languages; the actions of QC-4 are in Spanish "Página siguiente", "Página anterior", "Buscar", "Centro de notificaciones", "Ajustes rápidos", "Página de widgets" and "Biblioteca de apps".
- CC-5 applies: QC-2 is the budget.
- CC-6 applies, through the [iOS behavior reference](../../research/ios-reference.md):
  - Swiping, the page indicator, going home and the App Library after the last page: [Open apps](https://support.apple.com/guide/iphone/open-apps-iphca3d8b4e3/ios) and [Organize the Home Screen](https://support.apple.com/en-us/108324).
  - Search by a swipe down from the middle, and downloaded apps in alphabetical order after those of the phone: [Home Screen layout](https://support.apple.com/en-us/120630).
  - The notification center from the top left: [Notifications](https://support.apple.com/en-us/108781). Control Center from the top right: [Control Center](https://support.apple.com/108330). Difference: here it is the phone's own quick settings (D-37). The [phone trial](../../research/2026-12-21-phone-trial.md) opened them with simulated gestures.
  - An app goes back to where it was opened, the App Library included: [Open apps](https://support.apple.com/guide/iphone/open-apps-iphca3d8b4e3/ios).
  - Apple does not state RULE-2, the order in RULE-5, tapping the indicator, the folder and search cases of RULE-8, what shows after an app opened outside Vellum or after the phone was locked (RULE-8), swipes with a folder open (RULE-12), or pages that stay upright (RULE-13). These follow the lead's knowledge of iOS (L-4) and are not verified on an iPhone.
  - Difference: iOS has no gesture for going back; Android does, and Vellum follows it (D-26). The dock's first apps and the size of the two top zones are Vellum's own (L-5, L-6); the user can put any app in the dock.
  - Difference: iOS also shows a Search button near the dock. Vellum shows the page indicator there, as in the approved design (D-14), and opens search by the swipe of D-9; the button, and website icons on a home page, are left for later (D-36). Widgets on iOS do not scroll; here a list does (D-33).

## Information
For each home page: its order, whether it is visible, and the item in each of its 24 places. For the dock: its items in order. For each app: which app it is, its name, whether it came with the phone, and whether it is personal or work. The chosen wallpaper (FRD-07). The page that is open is kept while Vellum runs and after the phone stops it to free memory, and not after any other start.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given 64 apps can be opened, among them the chosen phone, messages and browser apps and the phone's camera app, when Vellum starts for the first time, then The dock holds Phone, Messages, Browser, Camera in that order; page 1 has 24 apps, page 2 has 24 and page 3 has 12.
- **AC-2** (EX-2): Given The phone has no app chosen for messages; 28 apps can be opened, when Vellum starts for the first time, then The dock holds Phone, Browser, Camera and no empty place between them; page 1 has 24 apps and page 2 has 1.
- **AC-3** (EX-3): Given The phone's language is Spanish; Zoom came with the phone; the user installed Banco and Ábaco, when Vellum starts for the first time, then The order is Zoom, Ábaco, Banco.
- **AC-4** (EX-4): Given An installed keyboard has nothing to open, when Vellum starts for the first time, then The keyboard is on no home page and not in the dock.
- **AC-5** (EX-5): Given Page 1 of 3 is open, when The user drags left by 200 and releases at speed 0, then Page 2 is open.
- **AC-6** (EX-6): Given Page 1 of 3 is open, when The user drags left by 199 and releases at speed 0, then Page 1 is open.
- **AC-7** (EX-7): Given Page 1 of 3 is open, when The user drags left by 40 and releases at speed 400, then Page 2 is open, not page 3.
- **AC-8** (EX-8): Given Page 3 of 3 is open, when The user drags left by 100 and releases at speed 800, then The App Library is open and the dock is hidden.
- **AC-9** (EX-9): Given Page 1 of 3 is open, when The user drags right by 40 and releases at speed 399, then Page 1 is open, not the widget page.
- **AC-10** (EX-10): Given The pages are moving from page 1 to page 2 and are halfway, when The user touches, drags right by 250 and releases at speed 0, then The pages stop under the finger, follow it, and page 1 is open.
- **AC-11** (EX-11): Given 3 home pages are visible and page 2 is open, when The user looks at the indicator, then It shows 4 marks and the second one is highlighted.
- **AC-12** (EX-12): Given 3 home pages exist, one of them is hidden, and page 1 is open, when The user looks at the indicator, then It shows 3 marks and the first one is highlighted.
- **AC-13** (EX-13): Given Page 2 of 3 is open, when The user taps the right half of the indicator, then Page 3 is open.
- **AC-14** (EX-14): Given Page 1 of 3 is open, when The user taps the left half of the indicator, then Page 1 stays open.
- **AC-15** (EX-15): Given Maps is on page 2, when The user taps Maps, then Maps opens.
- **AC-16** (EX-16): Given Maps is on page 2 of 3, when The user touches Maps, drags left by 200 and releases at speed 0, then Maps does not open and page 3 is open.
- **AC-17** (EX-17): Given Edit mode is on, when The user taps Maps, then Maps does not open and edit mode stays on.
- **AC-18** (EX-18): Given The phone refuses to open Maps; the phone's language is English, when The user taps Maps, then The same page stays open and shows "Can't open Maps"; in Spanish, "No se puede abrir Mapas".
- **AC-19** (EX-19): Given Page 3 is open and nothing else is, when The user goes home, then Page 1 is open.
- **AC-20** (EX-20): Given Page 2 is open with a folder open on it, when The user goes home, then The folder closes and page 2 stays open.
- **AC-21** (EX-21): Given Edit mode is on, on page 2, when The user goes home, then Edit mode is off, page 2 stays open and every change is kept.
- **AC-22** (EX-22): Given The user opened Maps from page 2, when The user goes home from Maps, then Page 2 is open.
- **AC-23** (EX-23): Given The App Library is open, when The user goes home, then Page 1 is open.
- **AC-24** (EX-24): Given Page 1 is open and nothing else is, when The user goes home, then Page 1 stays open and nothing changes.
- **AC-25** (EX-25): Given The user moved Maps to the last place of page 2 and page 2 is open, when The phone restarts, then Page 1 is open, and Maps is in the last place of page 2.
- **AC-26** (EX-26): Given The user drops Maps in a new place, when The phone loses power 1 second later and starts again, then Maps is in the new place.
- **AC-27** (EX-27): Given The kept arrangement is damaged and an earlier good one exists; the phone's language is English, when Vellum starts, then The earlier arrangement is shown with "Your latest changes could not be recovered"; in Spanish, "No se pudieron recuperar tus últimos cambios".
- **AC-28** (EX-28): Given The kept arrangement is damaged and there is no good one; the phone's language is English, when Vellum starts, then The first arrangement of RULE-1 is shown with "Your home pages could not be recovered"; in Spanish, "No se pudieron recuperar tus páginas de inicio".
- **AC-29** (EX-29): Given Mail is installed both for personal use and in the work profile, when Vellum starts for the first time, then Two Mail apps are placed, the personal one first, and the work one is marked as work.
- **AC-30** (EX-30): Given Diary is in the phone's private space, locked or not, when Vellum starts for the first time, then Diary is on no home page and not in the dock.
- **AC-31** (EX-31): Given One app is chosen for both phone and messages; 28 apps can be opened, when Vellum starts for the first time, then The dock holds that app once, then Browser and Camera; page 1 has 24 apps and page 2 has 1.
- **AC-32** (EX-32): Given Page 1 of 3 is open, when The user drags left by 40 and releases at speed 399, then Page 1 is open.
- **AC-33** (EX-33): Given Page 2 of 3 is open, when The user drags left by 250, then releases moving right at speed 400, then Page 2 is open.
- **AC-34** (EX-34): Given The App Library is open, when The user drags left by 300 and releases at speed 800, then The App Library stays open.
- **AC-35** (EX-35): Given Page 3 of 3 is open, when The user taps the right half of the indicator, then The App Library is open and the indicator is hidden.
- **AC-36** (EX-36): Given Maps is on page 2, which is still, when The user rests a finger on Maps until the long press time and lifts it, then Maps does not open (its menu does, FRD-04).
- **AC-37** (EX-37): Given The pages are 300 of 400 of the way from page 1 to page 2, and Maps is under the finger, when The user touches Maps and lifts the finger at once, then Maps does not open and page 2 is open.
- **AC-38** (EX-38): Given Edit mode is on and a folder is open on page 2, when The user goes home, then The folder closes, and edit mode and page 2 stay.
- **AC-39** (EX-39): Given A folder is open on page 2, when The user goes back, then The folder closes and page 2 stays open.
- **AC-40** (EX-40): Given The App Library is open, with 3 home pages, when The user goes back, then Page 3 is open.
- **AC-41** (EX-41): Given Page 2 is open and nothing else is, when The user goes back, then Page 2 stays open and nothing changes.
- **AC-42** (EX-42): Given The dock holds 3 apps and a folder; page 1 has a folder named Work and a Clock widget; the user picked a wallpaper, when The phone restarts, then The dock, the folder with its name and apps, the widget and the wallpaper are the same and in the same places.
- **AC-43** (EX-43): Given The user opened Maps from the A to Z list of the App Library, when The user goes home from Maps, then The App Library is open and the list is closed.
- **AC-44** (EX-44): Given The user opened Maps from a folder on page 2, when The user goes home from Maps, then Page 2 is open with that folder open.
- **AC-45** (EX-45): Given The user opened Maps from search, over page 2, when The user goes home from Maps, then Page 2 is open and search is closed.
- **AC-46** (EX-46): Given The user opened Maps from page 2, and the phone stopped Vellum meanwhile to free memory, when The user goes home from Maps, then Page 2 is open, not page 1.
- **AC-47** (EX-47): Given Page 1 of 3 is open and the phone uses gestures, when The user swipes left from outside the side edges by 200 and releases at speed 0, then Page 2 is open.
- **AC-48** (EX-48): Given Page 2 of 3 is open and the phone uses gestures, when The user swipes inward from the right side edge, then It counts as going back: page 2 stays open.
- **AC-49** (EX-49): Given Page 1 is open and edit mode is off, when The user swipes down from 199 across and 120 below the status bar, then The notification center opens.
- **AC-50** (EX-50): Given Page 1 is open and edit mode is off, when The user swipes down from 200 across and 120 below the status bar, then The phone's quick settings open, and the notification center does not.
- **AC-51** (EX-51): Given Page 1 is open and edit mode is off, when The user swipes down from 199 across and 121 below the status bar, and another time from 200 across and 121 below, then Search opens both times.
- **AC-52** (EX-52): Given Maps gives the phone a round icon and Notes a square one, when The user looks at the home page, then Both show their own picture and colors, with the same outline and size.
- **AC-53** (EX-53): Given The phone is set to recolor icons to match the wallpaper, when The user looks at the home page, then Maps keeps its own colors.
- **AC-54** (EX-54): Given The pages are 300 of 400 of the way from page 1 to page 2 of 3, when The user touches, drags left by 40 and releases at speed 400, then Page 3 is open.
- **AC-55** (EX-55): Given Page 3 was open in Vellum when the user locked the phone, when The user opens Chat from a notification on the lock screen, then goes home, then Page 3 is open.
- **AC-56** (EX-56): Given Edit mode is off and a folder is open on page 2, when The user swipes down by 200, then The folder stays open and search does not open.
- **AC-57** (EX-57): Given A folder is open on page 2 of 3, when The user swipes left by 300 outside the folder, then The folder and page 2 stay open.
- **AC-58** (EX-58): Given Page 2 is open, when The user turns the phone sideways, then Page 2 stays upright, with every item in its place.
- **AC-59** (EX-59): Given The user opened Video from page 2 and it plays sideways, when The user goes home with the phone still sideways, then Page 2 is open and upright.
- **AC-60** (EX-60): Given A single Mail widget shows a list at its first message, below the top left zone, when The user swipes down on the list by 200, then The list stays at its first message and search does not open.
- **AC-61** (EX-61): Given A single Mail widget with a list covers the top left zone, when The user swipes down on it from 100 across and 100 below the status bar, then The notification center opens and the list does not scroll.
- **AC-62** (EX-62): Given The phone does not let Vellum open the quick settings, when The user swipes down from the top right zone, then Page 1 stays open, search does not open, no message shows, and a swipe from the status bar still opens the system shade.
- **AC-63** (DT-1): Given edit mode: any, starts in: the status bar, direction: down, then The system shade opens; Vellum does nothing.
- **AC-64** (DT-2): Given edit mode: any, starts in: the bottom edge, when the phone uses gestures, direction: up, then It is the phone's own gesture for going home: RULE-5 applies.
- **AC-65** (DT-3): Given edit mode: on, starts in: anywhere else, direction: up or down, then Nothing; the widget page scrolls (FRD-13).
- **AC-66** (DT-4): Given edit mode: off, starts in: the top left zone, direction: down, then The notification center opens.
- **AC-67** (DT-7): Given edit mode: off, starts in: the top right zone, direction: down, then The phone's quick settings open.
- **AC-68** (DT-5): Given edit mode: off, starts in: anywhere else on the page or the dock, direction: down, then Search opens.
- **AC-69** (DT-6): Given edit mode: off, starts in: anywhere else, direction: up, then Nothing.
- **AC-70** (ST-1): Given the transition Start to home page 1, then allowed: Yes, on every start, except after the phone stopped Vellum to free memory (RULE-8).
- **AC-71** (ST-2): Given the transition Last home page to App Library, then allowed: Yes, by one swipe.
- **AC-72** (ST-3): Given the transition App Library to a home page, then allowed: Yes: a swipe right or going back leads to the last home page, going home leads to page 1.
- **AC-73** (ST-4): Given the transition Home page to search, then allowed: Yes, when the decision table says so.
- **AC-74** (ST-5): Given the transition Home page to notification center, then allowed: Yes, when the decision table says so.
- **AC-75** (ST-6): Given the transition Search or notification center to the page below it, then allowed: Yes, by going home or back, and search also by its close button or a swipe up: the page that was open stays open.
- **AC-76** (ST-7): Given the transition Home page, widget page, App Library or search to an app, then allowed: Yes, by a tap outside edit mode.
- **AC-77** (ST-8): Given the transition App to what Vellum last showed, then allowed: Yes, by going home, as RULE-8 says.
- **AC-78** (ST-9): Given the transition Search to notification center, or back, without passing by a home page, then allowed: No.
