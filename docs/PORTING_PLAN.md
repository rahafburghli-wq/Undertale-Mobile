# Porting plan

## Phase 1 — Android input and app shell (current)

The app currently provides:
- A persistent input-mode selector.
- Touch controls that emit directional and action events.
- Keyboard event mapping.
- Mouse pointer and click mapping.
- Gamepad key and analog-stick mapping.
- A simple input-test screen for verifying devices.

The app is not yet a playable Undertale port.

## Phase 2 — Integrate a compatible runtime

1. Select and audit a legally usable GameMaker-compatible runtime that can run the relevant Undertale build.
2. Confirm Android/ARM64 support, renderer requirements, audio support, save-file behavior, and licensing.
3. Add the runtime as a separate module or native library.
4. Implement a `GameInputSink` adapter that forwards `GameInputEvent` and pointer events into the runtime's input API.
5. Keep original game data outside Git and provide a local import/documented placement flow.

Do not copy proprietary game code, assets, music, or data files into this repository.

## Phase 3 — Mobile adaptation

- Add touch layout editor (position, size, opacity, left/right-handed layout).
- Add aspect-ratio and safe-area handling.
- Add pause/resume and Android lifecycle handling.
- Add save-data import/export and backup behavior only after runtime compatibility is confirmed.
- Validate audio focus, Bluetooth reconnects, and controller hot-plug.

## Phase 4 — Device testing and release

- Build and install on Android 8+ devices.
- Test touch, mouse, keyboard, Bluetooth controller, and USB controller independently.
- Test battles, menus, dialogue, cutscenes, room transitions, and save/load.
- Profile frame pacing, memory use, and thermal behavior.
- Publish a release APK only after gameplay and license checks pass.

## Input API

The stable boundary is:
- `GameInputEvent(action, pressed, source)`
- `GameInputSink.onGameInput(event)`
- `GameInputSink.onPointerMoved(x, y)`

A runtime adapter should translate this API into the runtime-specific input events.
