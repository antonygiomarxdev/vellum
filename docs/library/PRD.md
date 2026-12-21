# Library PRD

Status: Draft

## Summary

The App Library, past the last home page, holds every app the user can open, sorted into categories with no work from the user. Suggestions and Recently Added sit on top, and the search field opens an A to Z list with a side index. From a home page, a swipe down opens search, which finds apps and offers a web search. What the user types never leaves the phone unless they choose the web search. Arranging the home pages belongs to the home slice; this slice only hands apps to it.

Last change: 2026-12-21, independent review applied: match and order of search, fixed category order, the away and locked apps, three questions for the owner

Part of [the product overview](../PRODUCT.md). States what, not how: name no technology.

## Why
[REQ-1](../requests/REQ-1-ios-home-on-android.md): the owner wants the App Library as the safety net for every app, in place of a drawer. What iOS does is in the [iOS behavior reference](../research/ios-reference.md); the pages this PRD rests on are listed under Principles honored.

## Use cases
UC-4 (find an app in the App Library), UC-5 (search from home), and UC-1 for apps opened from the App Library or from search.

## Requirements

The App Library

- **R-LIBRARY-1.** Every app the user can open is in the App Library once, whether it is on a home page, in a folder, on a hidden page or nowhere else. An app and its work copy are two apps. Those of the phone's private space are only where R-LIBRARY-29 says.
- **R-LIBRARY-2.** Each app is in the category it declares to the phone, under the category names the home slice uses for folders. An app that declares none is in a category named "Other", in Spanish "Otras". Categories follow the order of the category table of home FRD-03, with "Other" last; a category with no app is not shown. The user cannot move an app to another category, rename a category or reorder them.
- **R-LIBRARY-3.** A category with up to four apps shows all of them as icons that open with one tap. A category with more shows its three most used apps as icons, and in the fourth spot small icons of the rest, which open the whole category when tapped. Within a category and in the whole-category view, apps are ordered by how often the user opened them in the last 7 days, then alphabetically.
- **R-LIBRARY-4.** Suggestions, at the top, shows up to four apps the user opened most often in the last 7 days, most used first, then alphabetically. It shows fewer when fewer were opened, and is absent when none was.
- **R-LIBRARY-23.** Only openings through Vellum count as use: from a home page, the dock, a folder, the App Library, search or Vellum's notification center. Vellum asks for no access to learn how the phone is used elsewhere (CC-1).
- **R-LIBRARY-5.** Recently Added, next to Suggestions, shows the four apps that became new most recently, newest first. An app is new as the home slice defines it: installed, installed again or turned on again; an update does not make it new.
- **R-LIBRARY-6.** A tap on an app anywhere in the App Library opens it. Going home from that app shows the App Library again, as the home slice states, with the A to Z list and any open category closed and the search field empty.
- **R-LIBRARY-24.** With the A to Z list or a whole category open, going back or going home first closes it and leaves the App Library open; with neither open, they act as the home slice states.

The A to Z list

- **R-LIBRARY-7.** A tap on the App Library's search field shows every app of the App Library in one alphabetical list, with an index of letters along the side. A tap or a slide on a letter brings the first app under that letter to the top.
- **R-LIBRARY-8.** The list and its index follow the alphabetical order of the phone's language: in Spanish, "Ñ" is its own letter after "N", and in both languages a letter with an accent counts as the same letter without it ("Éxito" under "E"). Names that start with a digit, a symbol or a letter outside that alphabet are under "#", at the end. Case never changes the order.
- **R-LIBRARY-9.** Typing in the App Library's search field narrows the list to the apps whose name matches, as R-LIBRARY-15 defines a match, at every key.

Acting on an app

- **R-LIBRARY-10.** A long press on an app in the App Library opens its menu: the actions the app offers, "Add to Home Screen", and "Delete app" only when the phone allows deleting it. "Add to Home Screen" is offered only when the app is neither in the dock nor on a visible home page, folders included, as home FRD-04 RULE-12 states; an app of a hidden page is offered it and moves. Moving the finger after the long press drags the app to a home page, as the home slice states.
- **R-LIBRARY-11.** "Delete app" in the App Library asks the phone's own confirmation and nothing else. Once the phone deletes the app, it is gone from the App Library, search and Suggestions within 1 second; if the user cancels, nothing changes.
- **R-LIBRARY-12.** A setting "Show numbers in App Library", in Spanish "Mostrar números en la Biblioteca de apps", in Vellum's settings (D-31, home FRD-08) and off at first, shows the home slice's badges on the app icons of the App Library and of the A to Z list. With it off, or without notification access, no icon there shows a badge.

