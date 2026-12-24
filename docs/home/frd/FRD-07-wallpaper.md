# FRD-07: Wallpaper

Status: Draft

## Summary

The user picks one photo inside Vellum and it becomes the background of every home page, blurred under the glass. Vellum sees only the photo picked, never the whole collection, and keeps its own copy, so deleting the original changes nothing. The same picture becomes the phone's own home wallpaper, so nothing changes behind an app that closes; the lock screen keeps its own. Until a photo is picked, Vellum shows a background of its own. A photo that cannot be used leaves the wallpaper as it was and says so.

Last change: 2026-12-24, the built-in background, black marks and a damaged copy in a safe start; before, the photo as the phone's home wallpaper (D-46)

One feature of the [home PRD](../PRD.md). No technology names. Every row has an id; tests, specs and review findings cite the ids.

## Why
[REQ-1](../../requests/REQ-1-ios-home-on-android.md).

## Requirements covered
R-HOME-19, R-HOME-28.

## Behavior
Words used below. The **photo picker** is the phone's own screen for choosing photos. The **preview** shows the chosen photo as RULE-3 cuts it, with the open page over it as it looks outside edit mode, and the dock where that page has one, which answer to no touch, and on the glass "Set wallpaper", "Cancel" and a line that says it changes the phone's home wallpaper too. The **phone's wallpaper** is the one the phone keeps for its home screen, apart from that of the lock screen; the phone shows it behind an app that opens or closes. The **built-in background** is the one Vellum brings: [this drawing](../../design/built-in-background.jpg), the one the owner saw in the trial on the phone. RULE-3, RULE-4 and RULE-10 treat it as a photo. The **glass** is the material of the dock and of Vellum's own widgets (D-3).

| ID | Pattern | Requirement |
|---|---|---|
| FR-HOME-07-1 | WHEN | WHEN the user chooses "Wallpaper" in edit mode, the system shall open the photo picker for one photo. |
| FR-HOME-07-2 | WHEN | WHEN the user chooses a photo, the system shall show its preview. |
| FR-HOME-07-3 | WHEN | WHEN the user confirms the preview, the system shall show that photo behind every home page. |
| FR-HOME-07-4 | IF | IF the user leaves the photo picker or the preview without confirming THEN the system shall keep the wallpaper it had. |
| FR-HOME-07-5 | always | The system shall show the wallpaper as RULE-3 says, still while the pages move. |
| FR-HOME-07-6 | always | The system shall show under the glass the part of the wallpaper behind it, blurred. |
| FR-HOME-07-7 | WHILE | WHILE no photo has been set, the system shall show the built-in background. |
| FR-HOME-07-8 | WHEN | WHEN the user sets a photo, the system shall keep its own copy and delete the copy of the photo before it. |
| FR-HOME-07-9 | IF | IF the chosen photo cannot be read THEN the system shall keep the wallpaper it had and say so. |
| FR-HOME-07-10 | IF | IF the phone has no room for the copy THEN the system shall keep the wallpaper it had and say so. |
| FR-HOME-07-11 | IF | IF the kept copy is damaged when Vellum starts THEN the system shall show the built-in background and say so. |
| FR-HOME-07-12 | always | The system shall show the status bar, the page indicator and any text straight on the wallpaper light or dark, as RULE-10 says. |
| FR-HOME-07-13 | WHEN | WHEN a photo has been set in Vellum, the system shall set the same picture as the phone's wallpaper, as RULE-11 says. |

## Rules and examples

