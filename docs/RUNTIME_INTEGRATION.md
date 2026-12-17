# Runtime integration status

## Native runtime

The project pins the open-source Butterscotch GameMaker: Studio runner as a Git submodule. The Android app project under `vendor/Butterscotch/src/android/frontend` contains the Kotlin launcher/import flow, Compose control editor, Android surface host, JNI bridge, and native GameMaker runtime.

The Android runtime importer copies a selected game folder or ZIP into private app storage and looks for a recognized WAD file (normally `data.win`) plus companion assets. This is the intended route for a legally obtained Undertale copy. The repository and CI artifact never contain Undertale's proprietary `data.win`, music, artwork, dialogue, or save data.

## Original game completeness

The original game's secrets, routes, battles, and endings are not authored into this Android project; they are part of the original GameMaker data supplied by the user. If the imported data is complete, the runtime can attempt to execute that content. This does not yet certify perfect compatibility. Butterscotch's GameMaker VM is still under active development and may have unsupported behavior. Android device testing is required before describing any ending or secret as verified.

## 10th Anniversary content

The official September 2025 event used a specially modified game build for its livestream. The complete modified build was not released as a regular downloadable edition. The official site links a separate web player for the bonus battles and publishes the event replays and related downloads. UNDERTALE Mobile therefore provides a direct launcher link for the official bonus battles instead of presenting them as a second full game.

## First playable verification checklist

- Import an owned full game folder/ZIP containing `data.win`, `.ogg` music, and the other sibling files.
- Confirm the game starts and renders correctly on Android 16 / ARM64.
- Confirm keyboard, mouse, and physical controller events reach the game.
- Confirm touch joystick and Z/X/C actions in exploration, menus, and combat.
- Verify audio playback, save/load, suspend/resume, and screen rotation.
- Complete route-specific testing (Neutral, True Pacifist, Genocide) and verify secrets and endings before claiming 1:1 parity.
