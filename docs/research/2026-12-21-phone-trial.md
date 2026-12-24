# Trial on the owner's phone (L-8)

Measured on 2026-12-21 on a Pixel 9 Pro XL with Android 17 (build CP4A.261205.008.B2), with the throwaway app of the branch `spike/home-motion` at commit `3cb8164`, set as the home app for a few minutes and then uninstalled. All gestures were simulated over `adb`, and the home screen was simple: two pages of icons, no folders and no widgets.

| Question | Result |
|---|---|
| Does a page swipe keep 120 Hz? | 20 swipes, 832 frames, 0 janky (1 by the older count), refresh rate 120 Hz |
| Does the phone accept the position of the icon when going home? | Yes, 5 of 5 times with the green background and 2 of 2 with the phone's wallpaper |
| How does the return look? | The app shrinks towards the area of the icon and fades out before it reaches it. It does not land on the icon as on the iPhone. The test app showed the icon again about 0.4 seconds later than the rest |
| Is the return smooth? | 2 janky of 907 frames with the position sent, 3 of 1579 without it |
| What shows behind the app during the return? | The phone's own wallpaper, never the background of the home app. With a background of its own, the home screen then fades in over it, a visible change of picture. With the phone's wallpaper as the background, no change is seen |
| How does an app open? | Not from its icon, though the test app asked for it. It slid in from the side with its own background, and faded in with the phone's wallpaper |
| Can a home app open quick settings? | Yes. The panel that opened held the quick settings tiles and the brightness control |
| How many apps declare no category? | 15 of 94. Productivity 48, social 16, games 5, maps 3, audio 2, video 2, image 2, news 1, accessibility 0 |

Not measured: a finger instead of simulated gestures, a slow or cancelled gesture, an app whose icon is on another page or in a folder, opening apps with many frames counted, and battery.
