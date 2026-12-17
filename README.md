# Undertale Mobile

An unofficial Android porting project focused on bringing a desktop Undertale-compatible runtime to Android with four input options: touch, mouse, keyboard, and controller.

> **Current status:** Android app and input-test scaffold. The Undertale game runtime is **not integrated yet**, so this repository does not currently play the game or include an APK release. The first APK produced by CI is an input/control test build.

## Goals

- Android-first app with a clean, phone-friendly shell.
- Selectable **Automatic**, **Touch**, **Mouse**, **Keyboard**, and **Controller** input modes.
- On-screen directional pad and action buttons.
- Keyboard mappings: arrows/WASD to move, Z/Enter to confirm, X/Esc to cancel, C to open the menu.
- Mouse movement and primary/secondary click support.
- External gamepad D-pad, face buttons, and analog stick support.
- A runtime adapter boundary so the compatible game runner can be integrated without coupling it to the UI.
- GitHub Actions build that uploads a debug APK.

## Build

Open the repository in Android Studio (Hedgehog or newer) and sync Gradle. Use JDK 17 and Android SDK 35.

From a machine with Gradle 8.9 and the Android SDK installed:

```bash
gradle assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

Every push to `main` also triggers the Android CI workflow. Download the `undertale-mobile-debug-apk` artifact from the workflow run.

## Controls

| Action | Touch | Keyboard | Mouse | Controller |
|---|---|---|---|---|
| Move | D-pad | Arrows / WASD | — | D-pad / left stick |
| Confirm | Z button | Z / Enter / Space | Left click | A / bottom face button |
| Cancel | X button | X / Escape | Right click | B / right face button |
| Menu | C button | C / Shift | — | Y / top face button |

Input mode is a preference, not a requirement to disconnect other devices. In **Automatic** mode all supported input sources are accepted.

## Game files and licensing

This repository contains no Undertale executable, `data.win`, music, artwork, dialogue, or other proprietary game content. You must provide game files from a copy you are legally entitled to use. Do not commit or publish those files here.

Undertale is created by Toby Fox. This is an unofficial, community porting project and is not affiliated with or endorsed by Toby Fox.

## Project status

- [x] Android Gradle project scaffold
- [x] Selectable input-mode preference
- [x] Touch D-pad and action-button test screen
- [x] Keyboard and mouse event routing
- [x] Controller button and analog-stick event routing
- [x] CI debug APK build
- [ ] Integrate a compatible GameMaker/Undertale runtime
- [ ] Add a private/local game-data import flow
- [ ] Test rendering, sound, save/load, suspend/resume, and performance on real Android devices
- [ ] Produce a tested release APK

See [docs/PORTING_PLAN.md](docs/PORTING_PLAN.md) for the next steps.