| Rule | Text | Covers |
|---|---|---|
| RULE-1 | Vellum asks for no access to photos and can read only the photo picked. The photo picker offers photos, not videos, and one at a time; photos the user keeps online are included when the phone offers them. | FR-HOME-07-1 |
| RULE-2 | Nothing changes until the user confirms. Going back, going home, "Cancel" or a restart before that leaves the wallpaper as it was. Going home from the preview, a screen of Vellum's own, closes only the preview. When Vellum stops being in front while the preview is open, the preview closes and edit mode ends (FRD-01 RULE-8). If the phone stopped Vellum to free memory while the photo picker was open, the preview of the photo picked still shows, and edit mode is off after it, or after going back without choosing. In every other case edit mode is on after the preview closes and after going back from the photo picker, and off after going home from the photo picker (FRD-02 RULE-2) or a restart. The preview opens at once after the pick; until the whole photo is there it shows a sign of progress and "Cancel", and "Set wallpaper" cannot be tapped. | FR-HOME-07-2, FR-HOME-07-3, FR-HOME-07-4 |
| RULE-3 | The photo keeps its proportions, fills the whole screen, status bar and dock included, and is centered; what does not fit is cut equally on both sides. It is shown the way up the phone's photo app shows it. A smaller photo is enlarged, a moving one shows its first picture, or its still one when it has it, and transparent parts show black. | FR-HOME-07-2, FR-HOME-07-5 |
| RULE-4 | The glass blurs only the wallpaper, never the apps or widgets near it, and changes at the same moment as the wallpaper. | FR-HOME-07-6 |
| RULE-5 | Before the first photo, after RULE-9 and during a safe start (FRD-09), the built-in background is shown, and never otherwise. Vellum never shows the phone's wallpaper on its pages, and a change of it made elsewhere changes nothing in Vellum. Only setting a photo changes the phone's wallpaper: the built-in background never does. | FR-HOME-07-7 |
| RULE-6 | The wallpaper is Vellum's own copy. Editing, moving or deleting the original, losing the connection or restarting changes nothing. | FR-HOME-07-8 |
| RULE-7 | If the photo cannot be read, or the phone has no room for it, a message says which of the two, and the wallpaper stays. The user can pick again at once. | FR-HOME-07-9, FR-HOME-07-10 |
| RULE-8 | No photo is too large or too small. The copy is reduced to what the screen can show at its highest resolution. | FR-HOME-07-3, FR-HOME-07-8 |
| RULE-9 | Setting a photo is all or nothing: if the phone stops in the middle, the old photo or the new one is whole. If the kept copy is damaged anyway, a message is shown once, after "Try again" if the start is a safe start, and the built-in background stays until the user picks a photo. | FR-HOME-07-8, FR-HOME-07-11 |
| RULE-10 | What sits straight on the wallpaper is white or black, #FFFFFF or #000000: the one that reaches the contrast of QC-8 over the larger share of the part of the photo behind it, and white on a tie. The top of the screen and the bottom decide apart, so one can be light and the other dark. The names of a page (FRD-12) share one color, decided by the part of the photo behind its places; the widget page uses that of the home pages. If the chosen color does not reach the contrast of QC-8 against every part of the photo behind what shares it, a soft shade goes between, light under black and dark under white. The glass of the dock, of Vellum's widgets and of Vellum's buttons over the wallpaper (D-3) gets darker, only as far as its white text needs to reach that contrast. | FR-HOME-07-12 |
| RULE-11 | The phone's wallpaper gets the picture as Vellum shows it, cut the same and with the shades of the status bar and the page indicator (that of the names comes and goes with them), and replaces what was there, a moving one included; Vellum cannot bring the old one back. The lock screen looks as before. It is set after Vellum's own: if the phone stops in between, Vellum sets it at its next start that is not a safe start. If the phone refuses it, the photo stays as Vellum's wallpaper, with a message, and Vellum does not try again until the user sets another photo. | FR-HOME-07-13 |

In the examples the screen is 400 wide and 900 high, and the phone's language is English unless an example says otherwise.

