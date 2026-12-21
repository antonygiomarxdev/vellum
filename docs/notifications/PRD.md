# Notifications PRD

Status: Draft

## Summary

On a home page, a swipe down from the top left opens Vellum's own notification center: the phone's active notifications, stacked by app, newest on top. The user opens, dismisses, replies to and acts on them as on an iPhone, and what is dismissed here also leaves the system shade and the badges. It needs only notification access, works without it, keeps nothing once a notification is gone, and never shows what the phone hides from Vellum.

Last change: 2026-12-21, findings of the independent review applied: summaries, recording, app lock, D-35

Part of [the product overview](../PRODUCT.md). States what, not how: name no technology.

## Why
[REQ-1](../requests/REQ-1-ios-home-on-android.md): the owner wants notifications in stacks, as on the iPhone. Decisions D-10 and D-11 set the frame; D-22 makes every behavior that of iOS. What iOS does is in the [iOS behavior reference](../research/ios-reference.md).

## Use cases
UC-6 (act on notifications). UC-7 (see unread counts) belongs to the home slice; this slice must agree with it.

## Requirements

Words used below. A notification is **active** from when its app posts it until the user or the app removes it. **Ongoing** and **media controls** mean what [home FRD-05](../home/frd/FRD-05-badges.md) means: a notification the app marks as about something in progress (a call, navigation, a download, a running service), and the notification of an app that plays sound or video, playing or paused. A **summary** is the extra notification that heads several related ones of an app. **Silent** means the phone shows it without sound or vibration. Opening the center, and going home or back while it is open, are set in home FRD-01 (DT-4, RULE-5, RULE-8) and are not repeated here.

Contents and order

- **R-NOTIFICATIONS-1.** The notification center shows every active notification the system shade shows, and no other, with these exceptions: notifications from the phone's private space never appear, locked or unlocked, and notifications the phone does not give Vellum cannot appear.
- **R-NOTIFICATIONS-2.** Notifications of the same app, except ongoing ones and media controls, form one stack, newest on top, and stacks are ordered by their newest notification. A personal app and its work copy form separate stacks.
- **R-NOTIFICATIONS-3.** A tap on a collapsed stack expands it to show each notification, and a control on the expanded stack collapses it again. A stack of one notification has nothing to expand.
- **R-NOTIFICATIONS-4.** Silent notifications appear in their app's stack like any other.
- **R-NOTIFICATIONS-5.** Ongoing notifications and media controls appear above every stack, one per notification, each with the controls its app offers, such as pause and next for music or hang up for a call.
- **R-NOTIFICATIONS-26.** A summary that heads other notifications is shown only while none of them is active; shown alone, it is one notification of its app's stack. When the user dismisses in the center the last notification a summary heads, the summary goes too. So a stack and its app's badge agree (home FRD-05 RULE-4).
- **R-NOTIFICATIONS-6.** While the center is open, a notification that arrives, changes or goes away shows within 1 second, and the notification under the user's finger never moves or changes while the finger is on it.
- **R-NOTIFICATIONS-7.** With no active notification, the center says so in the phone's language, in English or Spanish.

Acting on notifications

- **R-NOTIFICATIONS-8.** A tap on a notification, or on the top one of a stack of one, opens what its app links it to, or the app itself when it links to nothing, and closes the center. The notification goes away only when its app asks for that on opening.
- **R-NOTIFICATIONS-9.** A long press on a notification shows it in full with every action its app offers, including a reply field when the app accepts a written reply, and any ready-made replies the app suggests.
- **R-NOTIFICATIONS-10.** A reply the user sends reaches the app as if written in the system shade, and the center then shows what the app makes of the notification. A reply the user has not sent is discarded when the center closes.
- **R-NOTIFICATIONS-11.** The user can dismiss one notification and a whole stack by swiping it left, as Q-1 settles.
- **R-NOTIFICATIONS-12.** A control at the top of the center clears, after the user confirms, every notification the center shows, and never one it hides, such as one from the private space. Notifications the phone does not let the user clear, ongoing ones and media controls stay.
- **R-NOTIFICATIONS-13.** An ongoing notification or media controls can be dismissed only when the phone allows it in the system shade; a call in progress, and one a company's device policy keeps, cannot.
- **R-NOTIFICATIONS-14.** From a notification or a stack the user can reach the phone's own notification settings for that app.

Agreement with the phone

- **R-NOTIFICATIONS-15.** A notification dismissed or cleared in the center leaves the system shade and the app's badge within 1 second; one dismissed in the system shade or removed by its app leaves the center within 1 second.
- **R-NOTIFICATIONS-16.** A dismissed notification comes back only when its app posts it again.

Access and privacy

