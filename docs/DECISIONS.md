# Decisions

The inbox of decisions not yet absorbed into the document they govern. A decision is done when that document says it; then it moves to `decisions/YYYY-MM.md`. Owner decisions are D-n, the lead's design calls L-n. This file stays under its line cap.

| ID | Date | Decision | Goes into |
|---|---|---|---|
| D-2 | 2026-12-21 | Paper and parchment looks are dropped; the illustrations are not part of the interface. | docs/home/ux/ (planned) |
| D-3 | 2026-12-21 | Materials: widgets and dock in dark matte glass (fill rgba(22,18,15,0.36), blur 40 px, 0.5 px border, radius 28 px, no shine); buttons and fields in light glass like iOS 26 (capsules and circles); one accent, #FF8A5B; Geist type; original app icons at 60 pt with a continuous corner of about 22%; labels off by default. | docs/home/ux/ (planned) |
| D-5 | 2026-12-21 | Home pages hold every app, arranged by hand. Nothing groups itself. Dropping one app on another makes a folder with a name suggested from the category; the user can rename it. | docs/home/frd/ (planned) |
| D-6 | 2026-12-21 | Tapping the minus badge asks: Delete app (uninstalls), Remove from Home Screen (stays in the App Library), Cancel. | docs/home/frd/ (planned) |
| D-7 | 2026-12-21 | The App Library is automatic: categories from each app's declared category, Suggestions and Recently Added on top; nothing there is edited. Tapping its search field shows an A to Z list with a side index. | docs/library/PRD.md (planned) |
| D-8 | 2026-12-21 | A new app goes to the last home page and to the App Library; a setting sends new apps only to the App Library. | docs/home/frd/ (planned) |
| D-10 | 2026-12-21 | Notifications are hybrid: Vellum's own center only on its home pages; inside other apps the system shade stays. Vellum asks only for notification access, never for an accessibility service. Quick settings stay Android's. | docs/notifications/PRD.md (planned) |
| D-11 | 2026-12-21 | Notifications stack by app; tap opens the app, swipe left dismisses, long press shows the app's actions and quick reply. | docs/notifications/PRD.md (planned) |
| D-12 | 2026-12-21 | Icons show a number badge with the app's active notification count. | docs/home/frd/ (planned) |
| D-13 | 2026-12-21 | Widgets: the ones each app declares, plus Vellum's own Clock and Calendar only; widgets of the same size form a widget stack, swiped as on iOS. | docs/home/frd/ (planned) |
| D-14 | 2026-12-21 | Home grid: 4 columns by 6 rows, dock of 4. | docs/home/ux/ (planned) |
| D-16 | 2026-12-21 | Built in Kotlin with Jetpack Compose; GitHub Actions builds the APK on every change. | docs/tp/TP.md (planned) |
| D-21 | 2026-12-21 | Git follows gitflow: work branches start from `develop` as `feature/<name>`, and `main` holds releases only. | CLAUDE.md |
| D-24 | 2026-12-21 | Branches follow releases, not initiatives. `feature/<topic>` is short, starts from `develop` and returns by pull request. `release/0.x` starts from `develop`, takes fixes only, is tried on the owner's phone, and goes to `main` and `develop`. `hotfix/0.x.y` starts from `main` and goes to both. Each version on `main` has a tag and its APK. Nobody pushes directly to `main` or `develop`; the owner merges. Releases 0.1 to 0.5 are the five stages of L-2; 1.0 follows 14 days of daily use. | CLAUDE.md |
| L-1 | 2026-12-21 | Documents, code and commits are in English, because the project will be open source. | docs/CROSS-CUTTING.md |
| L-2 | 2026-12-21 | Build in five stages, each ending in an installable APK: base home, arranging, App Library, notifications, widgets. | docs/tp/TP.md (planned) |
| L-3 | 2026-12-21 | The wallpaper comes from one replaceable source, so moving from the picked photo to the system wallpaper (D-20) changes no screen. | docs/tp/TP.md (planned) |