| Example | Rule | Kind | Given | When | Then |
|---|---|---|---|---|---|
| EX-1 | RULE-1 | positive | The phone has 500 photos; Vellum holds no access to them | The user chooses "Wallpaper" and picks Beach | The phone asked for no permission, Vellum can read Beach, and it cannot read the other 499 |
| EX-2 | RULE-1 | negative | The phone has 10 photos and 3 videos | The user opens the photo picker | The 10 photos can be chosen, only one at a time, and the 3 videos cannot |
| EX-3 | RULE-2 | positive | The built-in background is shown and page 2 is open in edit mode | The user picks Beach and taps "Set wallpaper" | Beach is behind every home page, page 2 is open and edit mode is on |
| EX-4 | RULE-2 | negative | Beach is the wallpaper and the preview shows Forest | The user taps "Cancel" (in Spanish, "Cancelar"), goes back or goes home | The preview is closed, Beach is the wallpaper and edit mode is on, on the same page |
| EX-5 | RULE-2 | negative | Beach is the wallpaper and the photo picker is open | The user goes back or goes home without choosing | Beach is the wallpaper and no message is shown; edit mode is on after going back and off after going home |
| EX-6 | RULE-2 | boundary | Beach is the wallpaper and the preview shows Forest | The phone restarts | Beach is the wallpaper and no preview is open |
| EX-7 | RULE-3 | positive | Beach is 4000 wide and 3000 high | The user sets it | It is shown 1200 by 900, with 400 cut on the left and 400 on the right |
| EX-8 | RULE-3 | boundary | Tower is 400 wide and 1000 high | The user sets it | It is shown 400 by 1000, with 50 cut at the top and 50 at the bottom |
| EX-9 | RULE-3 | boundary | Beach was taken with the phone on its side and the photo app shows it upright | The user sets it | It is upright |
| EX-10 | RULE-3 | negative | Beach is the wallpaper and page 1 of 3 is open | The user drags left by 200 | The page moves by 200 and Beach does not move |
| EX-11 | RULE-4 | positive | A photo is red in its top half and blue in its bottom half | The user sets it | The glass of the dock shows blue and the glass of a Clock widget at the top shows red, both blurred |
| EX-12 | RULE-4 | negative | A white app icon is beside a Clock widget; the wallpaper is all blue | The user looks at the page | The glass of the Clock shows no white |
| EX-13 | RULE-5 | positive | Vellum starts for the first time and the phone's own wallpaper is Lake | The user looks at page 1 | The built-in background is shown, not Lake, and the glass blurs it |
| EX-14 | RULE-5 | negative | Beach is the wallpaper in Vellum | The user changes the phone's own wallpaper to Lake | Vellum still shows Beach |
| EX-15 | RULE-6 | positive | Beach is the wallpaper | The user deletes Beach from the phone and restarts it | Vellum shows Beach, on page 1 |
| EX-16 | RULE-6 | boundary | Beach is the wallpaper | The user makes Beach black and white in the photo app | Vellum shows Beach in color, as it was picked |
| EX-17 | RULE-6 | positive | Beach is the wallpaper | The user sets Forest | Forest is behind every home page and Vellum keeps no copy of Beach |
| EX-18 | RULE-7 | negative | Beach is the wallpaper; the file of Broken is damaged | The user picks Broken | Beach stays, no preview is open, and it says "Can't use this photo. Try another one." (in Spanish, "No se puede usar esta foto. Prueba con otra.") |
| EX-19 | RULE-7 | negative | The built-in background is shown; Forest is kept online and there is no connection | The user picks Forest | The built-in background stays, with the message of EX-18 |
| EX-20 | RULE-7 | boundary | Beach is the wallpaper; the preview shows Forest and the phone has no free space | The user taps "Set wallpaper" | Beach stays, with "Not enough space to save this photo" (in Spanish, "No hay espacio para guardar esta foto") |
| EX-21 | RULE-7 | positive | The message of EX-18 is on screen | The user chooses "Wallpaper" again and sets Forest | Forest is the wallpaper |
| EX-22 | RULE-8 | positive | Huge is 16320 wide and 12240 high | The user sets it | Huge is the wallpaper and Vellum did not stop |
| EX-23 | RULE-8 | boundary | Panorama is 30000 wide and 3000 high | The user sets it | It is shown 9000 by 900, with 4300 cut on each side |
| EX-24 | RULE-8 | boundary | Tiny is 40 wide and 90 high | The user sets it | It is shown 400 by 900, and no message is shown |
| EX-25 | RULE-9 | positive | Beach is the wallpaper | The user confirms Forest and the phone loses power at that moment | After the start the wallpaper is Beach or Forest, whole |
| EX-26 | RULE-9 | negative | The kept copy of Beach is damaged | Vellum starts, twice | The built-in background is shown both times; the first time with "Your wallpaper could not be recovered" (in Spanish, "No se pudo recuperar tu fondo de pantalla"), and apps, folders and widgets are in their places |
| EX-27 | RULE-10 | positive | A photo is all white | The user sets it | The clock of the status bar and the page indicator are black |
| EX-28 | RULE-10 | boundary | A photo is white in its top half and black in its bottom half | The user sets it | The status bar is black and the page indicator is white |
| EX-29 | RULE-10 | negative | A photo is all black | The user sets it | No mark or text straight on it is black |
| EX-30 | RULE-11 | positive | The phone's wallpaper and its lock screen both show Lake | The user sets Beach, opens Maps and goes home | Beach shows behind Maps while it closes, with no change of picture, and the lock screen still shows Lake |
| EX-31 | RULE-11 | negative | The phone's wallpaper is Lake and the preview shows Beach | The user taps "Cancel" | The phone's wallpaper is still Lake |
| EX-32 | RULE-11 | boundary | Beach has just become Vellum's wallpaper and the phone's is still Lake | The phone loses power, and Vellum starts | The phone's wallpaper is Beach |
| EX-33 | RULE-11 | negative | The phone does not let any app change its wallpaper | The user sets Beach | Beach is behind every home page, with "The phone's own wallpaper could not be changed" (in Spanish, "No se pudo cambiar el fondo del teléfono") |
| EX-34 | RULE-10 | boundary | A photo is white in its left half and black in its right half | The user sets it | The clock and the icons of the status bar share one color, and both can be read over a soft shade |
| EX-36 | RULE-10 | boundary | Behind the status bar a photo is black in 70% and white in 30% | The user sets it | The clock and the icons of the status bar are white, over a dark shade |
| EX-37 | RULE-10 | negative | A photo is all white and edit mode is on | The user looks at "Edit" and "Done" | Their text is white and can be read: their glass is darker than over a black photo |
| EX-35 | RULE-2 | boundary | Beach is the wallpaper; Forest is kept online and takes 20 seconds to arrive | The user picks Forest and goes home after 5 seconds | The preview had opened with a sign of progress; it closes, Beach stays, edit mode is on and nothing opens later |