- **R-NOTIFICATIONS-17.** Without notification access, the center opens, shows no notification, says why, and offers one button that leads to the phone's setting for that access. Everything else in Vellum works.
- **R-NOTIFICATIONS-18.** In the state of R-NOTIFICATIONS-17 the center always adds how to allow restricted settings in Vellum's app info, for when the phone blocks the access because Vellum was installed from outside an app store, as home FRD-08 does. No known way tells that refusal from access never given.
- **R-NOTIFICATIONS-19.** When access is granted, the center shows the active notifications without a restart; when it is taken away, every notification leaves the center within 1 second and the center shows the state of R-NOTIFICATIONS-17.
- **R-NOTIFICATIONS-20.** When the phone stops sending notifications to Vellum while access is granted, the center shows none and says they are unavailable, until the phone sends them again.
- **R-NOTIFICATIONS-21.** Where the phone hides part of a notification from Vellum, such as a one-time code, the center shows only what the phone gives. Vellum never tries to recover the rest.
- **R-NOTIFICATIONS-22.** While the phone reports that Vellum's screen is being recorded or shared, each notification its app marks as private or secret shows the replacement version its app gives for such moments, or only the app's name when there is none.
- **R-NOTIFICATIONS-27.** A notification of an app the user has locked with the phone's app lock shows only the app's name. Whether the phone already hides its text from Vellum is not verified.
- **R-NOTIFICATIONS-23.** Vellum keeps no content of a notification after the notification is gone or after Vellum stops, and never writes it to storage or to logs (CC-2).
- **R-NOTIFICATIONS-24.** The center exists only over Vellum's home pages: it never appears over another app or on the lock screen, and Vellum asks for no access other than notification access to run it.
- **R-NOTIFICATIONS-25.** Every action done by a swipe or a long press here has another way for a screen reader user.

## Principles honored
- Principle 1 shapes R-NOTIFICATIONS-2, -3, -8, -9, -11 and -12: stacks by app, newest on top, Show Less, tap to open, touch and hold for actions, swipe left, clear all after a confirmation, as [View and respond to notifications](https://support.apple.com/guide/iphone/view-and-respond-to-notifications-iph6534c01bc/ios) and [the notifications article](https://support.apple.com/en-us/108781) state.
- Principle 2: this document fixes behavior only; the look is set in the UX documents.
- Principle 4: the center follows the finger as it opens and closes, and a swipe on a notification follows the finger and can be undone before release.
- Principle 5 shapes R-NOTIFICATIONS-1, -13, -15, -21 and -24: the system shade stays Android's and stays the reference; Vellum shows what the phone gives, removes what the phone removes, and never works around the phone's limits.

Apple's pages do not state: replying from a notification, swiping right, how ongoing activities show in Notification Center, what an empty center says, and a full swipe left. These follow the lead's knowledge of iOS, not verified on an iPhone.

Differences from iOS, each allowed by a decision or a non-goal:
- iOS keeps a history of older notifications; Vellum shows only active ones, so the center and the system shade always agree (D-10, principle 5).
- iOS offers to turn an app's notifications off from Options; here that is in the phone's settings (R-NOTIFICATIONS-14).
- Ongoing notifications show as notifications above the stacks, not as iOS Live Activities (R-NOTIFICATIONS-5).
- Some apps on iOS stack by topic or thread; Vellum stacks by app only (D-11).
- iOS lets the user choose how notifications display, as Count, Stack or List ([the notifications article](https://support.apple.com/en-us/108781)); Vellum has stacks only (D-11).
- iOS can let notifications show while the screen is shared, which the lead knows but Apple's pages read do not state; Vellum follows each app's privacy mark while recording or sharing (R-NOTIFICATIONS-22).
- iOS mute has no counterpart here: Options leads to the phone's notification settings for the app (Q-2).

## Non-goals
- Notifications anywhere but Vellum's home pages: inside other apps, on the lock screen and in pop-up alerts, which stay the phone's (D-10).
- Quick settings, Do Not Disturb and Focus settings, and an app's notification settings, which stay in the phone.
- A history of notifications already gone, notification summaries written by Vellum, a scheduled summary, and priority sorting.
- Turning an app's notifications off, or changing their sound, from Vellum.
- Badges: counting, which notifications count, and the badge setting per app belong to the home slice ([FRD-05](../home/frd/FRD-05-badges.md)).
- Stacks by topic or conversation inside one app.

## Dependencies
- The home slice: the swipe that opens the center and the way going home and back close it ([FRD-01](../home/frd/FRD-01-pages-and-dock.md)), and badges ([FRD-05](../home/frd/FRD-05-badges.md)), which read the same notifications and must agree with the center (R-NOTIFICATIONS-15).
- D-35: badges leave out ongoing notifications and media controls, so an app's badge counts its stack and not the notifications of R-NOTIFICATIONS-5, which sit apart.
- The phone: notification access granted by the user, and its rules on what Vellum may read, dismiss and snooze, among them content it hides (one-time codes), notifications that cannot be dismissed (calls, those a company's device policy keeps), work notifications a company can block, the extra step it asks for apps installed from outside an app store, whether it reports that the screen is recorded or shared, and its app lock.

## Success criteria
- During the 14 days in PRODUCT section 8, the owner reports 0 cases of a notification that shows in the system shade but not in the center, or the other way, private space apart.
- During the same 14 days, the owner reports 0 dismissed notifications that came back without their app posting them again.
- Opening and closing the center, and scrolling it with 50 notifications, run at 120 Hz with under 1% janky frames on the Pixel 9 Pro XL.

## Open questions
- Q-1 (Owner: D-11 says a swipe left dismisses, while iOS, which D-22 makes the rule, shows Clear and Options first; only the owner can choose between his own decisions). How does a swipe left on a notification or a stack behave? Recommendation: as on iOS, a partial swipe left shows Clear and Options (Clear All on a stack), and a full swipe left clears at once, so D-11's quick dismiss stays. Apple's pages state the first part only.
- Q-2 (Owner: a new behavior that differs from iOS needs his decision). What does Options offer in place of iOS's mute for an hour or for today, which a launcher cannot do? Recommendation: leave mute out; Options leads to the phone's notification settings for that app (R-NOTIFICATIONS-14). Snooze is no substitute: it hides what is there, and new notifications of the app still ring.
