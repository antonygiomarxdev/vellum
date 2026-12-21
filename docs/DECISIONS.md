# Decisions

The inbox of decisions not yet absorbed into the document they govern. A decision is done when that document says it; then it moves to `decisions/YYYY-MM.md`. Owner decisions are D-n, the lead's design calls L-n. This file stays under its line cap.

| ID | Date | Decision | Goes into |
|---|---|---|---|
| D-2 | 2026-12-21 | Paper and parchment looks are dropped; the illustrations are not part of the interface. | docs/home/ux/ (planned) |
| D-3 | 2026-12-21 | Materials: widgets and dock in dark matte glass (fill rgba(22,18,15,0.36), blur 40 px, 0.5 px border, radius 28 px, no shine); buttons and fields in light glass like iOS 26 (capsules and circles); one accent, #FF8A5B; Geist type; original app icons, with the size and outline of D-39. Names are no longer off by default (D-38). | docs/home/ux/ (planned) |
| D-5 | 2026-12-21 | Home pages hold every app, arranged by hand. Nothing groups itself. Dropping one app on another makes a folder with a name suggested from the category; the user can rename it. | docs/home/frd/ (planned) |
| D-6 | 2026-12-21 | Tapping the minus badge asks: Delete app (uninstalls), Remove from Home Screen (stays in the App Library), Cancel. | docs/home/frd/ (planned) |
| D-7 | 2026-12-21 | The App Library is automatic: categories from each app's declared category, Suggestions and Recently Added on top; nothing there is edited. Tapping its search field shows an A to Z list with a side index. | docs/library/PRD.md (planned) |
| D-8 | 2026-12-21 | A new app goes to the last home page and to the App Library; a setting sends new apps only to the App Library. | docs/home/frd/ (planned) |
| D-10 | 2026-12-21 | Notifications are hybrid: Vellum's own center only on its home pages; inside other apps the system shade stays. Vellum asks only for notification access, never for an accessibility service. Quick settings stay Android's. | docs/notifications/PRD.md (planned) |
| D-11 | 2026-12-21 | Notifications stack by app; tap opens the app, a full swipe left dismisses (a partial one shows Clear and Options, D-38), long press shows the app's actions and quick reply. | docs/notifications/PRD.md (planned) |
| D-12 | 2026-12-21 | Icons show a number badge with the app's active notification count. | docs/home/frd/ (planned) |
| D-13 | 2026-12-21 | Widgets: the ones each app declares, plus Vellum's own Clock and Calendar only; widgets of the same size form a widget stack, swiped as on iOS. | docs/home/frd/ (planned) |
| D-14 | 2026-12-21 | Home grid: 4 columns by 6 rows, dock of 4. | docs/home/ux/ (planned) |
| D-16 | 2026-12-21 | Built in Kotlin with Jetpack Compose; GitHub Actions builds the APK on every change. | docs/tp/TP.md (planned) |
| D-38 | 2026-12-21 | Where iOS has an answer, Vellum copies it and the lead does not ask. The owner said it about five questions, so: names show under the icons and go away with large icons; no undo in edit mode; search finds contacts and calculates; a page of widgets sits left of the first page; what is ongoing stays with the phone's status bar (B-13). By the same rule the lead settled four more: private space at the bottom of the App Library, Google for the web search, Clear and Options on a partial swipe, and no mute. | docs/PRODUCT.md: UC-5 (contacts, calculations), UC-7 (without what is in progress), UC-8 (the page of widgets). It is approved, so the owner approves it again |
| D-39 | 2026-12-21 | The size and outline of the icons, the space between them and the dock are those of iOS, measured and kept in proportion to the screen. Materials, colors and type stay Vellum's own (principle 2). | [home FRD-12](home/frd/FRD-12-names-and-icon-size.md), RULE-5 |
| L-1 | 2026-12-21 | Documents, code and commits are in English, because the project will be open source. | docs/CROSS-CUTTING.md |
| L-2 | 2026-12-21 | Build in five stages, each ending in an installable APK: base home, arranging, App Library, notifications, widgets. | docs/tp/TP.md (planned) |
| L-3 | 2026-12-21 | The wallpaper comes from one replaceable source, so moving from the picked photo to the system wallpaper (D-20) changes no screen. | docs/tp/TP.md (planned) |
| L-7 | 2026-12-21 | Every release is signed with one permanent key, kept outside the repository and backed up by the owner: Android refuses an update signed with another one, and uninstalling loses the layout (R-HOME-25). | docs/tp/TP.md (planned) |
| L-8 | 2026-12-21 | Before the technical proposal closes, a throwaway test app answers on the owner's phone what the documents cannot: the movement back to the icon, the phone's wallpaper showing behind, and opening quick settings (D-37). The owner said yes on 2026-12-21, also to counting the apps without a category (totals only), and confirmed that his phone offers separate panels for notifications and quick settings. The app lives on the branch `spike/home-motion`, never merged. | docs/tp/TP.md (planned) |