Apps that change

- **R-LIBRARY-13.** An app that becomes new appears in its category, in Recently Added, in the A to Z list and in search within 1 second, also when it goes only to the App Library by the home slice's setting. An app that is deleted, turned off or loses its work profile disappears from all of them within 1 second, or before the App Library shows at the next start.
- **R-LIBRARY-14.** An app that is away, as home FRD-04 defines it (being updated, archived, paused by the phone or with its work profile, or on storage that is missing), stays in its place in the App Library and in search, dimmed, and shows no actions. A tap on it: while it is being updated, opens nothing and says "Maps is updating", in Spanish "Mapas se está actualizando"; when archived, asks the phone to restore it; when paused by the phone, shows the phone's own explanation; when its work profile is paused, shows the phone's offer to turn work apps on; when its storage is missing, opens nothing and says "Maps isn't available now", in Spanish "Mapas no está disponible ahora". Work apps carry the same work mark as on the home pages.
- **R-LIBRARY-25.** An app the user locked in the phone's settings stays in the App Library and in search. A tap on it asks for the phone's own unlock, as the phone does, before it opens, and its actions do not show, in its menu or in search.

Search from a home page

- **R-LIBRARY-15.** Search, opened from a home page, shows the keyboard and Suggestions before anything is typed. An app matches when its name, read from the start of any of its words, starts with what was typed, ignoring case and accents: "cam" and "CÁM" find "Cámara" and "Google Camera", "google cam" finds "Google Camera", and "mera" finds neither. From four typed characters on, a name also matches with one mistake: a letter missing, extra or wrong, or two neighbors swapped, so "watsapp" finds "WhatsApp"; these come after every exact match. Results change at every key, in this order: names that start with the typed text first, then by how often the user opened them in the last 7 days, then alphabetically. The first result is the best match.
- **R-LIBRARY-16.** Search finds every app of the App Library, those on hidden pages and those placed nowhere included. A tap on a result opens the app. The best match also shows up to four of its actions, the same ones its menu offers. A long press on a result opens the menu of R-LIBRARY-10, or drags the app to a home page.
- **R-LIBRARY-26.** The keyboard's action key opens the best match; when no app matches, the first contact shown; and when there is none, the web search. It does the same with a calculation on screen. With nothing typed it does nothing.
- **R-LIBRARY-17.** As soon as one character is typed, the last row offers to search the web for the text, in English "Search the web for “text”" and in Spanish "Buscar «text» en la web". A tap opens that search in the phone's chosen browser, with Google, the engine iOS uses at first (D-38).
- **R-LIBRARY-18.** When there is no app, no contact and no result of a calculation, search says "No results", in Spanish "Sin resultados", and still offers the web search.
- **R-LIBRARY-19.** Search closes by going home, going back, its close button or a swipe up, and is empty every time it opens. What the user typed is never kept after search closes, never written down, and never sent anywhere except to the browser when the user taps the web search.
- **R-LIBRARY-27.** Once the user turns on "Contacts in search" in the settings, in Spanish "Contactos en la búsqueda", and grants the access, search also shows up to three contacts whose name matches as R-LIBRARY-15 says, below the apps. A tap opens the contact in the phone's contacts app. The setting is off at first; without it or the access, search shows no contact and works as before.
- **R-LIBRARY-28.** When the typed text is a calculation, search shows its result first, in the phone's number format: "12*4" shows 48 and "15% * 80" shows 12. It understands digits, brackets, percent and the four operations. A text it cannot calculate, such as "5/0" or "12*", shows no result and no error. A tap copies the result.
- **R-LIBRARY-29.** When the phone has a private space, a container named "Private", in Spanish "Privado", closes the App Library at the bottom, as the Hidden folder on iOS. It opens and locks with the phone's own lock, and while locked it shows no app. It is absent when the user chose in the phone to hide the locked space. Its apps open from there and nowhere else: they are not offered "Add to Home Screen" and cannot be dragged out. They never appear in search, Suggestions, Recently Added or the A to Z list, show no badge, and Vellum keeps no record of their openings.

Privacy, offline and access

- **R-LIBRARY-20.** The record of which apps the user opens, used for Suggestions and for order inside categories, stays on the phone, is never sent anywhere, and the record of an app is erased when the app is deleted.
- **R-LIBRARY-21.** With no network, everything in this slice works except the web pages themselves; the web search row is still offered.
- **R-LIBRARY-22.** Without notification access, and without any other optional access, everything in this slice works except badges and contacts.

