# PhotoStudio

PhotoStudio is a small Android app for editing photos and making collages, written in Kotlin with Jetpack Compose. It's a modern rewrite of a photo editor idea I first built in Java with XML layouts, rebuilt from scratch with a cleaner structure: a ViewModel holding screen state, coroutines for image work, and the Android Photo Picker instead of storage permissions.

The editing maths (cropping, rotation, brightness, collage layouts) is kept separate from the Android code, so it is covered by unit tests.

## Features
- Pick a photo with the Android Photo Picker (no storage permission needed)
- Crop to a ratio (1:1, 4:3, 3:4, 16:9), centred
- Rotate in 90 degree steps, and straighten by up to 45 degrees either way
- Brightness slider and colour filters
- Frames (white, black, gold)
- Emoji stickers and a text caption, both draggable
- Save the result to Pictures/PhotoStudio
- Collage: pick 2 to 6 photos, choose a layout, spacing, rounded corners, background colour and canvas shape

## Design
- `EditorViewModel` holds the screen state as a `StateFlow`, so edits survive screen rotation
- Decoding and saving run off the main thread with coroutines
- Large photos are scaled to 2048 px on the longest side
- The preview and the saved file use the same `drawEdit` function, so they match
- The maths (crop box, rotation scale, brightness, picking a sticker) lives in `EditorMath.kt` with no Android classes, so it is covered by plain unit tests

## Run
Open the folder in Android Studio and run the `app` configuration (Android 10 or later).

## Test
- Unit tests: right-click `app/src/test` in Android Studio and choose Run Tests (or `./gradlew test`)
- Manual checklist: see below

### Manual checklist
1. Choose a photo: it appears; the filters, Light, Crop, Frame, Stickers and Text tabs work.
2. Crop 1:1 on a landscape photo: it becomes square, cut from the sides.
3. Rotate 90: a landscape photo becomes portrait. Do it four times to return to the start.
4. Straighten: tilt either way, and no empty corners appear.
5. Brightness: darker to the left, brighter to the right, and it works together with filters.
6. Frame: border drawn on all four edges, after crop and rotation.
7. Stickers: add several, drag each one, remove the last one.
8. Save, then check Pictures/PhotoStudio in the Photos app: the saved picture should match the preview.
9. Turn the phone sideways: edits stay.

### Collage checklist
1. From the home screen choose Make a collage, then pick 2 photos: layouts for two photos appear.
2. Pick 6 photos: 3 by 2 and 2 by 3 layouts appear. Try each layout.
3. Pick only 1 photo: you see "Pick at least 2 photos".
4. Spacing 0: photos touch. Move it up: gaps appear, also at the outer edge.
5. Rounded corners, background colours and Portrait/Landscape shapes change the preview.
6. Shuffle photos changes which photo sits in which cell.
7. Save, then check Pictures/PhotoStudio: the image matches the preview.
8. Press back from the collage screen: you return to the home screen.

## ScreenShots	

| Home | Editor-Add Stickers  | Collage-Styleing  | Collage-Result | 
|------|--------|---------|----------|
| <img src="screenshoots/mainscreen.jpg" width="240" alt="Home screen"> | <img src="screenshoots/addstickers.jpg" width="240" alt="Editing a photo with a filter, frame and stickers"> | <img src="screenshoots/collagestyling.jpg" width="240" alt="Editing a two-photos collage with spacing and round corners "> |<img src="screenshoots/collageresult.jpg" width="240" alt="A two-photos collage"> |

## Ideas for later
Draggable crop box, pinch to resize stickers, undo, drag to move a photo inside its collage cell, tap two cells to swap them, keeping edits after the system closes the app.
