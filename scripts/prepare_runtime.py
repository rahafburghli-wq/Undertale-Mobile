#!/usr/bin/env python3
"""Prepare the pinned Butterscotch Android app as UNDERTALE Mobile.

This script only modifies open-source runner/UI files. It never downloads or embeds
Undertale game assets or executable data.
"""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "vendor" / "Butterscotch"
FRONTEND = RUNTIME / "src" / "android" / "frontend"
APP = FRONTEND / "app"
PACKAGE = "com.undertale.mobile"


def replace_once(path: Path, old: str, new: str) -> None:
    text = path.read_text(encoding="utf-8")
    if new in text:
        return
    count = text.count(old)
    if count != 1:
        raise RuntimeError(f"Expected exactly one patch anchor in {path}, got {count}: {old[:90]!r}")
    path.write_text(text.replace(old, new, 1), encoding="utf-8")


def patch_layout(path: Path, *, landscape: bool) -> None:
    data = json.loads(path.read_text(encoding="utf-8"))
    data["fancyName"] = "UNDERTALE"
    positions = (
        {
            "joystick": (0.15, 0.77, 0.43),
            "C": (0.85, 0.67, 0.21),
            "X": (0.75, 0.79, 0.21),
            "Z": (0.65, 0.90, 0.21),
        }
        if landscape
        else {
            "joystick": (0.235, 0.775, 0.48),
            "C": (0.835, 0.705, 0.205),
            "X": (0.737, 0.795, 0.205),
            "Z": (0.635, 0.885, 0.205),
        }
    )

    for element in data["elements"]:
        kind = element.get("type")
        if kind == "Joystick":
            x, y, scale = positions["joystick"]
            element.update(positionX=x, positionY=y, scale=scale, opacity=0.58)
        elif kind == "Key":
            binding = element.get("binding", {})
            key = {67: "C", 88: "X", 90: "Z"}.get(binding.get("vk"))
            if key:
                x, y, scale = positions[key]
                element.update(positionX=x, positionY=y, scale=scale, opacity=0.58)
        elif kind == "Menu":
            element.update(opacity=0.72)
        elif kind == "FastForward":
            element.update(opacity=0.52)

    path.write_text(json.dumps(data, ensure_ascii=False, indent=4) + "\n", encoding="utf-8")


def main() -> None:
    required = [
        APP / "build.gradle.kts",
        APP / "src/main/res/values/strings.xml",
        APP / "src/main/kotlin/net/perfectdreams/butterscotch/android/screens/LauncherScreen.kt",
        APP / "src/main/assets/layouts/default_portrait.json",
        APP / "src/main/assets/layouts/default_landscape.json",
        RUNTIME / "LICENSE",
    ]
    missing = [str(path) for path in required if not path.is_file()]
    if missing:
        raise FileNotFoundError("Pinned Butterscotch checkout is incomplete:\n" + "\n".join(missing))

    gradle = APP / "build.gradle.kts"
    replace_once(
        gradle,
        'applicationId = "net.perfectdreams.butterscotch"',
        f'applicationId = "{PACKAGE}"',
    )

    strings = APP / "src/main/res/values/strings.xml"
    replace_once(strings, '<string name="app_name">Butterscotch</string>',
                 '<string name="app_name">UNDERTALE Mobile</string>')
    replace_once(strings, '<string name="import_game_title">Add Game</string>',
                 '<string name="import_game_title">Import Game Files</string>')

    launcher = APP / "src/main/kotlin/net/perfectdreams/butterscotch/android/screens/LauncherScreen.kt"
    replace_once(launcher, 'Text("Butterscotch")', 'Text("UNDERTALE MOBILE")')
    replace_once(launcher, 'Text("Add Game")', 'Text("Import Original UNDERTALE")')
    replace_once(launcher, '"Welcome to Butterscotch!"', '"Welcome to UNDERTALE Mobile!"')
    replace_once(
        launcher,
        '"Tap \\"Add Game\\" to add a game to your library."',
        '"Import the complete folder or ZIP from your own Undertale copy to play the original game."',
    )

    anniversary_menu = """                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                            text = { Text("10th Anniversary Battles") },
                            onClick = {
                                menuExpanded = false
                                val intent = Intent(Intent.ACTION_VIEW, "https://ut10-battle.undertale.com/".toUri())
                                context.startActivity(intent)
                            },
                        )

"""
    about_anchor = """                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) },
"""
    text = launcher.read_text(encoding="utf-8")
    if anniversary_menu.strip() not in text:
        if text.count(about_anchor) != 1:
            raise RuntimeError("Could not uniquely locate About menu item for anniversary entry")
        text = text.replace(about_anchor, anniversary_menu + about_anchor, 1)
        launcher.write_text(text, encoding="utf-8")

    original_note = """                Text(
                    "Have fun! ʕ•ᴥ•ʔ",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
"""
    anniversary_button = """                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, "https://ut10-battle.undertale.com/".toUri())
                        context.startActivity(intent)
                    }
                ) {
                    Text("Open official 10th Anniversary bonus battles")
                }
"""
    text = launcher.read_text(encoding="utf-8")
    if anniversary_button.strip() not in text:
        if text.count(original_note) != 1:
            raise RuntimeError("Could not uniquely locate empty-library welcome note")
        launcher.write_text(text.replace(original_note, original_note + "\n" + anniversary_button, 1), encoding="utf-8")

    patch_layout(APP / "src/main/assets/layouts/default_portrait.json", landscape=False)
    patch_layout(APP / "src/main/assets/layouts/default_landscape.json", landscape=True)

    # Keep a copy of the exact runtime license inside the APK's resources as well as in source.
    license_dir = APP / "src/main/res/raw"
    license_dir.mkdir(parents=True, exist_ok=True)
    (license_dir / "license_agpl_3_0.txt").write_bytes((RUNTIME / "LICENSE").read_bytes())

    print("UNDERTALE Mobile runtime patches applied successfully.")


if __name__ == "__main__":
    main()
