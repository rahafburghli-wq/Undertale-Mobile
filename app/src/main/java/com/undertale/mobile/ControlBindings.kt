package com.undertale.mobile

import android.content.Context
import android.view.KeyEvent
import android.view.MotionEvent

/** Persistent, independently configurable bindings for each input device. */
class ControlBindings(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun keyboardKey(action: GameAction): Int =
        preferences.getInt(key("keyboard", action), defaultKeyboard(action))

    fun mouseButton(action: GameAction): Int =
        preferences.getInt(key("mouse", action), defaultMouse(action))

    fun controllerKey(action: GameAction): Int =
        preferences.getInt(key("controller", action), defaultController(action))

    fun setKeyboardKey(action: GameAction, keyCode: Int) {
        preferences.edit().putInt(key("keyboard", action), keyCode).apply()
    }

    fun setMouseButton(action: GameAction, button: Int) {
        preferences.edit().putInt(key("mouse", action), button).apply()
    }

    fun setControllerKey(action: GameAction, keyCode: Int) {
        preferences.edit().putInt(key("controller", action), keyCode).apply()
    }

    fun resetAll() {
        preferences.edit().clear().apply()
    }

    private fun key(device: String, action: GameAction) = "${device}_${action.name.lowercase()}"

    private fun defaultKeyboard(action: GameAction): Int = when (action) {
        GameAction.UP -> KeyEvent.KEYCODE_DPAD_UP
        GameAction.DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
        GameAction.LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
        GameAction.RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
        GameAction.CONFIRM -> KeyEvent.KEYCODE_Z
        GameAction.CANCEL -> KeyEvent.KEYCODE_X
        GameAction.MENU -> KeyEvent.KEYCODE_C
    }

    private fun defaultMouse(action: GameAction): Int = when (action) {
        GameAction.CONFIRM -> MotionEvent.BUTTON_PRIMARY
        GameAction.CANCEL -> MotionEvent.BUTTON_SECONDARY
        GameAction.MENU -> MotionEvent.BUTTON_TERTIARY
        else -> NO_MOUSE_BUTTON
    }

    private fun defaultController(action: GameAction): Int = when (action) {
        GameAction.UP -> KeyEvent.KEYCODE_DPAD_UP
        GameAction.DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
        GameAction.LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
        GameAction.RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
        GameAction.CONFIRM -> KeyEvent.KEYCODE_BUTTON_A
        GameAction.CANCEL -> KeyEvent.KEYCODE_BUTTON_B
        GameAction.MENU -> KeyEvent.KEYCODE_BUTTON_Y
    }

    companion object {
        const val PREFS = "undertale_mobile_bindings"
        const val NO_MOUSE_BUTTON = -1
    }
}
