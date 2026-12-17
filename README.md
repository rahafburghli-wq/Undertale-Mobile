# UNDERTALE Mobile

An unofficial Android launcher/port project built around the open-source **Butterscotch** GameMaker runtime.

## What is actually in the APK

The Android app now builds the native Butterscotch runner, rather than the old input-test screen. The runner is capable of loading GameMaker Studio game data on Android. Your own game files are imported locally; this repository and its APK do **not** contain Undertale's copyrighted game data.

**The APK is an engine/launcher, not a preloaded copy of Undertale.** To play the full original game, import the complete game folder or a ZIP made from a copy you are legally entitled to use. It should contain the main WAD file (normally `data.win`) and its sibling assets, including the music files. The importer can also detect supported GameMaker filenames such as `game.unx`, `game.ios`, and `game.droid`.

## Game choices

- **Original UNDERTALE:** use **Import Original UNDERTALE** and select the complete game folder or ZIP. Once imported, it appears in the game library. Its story, secrets, routes, battles, and endings come from the original game data you import; the app does not rewrite or replace them.
- **10th Anniversary bonus battles:** open **10th Anniversary Battles** to launch the official web player. This is the bonus battle content released on the official anniversary site, not a full alternate campaign.
- **10th Anniversary livestream build:** the special modified full-game build used for the September 20–21, 2025 livestream was not released as a normal complete Android/PC edition. The full stream replays and official bonus battles remain available from the official event page. If a separate compatible game-data build is ever supplied to you lawfully, it can be imported as another library entry, subject to runtime compatibility.

Official anniversary page: https://undertale.com/10/

## Controls

The runtime provides:
- Customizable touch controls. The default portrait layout uses a large lower-left joystick and diagonal Z/X/C buttons on the lower-right, with reduced opacity.
- A built-in gamepad layout editor for moving, resizing, changing opacity, adding/removing buttons, and changing their bindings.
- Physical keyboard and controller input, plus mouse-button controls supported by the runtime.

## Important compatibility note

Butterscotch is an independent re-implementation of the GameMaker runner. Its documentation warns that compatibility is still a work in progress and that some games may have runner-specific quirks. A separate iOS fork reports testing Undertale v1.08 on iPad hardware, which is encouraging, but this project's Android build still needs real-device testing with the exact game version you import. We cannot honestly promise 100% frame-for-frame equivalence or that every secret, save, music cue, and ending has been verified on Android yet.

## Build from source

This project pins Butterscotch as a Git submodule. Clone recursively:

```bash
git clone --recurse-submodules https://github.com/rahafburghli-wq/Undertale-Mobile.git
cd Undertale-Mobile
python3 scripts/prepare_runtime.py
cd vendor/Butterscotch/src/android/frontend
./gradlew assembleDebug
```

The GitHub Actions workflow performs the same steps and uploads `undertale-mobile-debug-apk` as a build artifact.

## Third-party runtime and licensing

The Android runtime is based on [Butterscotch](https://github.com/ButterscotchRunner/Butterscotch), pinned to commit `9aa62ca97a422d981b66109dd694ddc89f34ae5e`, and licensed under **GNU AGPL-3.0**. Its original license and source are included in the `vendor/Butterscotch` submodule. Our runtime preparation script applies the UNDERTALE Mobile package name, user-facing branding, anniversary link, and default touch layout on top of that source.

UNDERTALE was created by Toby Fox. This is an unofficial fan-made launcher/port, not affiliated with or endorsed by Toby Fox or Fangamer.
