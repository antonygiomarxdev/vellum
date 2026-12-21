# iOS behavior reference

What Apple's own guides say about the behaviors Vellum copies (D-22, D-23). Read on 2026-12-21; the guide then listed iOS 27 as its newest version. Every PRD, FRD and UX document that describes a behavior checks it here and in the linked page first, and cites the page. Apple changes these pages: read the page again before writing an FRD.

Marks: **(s)** means the page was read through a summary, so confirm it on the page before relying on it. "Not stated" means Apple's guides do not say it: check it on an iPhone, or ask the owner.

## Home pages

| Behavior | Source |
|---|---|
| Swiping sideways changes page; dots show the count and the open page (s) | [Move apps][move], [Open apps][open] |
| Touch and hold the background until icons wiggle to start editing; Done ends it | [Move apps][move], [Widgets article][warticle] |
| Items go to any open spot, and to another page through the edge of the screen (s) | [Move apps][move] |
| In edit mode, touching the page dots shows all pages: hide, show, reorder or remove them; their apps stay in the App Library | [Organize article][organize] |
| Going past the last page opens the App Library | [Organize article][organize] |
| The layout can be reset in settings, which removes the folders (s) | [Move apps][move] |
| After a reset, downloaded apps go in alphabetical order after the apps that came with the iPhone | [Layout article][layout] |
| Going home works from anywhere by swiping up from the bottom edge (s) | [Open apps][open] |

Not stated: what a full page does with a dropped item, whether an empty page goes away, anything about the dock, and moving several apps at once on iPhone.

## Folders

| Behavior | Source |
|---|---|
| Dropping an app on another makes a folder; it can have several pages (s) | [Folders][folders] |
| Rename from the folder's touch and hold menu (s) | [Folders][folders] |
| Dragging every app out removes the folder (s) | [Folders][folders] |
| Folders do not change the App Library (s) | [Folders][folders] |

Not stated: how the first name is chosen.

## Menus and removing

| Behavior | Source |
|---|---|
| Touch and hold an app opens its actions; holding longer starts edit mode (s) | [Quick actions][quick] |
| An app offers up to four actions of its own; the menu also has Edit Home Screen and Remove App | [Quick actions guideline][hquick] |
| Remove App asks: remove from the Home Screen, which keeps it in the App Library, or delete, which asks again | [Organize article][organize], [Remove apps][remove] |
| Some built-in apps can leave the Home Screen but cannot be deleted (s) | [Remove apps][remove] |

## Widgets

| Behavior | Source |
|---|---|
| Add from edit mode: Edit, Add Widget, choose the widget and its size | [Widgets article][warticle] |
| An app icon can turn into its widget from its menu, and back (s) | [Add widgets][widgets] |
| Touch and hold a widget to edit its options or remove it; removing asks first | [Widgets article][warticle] |
| Dropping a widget on another of the same size makes a stack of up to 10, swiped up or down | [Widgets article][warticle] |
| Edit Stack changes the order, takes widgets out, and turns automatic rotation and suggestions on or off | [Widgets article][warticle] |
| A widget already placed changes size from its menu, extra large included where offered | [Customize][customize] |

Not stated: where a new widget lands, and how a page makes room for it.

## App Library

| Behavior | Source |
|---|---|
| Categories are automatic, with Suggestions and Recently Added on top; an app cannot change category (s) | [App Library][library] |
| The small icons of a category open the whole category (s) | [App Library][library] |
| Its search field shows an alphabetical list | [Organize article][organize] |
| Touch and hold an app, then move it out, to put it on a home page | [Organize article][organize] |
| New apps go to the Home Screen or only to the App Library, by a setting; badges there are another setting (s) | [Organize article][organize], [App Library][library] |

## Search

| Behavior | Source |
|---|---|
| Swiping down from the middle of the Home Screen opens search; there is also a Search button near the dock | [Layout article][layout], [Search][search] |
| It suggests apps before typing, and finds apps, content and web pages (s) | [Search][search] |

Not stated: how search closes.

## Notifications and badges

| Behavior | Source |
|---|---|
| Swiping down from the top right opens Control Center | [Control Center](https://support.apple.com/108330) |
| Swiping down from the top left opens the notification center; swiping up from the bottom closes it (s) | [Notifications article][narticle], [Notifications][notif] |
| Notifications stack by app, newest on top; a tap expands the stack and Show Less folds it (s) | [Notifications][notif] |
| A tap opens the app; touch and hold shows the notification and its actions | [Notifications article][narticle] |
| Swiping left shows options: clear one or the whole stack, mute for an hour or for today, settings | [Notifications article][narticle], [Notifications][notif] |
| One button clears everything, after a confirmation (s) | [Notifications][notif] |
| Badges can be turned off per app | [Notification settings][nset] |
| A badge counts unread items | [Notifications guideline][hnotif] |

Not stated: replying from a notification, and swiping right.

## Wallpaper and gestures

| Behavior | Source |
|---|---|
| The Home Screen wallpaper can be a photo of its own, a color, or blurred (s) | [Wallpaper][wall] |
| Common gestures never are the only way to an action | [Gestures guideline][hgest] |
| Dragging shows where a drop is allowed, and has a menu alternative | [Drag and drop guideline][hdrag] |

## Where Vellum differs on purpose

- Badges count active notifications, not unread items (D-12): an Android launcher sees notifications, not each app's unread count.
- Swiping a notification left dismisses it (D-11); on iOS it shows options first. The notifications PRD settles whether D-22 changes this.
- What the home slice leaves out is in the non-goals of the [home PRD](../home/PRD.md).

[move]: https://support.apple.com/guide/iphone/move-apps-and-widgets-on-the-home-screen-iphd2fc8ce30/ios
[open]: https://support.apple.com/guide/iphone/open-apps-iphca3d8b4e3/ios
[organize]: https://support.apple.com/en-us/108324
[folders]: https://support.apple.com/guide/iphone/organize-your-apps-in-folders-iph822ece7dd/ios
[quick]: https://support.apple.com/guide/iphone/perform-quick-actions-iphcc8f419db/ios
[remove]: https://support.apple.com/guide/iphone/remove-or-delete-apps-iph248b543ca/ios
[customize]: https://support.apple.com/guide/iphone/customize-apps-and-widgets-on-the-home-screen-iph385473442/ios
[widgets]: https://support.apple.com/guide/iphone/add-edit-and-remove-widgets-iphb8f1bf206/ios
[warticle]: https://support.apple.com/en-us/118610
[library]: https://support.apple.com/guide/iphone/find-and-use-your-apps-in-app-library-iph87abad19a/ios
[search]: https://support.apple.com/guide/iphone/search-on-iphone-iph3c511548/ios
[notif]: https://support.apple.com/guide/iphone/view-and-respond-to-notifications-iph6534c01bc/ios
[narticle]: https://support.apple.com/en-us/108781
[nset]: https://support.apple.com/guide/iphone/change-notification-settings-iph7c3d96bab/ios
[wall]: https://support.apple.com/guide/iphone/change-the-wallpaper-iph3d267104/ios
[hquick]: https://developer.apple.com/design/human-interface-guidelines/home-screen-quick-actions
[hgest]: https://developer.apple.com/design/human-interface-guidelines/gestures
[hdrag]: https://developer.apple.com/design/human-interface-guidelines/drag-and-drop
[hnotif]: https://developer.apple.com/design/human-interface-guidelines/notifications
[layout]: https://support.apple.com/en-us/120630
