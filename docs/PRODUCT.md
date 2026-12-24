# Vellum: product overview

Status: Approved (2026-12-21)
Approval: content RCsQnGCRqUxn

## Summary

Vellum is an Android launcher that works like the iPhone home screen and looks like itself. It is built first for its owner's Pixel 9 Pro XL and will be open source later. The rules that matter most: every behavior copies iOS and nothing is reinvented; there is no app drawer, the App Library is the last page; the look is Vellum's own, never a copy of Apple's.

Last change: 2026-12-24, search, badges, widgets and wallpaper brought up to the owner's decisions since the approval (D-35, D-38, D-45, D-46)

Decisions not yet absorbed: [DECISIONS.md](DECISIONS.md). Terms: [GLOSSARY.md](GLOSSARY.md).

## 1. Problem

The owner wants the iOS home screen model on Android: apps arranged by hand on swipeable pages, folders only when he makes them, every app also in an App Library at the end, and notifications grouped in stacks. On 2026-12-21 he said that no Android launcher he knows comes close. His current Pixel Launcher puts all apps in a scrolling drawer, which he does not want. How many other Android users want the same is unknown and stays unknown until the project is public.

## 2. Product

Three parts, reached by gestures from the home pages:

```mermaid
flowchart LR
  N[Notification center] -- swipe down from top left --> H[Home pages]
  H -- swipe left --> H2[More home pages] -- swipe left --> L[App Library]
  H -- swipe down mid-screen --> S[Search]
  H -- long press --> E[Edit mode]
```

Design references: the clickable prototype in [design/](design/README.md) and the decisions in [DECISIONS.md](DECISIONS.md).

## 3. Users

- **Owner:** an Android user on a Pixel 9 Pro XL who likes the iPhone home screen and wants it on his phone, every day.
- **Open source users (later):** Android users who want the same model; they install from the public repository.

## 4. Principles

1. **Behavior follows iOS.** Where iOS has an answer (folders, removing an app, the App Library, notification stacks), Vellum does the same. A new behavior needs an owner decision.
2. **The look is Vellum's own.** Structure and physics come from iOS; materials, colors and type do not. Imitated Apple visuals read as a cheap copy and are a trademark risk for an open source project.
3. **No app drawer.** Every app lives on a home page or, when removed from there, only in the App Library.
4. **It must feel fluid.** Motion follows the finger, uses springs and can be interrupted, at the display's refresh rate.
5. **Fight the system as little as possible.** Vellum uses only what Android lets a launcher do; where Android owns a surface (system shade, quick settings, lock screen), Vellum leaves it alone.

## 5. Use cases

| ID | Name | Description |
|---|---|---|
| UC-1 | Open an app | The user taps an icon on a home page, in the dock, in a folder or in the App Library and the app opens. |
| UC-2 | Arrange the home pages | The user long-presses to enter edit mode, moves icons between pages, makes and names folders. |
| UC-3 | Remove an app | In edit mode the user taps the minus badge and picks Delete app, Remove from Home Screen, or Cancel. |
| UC-4 | Find an app in the App Library | The user reaches the last page and finds the app by category, or by the A to Z list behind the search field. |
| UC-5 | Search from home | The user swipes down mid-screen, types, and gets matching apps, contacts once the user turns them on in the settings and grants access to them, the result of a calculation, and a web search. |
| UC-6 | Act on notifications | On home, the user swipes down from the top left, reads notifications stacked by app, opens, dismisses or replies to them. |
| UC-7 | See unread counts | An icon shows the number of its app's active notifications, without what is in progress or the playback controls of music and video, and the user can turn the numbers off. |
| UC-8 | Use widgets | The user adds a widget an app offers, or the Clock or Calendar widget, stacks widgets of the same size, and keeps more on a page of widgets left of the first home page. |
| UC-9 | Choose the wallpaper | The user picks a photo inside Vellum and it becomes the background of the home pages, blurred under the glass, and the phone's home wallpaper. |

## 6. Scope

In this version: home pages, dock, edit mode, folders, App Library, search, notification center on home, badges, widgets, a wallpaper picked inside Vellum. The wallpaper picker is a first step: the goal is to use the system wallpaper directly once Android allows it. Out: quick settings, the lock screen, notifications inside other apps (the system shade stays), themes, backup of the layout, Android versions before 17 QPR2.

## 7. Slice map

| Slice | Folder | Covers | Use cases |
|---|---|---|---|
| home | `docs/home/` (planned) | Home pages, dock, edit mode, folders, removing apps, badges, widgets, wallpaper | UC-1, UC-2, UC-3, UC-7, UC-8, UC-9 |
| library | `docs/library/` (planned) | App Library and search | UC-4, UC-5 |
| notifications | `docs/notifications/` (planned) | Notification center on home | UC-6 |

## 8. Success criteria

- The owner keeps Vellum as his default launcher for 14 days in a row without switching back.
- Page swipes and app opens run at 120 Hz on the Pixel 9 Pro XL with under 1% janky frames.

## 9. Constraints and facts

| Fact | Effect | Verified |
|---|---|---|
| A launcher cannot replace the system shade or quick settings | Vellum shows its own notification center only on its home pages | Owner decision D-10, 2026-12-21; platform limit known to the lead |
| A launcher can read active notifications once the user grants notification access | Notification center and badges need that one permission | Android notification listener API (lead) |
| Android icons are adaptive, in layers | Vellum masks each app's original icon to its own shape | Android 8.0+ adaptive icons (lead) |
| Apps may declare a category | The App Library groups apps without user work | Android 8.0+ app category field (lead) |
| From Android 14, reading the system wallpaper throws a security error unless the app holds access to all files; the reference names no exemption for launchers | Vellum can show the system wallpaper behind its pages but cannot read it to blur it | [WallpaperManager reference](https://developer.android.com/reference/android/app/WallpaperManager), read 2026-12-21 |
| Vellum runs on Android 17 QPR2 and later only | No work for older versions; fewer phones can install it once it is public | Decisions D-18 and D-19, 2026-12-21 |
| Android 17 QPR2 (December 2026, on Pixel 6a and later) lets an app blur what is drawn behind one of its own elements; the reference does not say whether that includes the system wallpaper | Glass can use the system's own blur if Vellum draws the wallpaper itself | [QPR2 announcement](https://developer.android.com/blog/posts/android-17-qpr-2-is-live-in-aosp) and [RenderNode reference](https://developer.android.com/reference/android/graphics/RenderNode), read 2026-12-21 |
| Target phone: Pixel 9 Pro XL, 120 Hz display | Motion budget in section 8 | Owner, 2026-12-21 |

## 10. Open questions

None.