## Decision table
What happens after the user chooses a photo.

| ID | Photo can be read | User confirms | Room for the copy | Result |
|---|---|---|---|---|
| DT-1 | no | any | any | No preview, or it closes if it was waiting for the photo; the wallpaper stays, with "Can't use this photo. Try another one." |
| DT-2 | yes | no | any | The wallpaper stays, with no message |
| DT-3 | yes | yes | no | The wallpaper stays, with "Not enough space to save this photo" |
| DT-4 | yes | yes | yes | The photo is the wallpaper, and RULE-11 follows |

## States
What is behind the home pages.

```mermaid
stateDiagram-v2
  state "Built-in background" as BuiltIn
  state "Preview" as Preview
  state "Picked photo" as Photo
  [*] --> BuiltIn: first start (ST-1)
  BuiltIn --> Preview: photo chosen (ST-2)
  Photo --> Preview: photo chosen (ST-2)
  Preview --> Photo: confirmed (ST-3)
  Preview --> BuiltIn: left (ST-4)
  Preview --> Photo: left (ST-4)
  Photo --> BuiltIn: kept copy damaged (ST-5)
```

| ID | Transition | Allowed |
|---|---|---|
| ST-1 | First start to the built-in background | Yes |
| ST-2 | Built-in background or picked photo to preview | Yes; it closes if the photo cannot be read |
| ST-3 | Preview to the new photo | Yes, only by confirming |
| ST-4 | Preview to the wallpaper there was before | Yes, by leaving it or when there is no room for the copy |
| ST-5 | Picked photo to the built-in background | Yes, only when the kept copy is damaged; a safe start shows it without a change of wallpaper |
| ST-6 | Picked photo to the built-in background because the original was deleted | No |

