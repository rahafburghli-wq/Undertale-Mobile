package com.undertale.mobile

import android.content.Context
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent

/** Converts Android events to engine-neutral actions using the user's saved hotkeys. */
class InputRouter(context: Context, private val sink: GameInputSink) {
    var mode: InputMode = InputMode.AUTO
    private val bindings = ControlBindings(context)
    private val activeStickActions = mutableSetOf<GameAction>()

    private fun accepts(source: InputMode): Boolean =
        mode == InputMode.AUTO || mode == source

    fun sendTouch(action: GameAction, pressed: Boolean) {
        if (accepts(InputMode.TOUCH)) {
            sink.onGameInput(GameInputEvent(action, pressed, InputMode.TOUCH))
        }
    }

    fun handleKeyEvent(event: KeyEvent): Boolean {
        val source = if (isController(event)) InputMode.CONTROLLER else InputMode.KEYBOARD
        if (!accepts(source)) return false

        val action = mapKey(event.keyCode, source) ?: return false
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) sink.onGameInput(GameInputEvent(action, true, source))
                return true
            }
            KeyEvent.ACTION_UP -> {
                sink.onGameInput(GameInputEvent(action, false, source))
                return true
            }
        }
        return false
    }

    fun handleMouseTouchEvent(event: MotionEvent): Boolean {
        val isMouse = event.source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE
        if (!isMouse || !accepts(InputMode.MOUSE)) return false
        if (event.actionMasked != MotionEvent.ACTION_DOWN && event.actionMasked != MotionEvent.ACTION_UP) {
            return false
        }
        val button = event.actionButton.takeIf { it != 0 } ?: buttonFromState(event.buttonState)
        val action = mapMouseButton(button) ?: return false
        val pressed = event.actionMasked == MotionEvent.ACTION_DOWN
        sink.onGameInput(GameInputEvent(action, pressed, InputMode.MOUSE))
        return true
    }

    private fun buttonFromState(state: Int): Int = when {
        state and MotionEvent.BUTTON_PRIMARY != 0 -> MotionEvent.BUTTON_PRIMARY
        state and MotionEvent.BUTTON_SECONDARY != 0 -> MotionEvent.BUTTON_SECONDARY
        state and MotionEvent.BUTTON_TERTIARY != 0 -> MotionEvent.BUTTON_TERTIARY
        state and MotionEvent.BUTTON_BACK != 0 -> MotionEvent.BUTTON_BACK
        state and MotionEvent.BUTTON_FORWARD != 0 -> MotionEvent.BUTTON_FORWARD
        else -> 0
    }

    fun handleGenericMotion(event: MotionEvent): Boolean {
        val source = event.source
        val isMouse = source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE
        if (isMouse && accepts(InputMode.MOUSE)) {
            when (event.actionMasked) {
                MotionEvent.ACTION_HOVER_MOVE, MotionEvent.ACTION_MOVE -> {
                    sink.onPointerMoved(event.x, event.y)
                    if (event.actionMasked == MotionEvent.ACTION_MOVE) {
                        return handleJoystickMotion(event)
                    }
                    return true
                }
                MotionEvent.ACTION_BUTTON_PRESS, MotionEvent.ACTION_BUTTON_RELEASE -> {
                    val pressed = event.actionMasked == MotionEvent.ACTION_BUTTON_PRESS
                    val button = event.actionButton
                    val action = mapMouseButton(button)
                    if (action != null) {
                        sink.onGameInput(GameInputEvent(action, pressed, InputMode.MOUSE))
                        return true
                    }
                }
            }
        }

        val isJoystick = source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK
        if (isJoystick && accepts(InputMode.CONTROLLER)) return handleJoystickMotion(event)
        return false
    }

    private fun handleJoystickMotion(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_MOVE) return false
        val x = event.getAxisValue(MotionEvent.AXIS_X)
        val y = event.getAxisValue(MotionEvent.AXIS_Y)
        updateStick(GameAction.LEFT, x < -STICK_DEAD_ZONE)
        updateStick(GameAction.RIGHT, x > STICK_DEAD_ZONE)
        updateStick(GameAction.UP, y < -STICK_DEAD_ZONE)
        updateStick(GameAction.DOWN, y > STICK_DEAD_ZONE)
        return true
    }

    private fun mapKey(keyCode: Int, source: InputMode): GameAction? {
        val matching = GameAction.entries.firstOrNull { action ->
            val configured = if (source == InputMode.CONTROLLER) {
                bindings.controllerKey(action)
            } else {
                bindings.keyboardKey(action)
            }
            configured == keyCode
        }
        if (matching != null) return matching

        // Keep WASD as a convenient secondary keyboard movement set.
        if (source == InputMode.KEYBOARD) {
            return when (keyCode) {
                KeyEvent.KEYCODE_W -> GameAction.UP
                KeyEvent.KEYCODE_S -> GameAction.DOWN
                KeyEvent.KEYCODE_A -> GameAction.LEFT
                KeyEvent.KEYCODE_D -> GameAction.RIGHT
                else -> null
            }
        }
        return null
    }

    private fun mapMouseButton(button: Int): GameAction? =
        GameAction.entries.firstOrNull { bindings.mouseButton(it) == button }

    private fun updateStick(action: GameAction, pressed: Boolean) {
        val wasPressed = action in activeStickActions
        if (pressed == wasPressed) return
        if (pressed) activeStickActions.add(action) else activeStickActions.remove(action)
        sink.onGameInput(GameInputEvent(action, pressed, InputMode.CONTROLLER))
    }

    private fun isController(event: KeyEvent): Boolean {
        val source = event.source
        return source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD ||
            source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK ||
            source and InputDevice.SOURCE_DPAD == InputDevice.SOURCE_DPAD
    }

    companion object {
        private const val STICK_DEAD_ZONE = 0.35f
    }
}
