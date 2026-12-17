# Undertale Mobile

An unofficial Android porting project focused on bringing an Undertale-compatible runtime to Android with touch, mouse, keyboard, and controller input.

> **Current status:** Android app and input-test scaffold. The actual Undertale runtime is not integrated yet; this project does not currently play Undertale or include its copyrighted game files.

## Input options

- Select Automatic, Touch, Mouse, Keyboard, or Controller.
- Touch: floating joystick plus Z/X/C action buttons, matching the supplied mobile-control reference.
- Mouse, keyboard and controller: independent remappable bindings in the hotkey settings.

## Custom touch layout

Open **Customize Touch Layout** from the main screen. Drag the joystick, Z, X, and C controls independently. Select a control with the selector row to change its size and opacity. The settings are saved automatically and remain after restarting the app. Reset restores the default screenshot-inspired arrangement.

## Hotkeys

Open **Customize Keyboard / Mouse / Controller**. Tap a binding and press the desired key or device button. Each action can have a separate keyboard key, mouse button, and controller button. Settings persist and can be reset independently from touch layout.

## Build

Use JDK 17, Gradle 8.9, and Android SDK 35:

```bash
gradle assembleDebug
```

GitHub Actions builds a debug input-test APK and uploads it as `undertale-mobile-debug-apk`.

## Game data

This repository does not include Undertale's executable, `data.win`, music, artwork, dialogue, or proprietary assets. Supply files only from a copy you are legally entitled to use. Undertale is created by Toby Fox; this unofficial project is not affiliated with or endorsed by Toby Fox.

## Remaining work

- Integrate and license-audit a compatible GameMaker runtime.
- Add a private/local game-data import flow.
- Test game rendering, audio, saves, lifecycle handling, controls, and performance on Android devices.
- Publish a release APK only after gameplay is verified.
