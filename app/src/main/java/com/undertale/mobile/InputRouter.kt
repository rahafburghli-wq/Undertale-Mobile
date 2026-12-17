package com.undertale.mobile

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent

/**
 * Converts Android input events into a small, engine-independent control API.
 * The future game runtime should consume GameInputEvent rather than Android events.
 */
class InputRouter(private val sink: GameInputSink) {
    var mode: InputMode = InputMode.AUTO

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

        val action = mapKey(event.keyCode) ?: return false
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    sink.onGameInput(GameInputEvent(action, true, source))
                }
                return true
            }
            KeyEvent.ACTION_UP -> {
                sink.onGameInput(GameInputEvent(action, false, source))
                return true
            }
        }
        return false
    }

    fun handleGenericMotion(event: MotionEvent): Boolean {
        val source = event.source

        val isMouse = source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE
        if (isMouse && accepts(InputMode.MOUSE)) {
            when (event.actionMasked) {
                MotionEvent.ACTION_HOVER_MOVE,
                MotionEvent.ACTION_MOVE -> {
                    sink.onPointerMoved(event.x, event.y)
                    return true
                }
                MotionEvent.ACTION_BUTTON_PRESS,
                MotionEvent.ACTION_BUTTON_RELEASE -> {
                    val pressed = event.actionMasked == MotionEvent.ACTION_BUTTON_PRESS
                    val gameAction = when {
                        event.actionButton == MotionEvent.BUTTON_PRIMARY -> GameAction.CONFIRM
                        event.actionButton == MotionEvent.BUTTON_SECONDARY -> GameAction.CANCEL
                        else -> null
                    }
                    if (gameAction != null) {
                        sink.onGameInput(GameInputEvent(gameAction, pressed, InputMode.MOUSE))
                        return true
                    }
                }
            }
        }

        val isJoystick = source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK
        if (isJoystick && accepts(InputMode.CONTROLLER) &&
            event.actionMasked == MotionEvent.ACTION_MOVE
        ) {
            val x = event.getAxisValue(MotionEvent.AXIS_X)
            val y = event.getAxisValue(MotionEvent.AXIS_Y)
            updateStick(GameAction.LEFT, x < STICK_DEAD_ZONE_NEGATIVE)
            updateStick(GameAction.RIGHT, x > STICK_DEAD_ZONE)
            updateStick(GameAction.UP, y < STICK_DEAD_ZONE_NEGATIVE)
            updateStick(GameAction.DOWN, y > STICK_DEAD_ZONE)
            return true
        }

        return false
    }

    private fun updateStick(action: GameAction, pressed: Boolean) {
        val wasPressed = action in activeStickActions
        if (pressed == wasPressed) return

        if (pressed) activeStickActions.add(action) else activeStickActions.remove(action)
        sink.onGameInput(GameInputEvent(action, pressed, InputMode.CONTROLLER))
    }

    private fun isController(event: KeyEvent): Boolean {
        val source = event.source
        return source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD ||
            source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK
    }

    private fun mapKey(keyCode: Int): GameAction? {
        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_W -> GameAction.UP

            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_S -> GameAction.DOWN

            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_A -> GameAction.LEFT

            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_D -> GameAction.RIGHT

            KeyEvent.KEYCODE_Z,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_SPACE,
            KeyEvent.KEYCODE_BUTTON_A -> GameAction.CONFIRM

            KeyEvent.KEYCODE_X,
            KeyEvent.KEYCODE_ESCAPE,
            KeyEvent.KEYCODE_BUTTON_B -> GameAction.CANCEL

            KeyEvent.KEYCODE_C,
            KeyEvent.KEYCODE_SHIFT_LEFT,
            KeyEvent.KEYCODE_BUTTON_Y -> GameAction.MENU

            else -> null
        }
    }

    companion object {
        private const val STICK_DEAD_ZONE = 0.35f
        private const val STICK_DEAD_ZONE_NEGATIVE = -0.35f
    }
}
