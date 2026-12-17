package com.undertale.mobile

enum class InputMode(val title: String, val description: String) {
    AUTO("Automatic", "Accept touch and any connected input device."),
    TOUCH("Touch", "Use the on-screen D-pad and action buttons."),
    MOUSE("Mouse", "Use pointer movement and mouse clicks."),
    KEYBOARD("Keyboard", "Use arrows or WASD, plus action keys."),
    CONTROLLER("Controller", "Use a connected gamepad or controller.");

    companion object {
        fun fromName(name: String?): InputMode =
            entries.firstOrNull { it.name == name } ?: AUTO
    }
}