## Invariants
- INV-71: there is always a wallpaper: the built-in background or one whole photo.
- INV-72: Vellum never keeps more than one photo once a change is finished.

## Quality criteria

| ID | Characteristic (ISO/IEC 25010) | Criterion |
|---|---|---|
| QC-1 | Functional suitability | All 37 examples, 4 decision rows and 6 state rows pass in the automated run: 47 of 47. |
| QC-2 | Performance efficiency | A photo of 12 million points is behind the pages within 1 second of confirming, and 100 page swipes over it run at 120 Hz with under 1% janky frames, measured on the Pixel 9 Pro XL. |
| QC-3 | Compatibility | One photo of each kind the phone's own camera makes and one screenshot can be set: all of them checked on the Pixel 9 Pro XL. |
| QC-4 | Interaction capability | A screen reader user can open the picker, confirm and cancel, 3 of 3 checked by hand with the screen reader on. |
| QC-5 | Reliability | 20 changes to the photo of EX-22 in a row stop Vellum 0 times, and 100 forced stops during a change leave 0 damaged wallpapers. |
| QC-6 | Security | The feature asks the user for 0 permissions, and the kept copy holds 0 data about where the photo was taken, checked on the installed app. |
| QC-7 | Maintainability | n/a: the project-wide gates in CHECKS.md cover it. |
| QC-8 | Flexibility | Over the built-in background, an all white photo, an all black one and those of EX-34 and EX-36, text on the glass, that of Vellum's buttons included, and what RULE-10 names keep a contrast of at least 4.5 to 1, measured on screenshots. |
| QC-9 | Safety | With a damaged copy the phone app is on screen within 3 seconds of the start, measured in the EX-26 test. |