## Principles honored
- Principle 1 shapes R-LIBRARY-1 to R-LIBRARY-7, R-LIBRARY-10 and R-LIBRARY-15 to R-LIBRARY-17, checked on Apple's pages read on 2026-12-21: [App Library](https://support.apple.com/guide/iphone/find-and-use-your-apps-in-app-library-iph87abad19a/ios) (categories, Suggestions as the apps used most, Recently Added as the newest, no moving between categories, small icons that open the whole category, an alphabetical list behind the search field, the badge setting "Show in App Library"); [Organize the Home Screen](https://support.apple.com/en-us/108324) (apps reorder by use, deleting from the list with a second confirmation); [Can't find an app](https://support.apple.com/en-us/120630) (search finds apps on hidden pages, results update while typing); [Search](https://support.apple.com/guide/iphone/search-on-iphone-iph3c511548/ios) (apps, contacts, an app's shortcuts in the top hit, web pages); [Lock or hide an app](https://support.apple.com/guide/iphone/lock-or-hide-an-app-iph00f208d05/ios) (hidden apps live in a locked Hidden folder at the bottom of the App Library and never appear in search).
- Not stated by Apple, chosen here and to be checked on an iPhone: the layout of three icons and small icons, the 7 days and the four apps of Suggestions and Recently Added, the order of categories and of apps in the whole-category view, the "#" section, how letters with accents sort, the word-start match, the one mistake allowed, the action key, the long press on a result, calculations and copying them, Google as the first engine, "No results", search empty at each opening, the menu entries in the App Library, and the badge setting being off at first.
- Differences from iOS: categories come from what each app declares (D-7), not from how the user uses it. Search finds apps, contacts and calculations and offers a web search; iOS also searches content and settings, suggests websites while typing, offers quick actions such as starting a timer, lets the user choose which apps appear in search, and opens from the Lock Screen. Work apps and paused work apps exist only on Android. On iOS the user locks an app from its menu; here locking happens in the phone's settings and Vellum only respects it.
- Principle 2: this document fixes behavior only; the look is set in the UX documents.
- Principle 3 shapes R-LIBRARY-1, R-LIBRARY-13 and R-LIBRARY-16: an app taken off the home pages is never lost.
- Principle 4 applies to scrolling the App Library and the list, which follow the finger at the display's rate.
- Principle 5 shapes R-LIBRARY-20 to R-LIBRARY-23 and R-LIBRARY-25: a launcher knows which apps it opened itself, but how much the user uses an app elsewhere needs an access the user grants in the phone's settings, which CC-1 does not allow. Android 17 QPR2 lets a home app see whether an app is locked and lets it lock apps; Vellum only respects the lock. Android declares nine categories and "none" (Q-3). Android also asks that private space apps, when shown, sit in a container of their own that the user can lock, and that none of them is found by search while it is locked (R-LIBRARY-29).

## Non-goals
- Arranging home pages, the dock and folders, the setting for new apps, and the drag of an app out of the App Library: they belong to the home slice.
- Editing the App Library in any way: categories, names, order or a folder of the user's own there.
- Searching messages, files, settings or the content of other apps, currency, and showing web results or suggested websites inside search.
- Hiding single apps; the phone's private space is the only hidden place (R-LIBRARY-29).
- Locking or unlocking an app from its menu ([backlog](../BACKLOG.md) B-9).
- Choosing which apps appear in search, search from the lock screen, and quick actions inside search such as starting a timer.
- A search button on the home pages; a swipe down is the way in.

## Dependencies
- The home slice: the way to the App Library and to search, going home and back, the category names and their order, the app menu and "Add to Home Screen", dragging out, the setting for new apps, what makes an app new, gone or away, and the badges. Home FRD-01 RULE-5 must name the A to Z list and an open category among the things going home or back closes (R-LIBRARY-24), and home FRD-08 must hold the badge setting of R-LIBRARY-12.
- The notifications slice: none beyond the notification access that badges need.
- The phone: the list of apps and their declared categories, its deletion confirmation, its own lock of the private space and of single apps, and the browser the user chose.

## Success criteria
- During the 14 days in PRODUCT section 8, the owner reports no installed app missing from the App Library or from search, and no app that stayed after it was deleted.
- With 300 apps on the Pixel 9 Pro XL, the App Library and the A to Z list scroll within the motion budget in PRODUCT section 8, and search shows its results within 100 milliseconds of each key in 95 of 100 keys.

## Open questions
- Q-3 (Owner: it may change D-7). What if many apps declare no category, since the phone knows only nine? Recommended: first count them on the owner's phone. Keep D-7 if "Other" holds under a third of the apps; otherwise add a built-in list of categories for common apps.
