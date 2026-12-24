# Home PRD

Status: Draft

## Summary

Every app sits on home pages the user arranges by hand, with a dock of four, folders the user makes, badges and widgets, over a wallpaper picked inside Vellum. Removing an app asks whether to delete it or only take it off the home pages. Nothing groups itself, and nothing moves on its own except to make room for what the user drops, adds or enlarges, and to close up the dock, a folder or the widget page when something leaves or gets smaller. The App Library, search and the notification center belong to other slices; this one only opens them.

Last change: 2026-12-24, what answers to a touch, and what moves on the widget page; before, the owner's answers of the same day (D-44 to D-46)

Part of [the product overview](../PRODUCT.md). States what, not how: name no technology.

## Why
[REQ-1](../requests/REQ-1-ios-home-on-android.md): the owner wants all his apps on pages he arranges, not in a drawer. What iOS does is in the [iOS behavior reference](../research/ios-reference.md).

## Use cases
UC-1 (open an app; from the App Library it belongs to the library slice), UC-2 (arrange the home pages), UC-3 (remove an app), UC-7 (see unread counts), UC-8 (use widgets) and UC-9 (choose the wallpaper).

## Requirements

Pages and opening apps

- **R-HOME-1.** The first time Vellum starts, every installed app that can be opened, except Vellum itself, is on a home page or in the dock. Apps of the phone's private space never appear in this slice, at the start or later.
- **R-HOME-2.** The user moves between home pages by swiping sideways, and a page indicator shows which page is open and how many there are.
- **R-HOME-3.** The dock holds up to four apps or folders and shows the same ones on every home page.
- **R-HOME-4.** A tap on an app on a home page, in the dock or in a folder opens that app.
- **R-HOME-5.** A swipe down from the middle of a home page opens search, a swipe down from its top left, starting below the status bar, opens the notification center, one from its top right opens the phone's own quick settings, and a swipe left on the last home page opens the App Library. Outside edit mode, a swipe up or down that starts on a widget stack, or on the part of a widget that scrolls, belongs to that widget, except down from the top left or the top right and up from the bottom edge (D-33, D-37).
- **R-HOME-6.** Pages, dock, folders, widgets and wallpaper are the same after Vellum or the phone restarts.
- **R-HOME-30.** The home pages show no names at first; a setting shows them under apps, folders and widgets, and another makes the icons larger, without names. The dock never shows names. An open folder always shows the names of its apps.
- **R-HOME-31.** A swipe right on the first home page opens a page that holds only widgets and scrolls up and down. Each widget there takes the first free block that holds it, in their order, so the page closes up when one leaves; the user leaves no empty places. The user reorders them by dragging, and drags widgets between this page and the home pages. The two top swipes, the names and the wallpaper work there as on a home page.
- **R-HOME-27.** An app opens out of its icon and closes towards it where the phone allows it, and otherwise with the phone's own movement. Every touch on an app, a folder or a control of Vellum's own gets an answer the user sees at once, the main moments of arranging are felt as a vibration unless the phone has touch vibration off, and any movement of Vellum's own can be caught midway, except that of something closing, which takes no more touches.

Being the home app

- **R-HOME-24.** Vellum offers once to become the phone's home app, shows in its settings whether it is, says so when it stops being it, unless the user made that change from Vellum itself, and leads from its settings to another home app.
- **R-HOME-25.** An update of Vellum from any earlier version keeps every page, the dock, every folder, widget, setting and access, and the wallpaper.
- **R-HOME-26.** If Vellum fails again and again, it starts in a simpler form that still opens the apps of the dock and the first visible page, and changes nothing the user arranged.

Arranging

- **R-HOME-7.** A long press on an empty part of a home page starts edit mode, and the user can leave it at any time with every change kept.
- **R-HOME-8.** In edit mode the user can drag an app, a folder or a widget to any place on the same page or on another page, leaving empty places where they want, and drag apps and folders in and out of the dock. Dragging an item past the last home page creates a new page, and a page left empty disappears.
- **R-HOME-9.** Dropping one app on another makes a folder with a name suggested from the apps' category, which the user can change. The user can drag apps into and out of an existing folder, and a folder left empty disappears.
- **R-HOME-10.** Vellum never reorders apps, moves them between pages or puts them in a folder by itself. One exception: when the user drops an item where another one is on a home page, or adds or enlarges a widget there, other items shift to make room, the ones after it first and the ones before it only when no later place is empty; a widget moves only when that item covers it; what no longer fits on the page moves to a later one.
- **R-HOME-11.** A newly installed app appears on the last home page, unless the user has chosen in settings that new apps go only to the App Library.
- **R-HOME-29.** An app the phone announces as being installed for the first time shows in the place it will have, with its progress when the phone reports it; one that goes only to the App Library shows on no home page.
- **R-HOME-20.** The user can hide, show again, reorder and remove home pages. At least one page stays visible, and the apps of a hidden or removed page stay in the App Library.
- **R-HOME-23.** In edit mode one button leads to adding a widget, choosing the wallpaper and the settings of Vellum. In the settings the user chooses where new apps go, can give notification access, and can turn the badges off.
- **R-HOME-21.** A long press on an app opens a menu with the actions that app offers, an entry to start edit mode and an entry to remove the app. A long press on a folder or a widget opens the same kind of menu, with an entry to rename the folder or to remove the widget.