## Cross-cutting
- CC-1 applies: no access is asked for (RULE-1, QC-6).
- CC-2 n/a: this feature handles no notification content. The photo never leaves the phone.
- CC-3 applies: QC-4 and QC-8; with animations removed, the wallpaper changes without a transition.
- CC-4 applies: every text here exists in both languages; those not in the examples are "Wallpaper", "Set wallpaper" and "Your phone's home wallpaper changes too" ("Fondo de pantalla", "Usar como fondo", "También cambia el fondo de inicio del teléfono").
- CC-5 applies: QC-2 is the budget.
- CC-6 applies. Apple's pages, read again on 2026-12-21:
  - A photo of its own for the Home Screen, chosen and then confirmed: [Wallpaper](https://support.apple.com/guide/iphone/change-the-wallpaper-iph3d267104/ios) and [Change your wallpaper](https://support.apple.com/en-us/102638).
  - Not stated by Apple and not verified on an iPhone: filling and centering (RULE-3), the wallpaper staying still while pages move, keeping the photo after the original is deleted (RULE-6), what going home does in the preview (RULE-2), and light or dark marks (RULE-10).
  - Difference: iOS changes it in its settings, together with the lock screen; Vellum does it from edit mode and leaves the lock screen alone (D-46 and the PRD non-goals).
  - Seen on the owner's phone: with a wallpaper of Vellum's own only, the picture changes each time an app closes ([phone trial](../../research/2026-12-21-phone-trial.md)). Not verified there: that the lock screen keeps its picture when both shared one.
  - Difference: iOS also offers colors, emoji, sets of photos that change and a blur of the whole wallpaper, and lets the user frame the photo with two fingers (this last one from the lead's knowledge). Vellum leaves them for later (D-36).
  - From Android: the photo picker needs no permission, gives only what is picked, and its access ends when the phone restarts unless kept, which is why Vellum makes a copy ([photo picker](https://developer.android.com/training/data-storage/shared/photo-picker/standard)).

## Information
Vellum's copy of the photo, reduced to the screen, or nothing when the built-in background is shown, and whether the phone's wallpaper is still to be set. Not kept: the original's name, place, date or address.

## Open questions
None.

## Acceptance criteria
Generated from the examples, decision table and states; never edited by hand.

- **AC-1** (EX-1): Given The phone has 500 photos; Vellum holds no access to them, when The user chooses "Wallpaper" and picks Beach, then The phone asked for no permission, Vellum can read Beach, and it cannot read the other 499.
- **AC-2** (EX-2): Given The phone has 10 photos and 3 videos, when The user opens the photo picker, then The 10 photos can be chosen, only one at a time, and the 3 videos cannot.
- **AC-3** (EX-3): Given The built-in background is shown and page 2 is open in edit mode, when The user picks Beach and taps "Set wallpaper", then Beach is behind every home page, page 2 is open and edit mode is on.
- **AC-4** (EX-4): Given Beach is the wallpaper and the preview shows Forest, when The user taps "Cancel" (in Spanish, "Cancelar"), goes back or goes home, then The preview is closed, Beach is the wallpaper and edit mode is on, on the same page.
- **AC-5** (EX-5): Given Beach is the wallpaper and the photo picker is open, when The user goes back or goes home without choosing, then Beach is the wallpaper and no message is shown; edit mode is on after going back and off after going home.
- **AC-6** (EX-6): Given Beach is the wallpaper and the preview shows Forest, when The phone restarts, then Beach is the wallpaper and no preview is open.
- **AC-7** (EX-7): Given Beach is 4000 wide and 3000 high, when The user sets it, then It is shown 1200 by 900, with 400 cut on the left and 400 on the right.
- **AC-8** (EX-8): Given Tower is 400 wide and 1000 high, when The user sets it, then It is shown 400 by 1000, with 50 cut at the top and 50 at the bottom.
- **AC-9** (EX-9): Given Beach was taken with the phone on its side and the photo app shows it upright, when The user sets it, then It is upright.
- **AC-10** (EX-10): Given Beach is the wallpaper and page 1 of 3 is open, when The user drags left by 200, then The page moves by 200 and Beach does not move.
- **AC-11** (EX-11): Given A photo is red in its top half and blue in its bottom half, when The user sets it, then The glass of the dock shows blue and the glass of a Clock widget at the top shows red, both blurred.
- **AC-12** (EX-12): Given A white app icon is beside a Clock widget; the wallpaper is all blue, when The user looks at the page, then The glass of the Clock shows no white.
- **AC-13** (EX-13): Given Vellum starts for the first time and the phone's own wallpaper is Lake, when The user looks at page 1, then The built-in background is shown, not Lake, and the glass blurs it.
- **AC-14** (EX-14): Given Beach is the wallpaper in Vellum, when The user changes the phone's own wallpaper to Lake, then Vellum still shows Beach.
- **AC-15** (EX-15): Given Beach is the wallpaper, when The user deletes Beach from the phone and restarts it, then Vellum shows Beach, on page 1.
- **AC-16** (EX-16): Given Beach is the wallpaper, when The user makes Beach black and white in the photo app, then Vellum shows Beach in color, as it was picked.
- **AC-17** (EX-17): Given Beach is the wallpaper, when The user sets Forest, then Forest is behind every home page and Vellum keeps no copy of Beach.
- **AC-18** (EX-18): Given Beach is the wallpaper; the file of Broken is damaged, when The user picks Broken, then Beach stays, no preview is open, and it says "Can't use this photo. Try another one." (in Spanish, "No se puede usar esta foto. Prueba con otra.").
- **AC-19** (EX-19): Given The built-in background is shown; Forest is kept online and there is no connection, when The user picks Forest, then The built-in background stays, with the message of EX-18.
- **AC-20** (EX-20): Given Beach is the wallpaper; the preview shows Forest and the phone has no free space, when The user taps "Set wallpaper", then Beach stays, with "Not enough space to save this photo" (in Spanish, "No hay espacio para guardar esta foto").
- **AC-21** (EX-21): Given The message of EX-18 is on screen, when The user chooses "Wallpaper" again and sets Forest, then Forest is the wallpaper.
- **AC-22** (EX-22): Given Huge is 16320 wide and 12240 high, when The user sets it, then Huge is the wallpaper and Vellum did not stop.
- **AC-23** (EX-23): Given Panorama is 30000 wide and 3000 high, when The user sets it, then It is shown 9000 by 900, with 4300 cut on each side.
- **AC-24** (EX-24): Given Tiny is 40 wide and 90 high, when The user sets it, then It is shown 400 by 900, and no message is shown.
- **AC-25** (EX-25): Given Beach is the wallpaper, when The user confirms Forest and the phone loses power at that moment, then After the start the wallpaper is Beach or Forest, whole.
- **AC-26** (EX-26): Given The kept copy of Beach is damaged, when Vellum starts, twice, then The built-in background is shown both times; the first time with "Your wallpaper could not be recovered" (in Spanish, "No se pudo recuperar tu fondo de pantalla"), and apps, folders and widgets are in their places.
- **AC-27** (EX-27): Given A photo is all white, when The user sets it, then The clock of the status bar and the page indicator are black.
- **AC-28** (EX-28): Given A photo is white in its top half and black in its bottom half, when The user sets it, then The status bar is black and the page indicator is white.
- **AC-29** (EX-29): Given A photo is all black, when The user sets it, then No mark or text straight on it is black.
- **AC-30** (EX-30): Given The phone's wallpaper and its lock screen both show Lake, when The user sets Beach, opens Maps and goes home, then Beach shows behind Maps while it closes, with no change of picture, and the lock screen still shows Lake.
- **AC-31** (EX-31): Given The phone's wallpaper is Lake and the preview shows Beach, when The user taps "Cancel", then The phone's wallpaper is still Lake.
- **AC-32** (EX-32): Given Beach has just become Vellum's wallpaper and the phone's is still Lake, when The phone loses power, and Vellum starts, then The phone's wallpaper is Beach.
- **AC-33** (EX-33): Given The phone does not let any app change its wallpaper, when The user sets Beach, then Beach is behind every home page, with "The phone's own wallpaper could not be changed" (in Spanish, "No se pudo cambiar el fondo del teléfono").
- **AC-34** (EX-34): Given A photo is white in its left half and black in its right half, when The user sets it, then The clock and the icons of the status bar share one color, and both can be read over a soft shade.
- **AC-35** (EX-36): Given Behind the status bar a photo is black in 70% and white in 30%, when The user sets it, then The clock and the icons of the status bar are white, over a dark shade.
- **AC-36** (EX-37): Given A photo is all white and edit mode is on, when The user looks at "Edit" and "Done", then Their text is white and can be read: their glass is darker than over a black photo.
- **AC-37** (EX-35): Given Beach is the wallpaper; Forest is kept online and takes 20 seconds to arrive, when The user picks Forest and goes home after 5 seconds, then The preview had opened with a sign of progress; it closes, Beach stays, edit mode is on and nothing opens later.
- **AC-38** (DT-1): Given photo can be read: no, user confirms: any, room for the copy: any, then No preview, or it closes if it was waiting for the photo; the wallpaper stays, with "Can't use this photo. Try another one.".
- **AC-39** (DT-2): Given photo can be read: yes, user confirms: no, room for the copy: any, then The wallpaper stays, with no message.
- **AC-40** (DT-3): Given photo can be read: yes, user confirms: yes, room for the copy: no, then The wallpaper stays, with "Not enough space to save this photo".
- **AC-41** (DT-4): Given photo can be read: yes, user confirms: yes, room for the copy: yes, then The photo is the wallpaper, and RULE-11 follows.
- **AC-42** (ST-1): Given the transition First start to the built-in background, then allowed: Yes.
- **AC-43** (ST-2): Given the transition Built-in background or picked photo to preview, then allowed: Yes; it closes if the photo cannot be read.
- **AC-44** (ST-3): Given the transition Preview to the new photo, then allowed: Yes, only by confirming.
- **AC-45** (ST-4): Given the transition Preview to the wallpaper there was before, then allowed: Yes, by leaving it or when there is no room for the copy.
- **AC-46** (ST-5): Given the transition Picked photo to the built-in background, then allowed: Yes, only when the kept copy is damaged; a safe start shows it without a change of wallpaper.
- **AC-47** (ST-6): Given the transition Picked photo to the built-in background because the original was deleted, then allowed: No.