Removing

- **R-HOME-12.** Removing an app, by its minus badge in edit mode or from its menu, offers three choices: delete the app from the phone, remove it from the home pages only, or cancel. For an app the phone does not allow to be deleted, only the last two are offered.
- **R-HOME-13.** An app removed from the home pages only stays installed and in the App Library, and can be put back on a home page.
- **R-HOME-14.** An app deleted from the phone, from Vellum or from anywhere else, disappears from the home pages, the dock and folders, and its widgets disappear too.

Badges, widgets and wallpaper

- **R-HOME-15.** An app with active notifications shows their count as a badge, and shows none when the count is zero. What is still in progress, such as a call or a download, does not count, nor do the playback controls of music or video, playing or paused. The user can turn off every badge at once in the settings.
- **R-HOME-16.** Without notification access, no badges appear and everything else in this slice works.
- **R-HOME-17.** The user can add, move and remove any widget an installed app offers, and Vellum's own Clock and Calendar widgets, choosing among the sizes each one offers.
- **R-HOME-18.** Up to ten widgets of the same size can form a widget stack, and the user swipes through it one widget at a time, changes their order and takes any of them out.
- **R-HOME-22.** The Calendar widget shows the date and the next events once the user grants calendar access. Without that access it shows only the date, and everything else in this slice works.
- **R-HOME-28.** The clock and icons of the status bar, the page indicator and any text straight on the wallpaper can be read over a light and over a dark photo.
- **R-HOME-19.** The user can pick a photo as the wallpaper of the home pages from inside Vellum, without granting access to the whole photo collection. The same picture becomes the phone's home wallpaper; the lock screen keeps its own.

## Principles honored
- Principle 1 shapes R-HOME-7 to R-HOME-13 and R-HOME-20 to R-HOME-22: arranging, menus, pages, folders and removing work as on iOS, dragging included.
- Principle 2: this document fixes behavior only; the look is set in the UX documents.
- Principle 3 shapes R-HOME-1 and R-HOME-13: every app is on a home page unless the user took it off, and it is never lost.
- Principle 4 shapes R-HOME-2 and R-HOME-8: movement follows the finger and can be interrupted.
- Principle 5 shapes R-HOME-16, R-HOME-19 and R-HOME-22: each access is optional, and Vellum works without it.

## Non-goals
- What the App Library, search and the notification center contain.
- Widgets of Vellum's own beyond Clock and Calendar. The weather, battery and music widgets in the design pictures are only examples of widgets that other apps may offer.
- Following the system wallpaper, or changing the lock screen wallpaper.
- Undoing a change in edit mode, which iOS does not offer (D-38), resetting the whole layout, and locking or hiding single apps.
- Stacks that change widget by themselves, and widget suggestions. Both are optional on iOS; here the user swipes.
- What the [backlog](../BACKLOG.md) lists for later: dragging several apps at once, the same app in two places, turning an icon into its widget, pages tied to a Focus, framing or recoloring the wallpaper, a Search button by the dock, website icons (D-36), sharing or locking an app from its menu, a control center of Vellum's own (D-37), and the small touches of B-11.
- Backing up or restoring the layout, themes, and a choice of grid size.

## Dependencies
- The library slice: the destination of a swipe past the last home page, search, and where an app removed from the home pages is found.
- The phone: its quick settings, the destination of the swipe from the top right.
- The notifications slice: the destination of the swipe from the top left, and the same notification access that badges need.

## Success criteria
- During the 14 days in PRODUCT section 8, the owner reports no app, folder or widget that moved or vanished without his action.
- Page swipes and app opens stay within the motion budget in PRODUCT section 8.

## Open questions
None.
