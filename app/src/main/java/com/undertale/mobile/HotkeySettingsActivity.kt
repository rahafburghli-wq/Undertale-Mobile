package com.undertale.mobile

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class HotkeySettingsActivity : Activity() {
    private lateinit var bindings: ControlBindings
    private lateinit var instructions: TextView
    private lateinit var rows: LinearLayout
    private var waitingFor: CaptureTarget? = null

    private enum class Device { KEYBOARD, MOUSE, CONTROLLER }
    private data class CaptureTarget(val action: GameAction, val device: Device)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindings = ControlBindings(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(16))
            setBackgroundColor(0xFF101014.toInt())
        }

        val title = TextView(this).apply {
            text = "CUSTOMIZE HOTKEYS"
            textSize = 23f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        instructions = TextView(this).apply {
            text = "Tap a binding, then press the key, mouse button, or controller button you want."
            textSize = 13f
            setTextColor(0xFFFFD84D.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }
        root.addView(instructions, matchWrap())

        val scroll = ScrollView(this)
        rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(rows)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val footer = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val reset = Button(this).apply {
            text = "RESET DEFAULTS"
            setOnClickListener {
                bindings.resetAll()
                waitingFor = null
                instructions.text = "Default keyboard, mouse, and controller bindings restored."
                renderRows()
            }
        }
        footer.addView(reset, LinearLayout.LayoutParams(0, dp(48), 1f))

        val back = Button(this).apply {
            text = "DONE"
            setOnClickListener { finish() }
        }
        footer.addView(back, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(footer, matchWrap())

        setContentView(root)
        renderRows()
    }

    private fun renderRows() {
        rows.removeAllViews()
        GameAction.entries.forEach { action ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(8), dp(10), dp(9))
                setBackgroundColor(0xFF1D1D23.toInt())
            }
            val label = TextView(this).apply {
                text = action.name
                textSize = 15f
                setTextColor(0xFFFFFFFF.toInt())
            }
            card.addView(label, matchWrap())

            val bindingsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            bindingsRow.addView(bindingButton("KEY", keyboardLabel(bindings.keyboardKey(action))) {
                beginCapture(action, Device.KEYBOARD)
            }, weighted())
            bindingsRow.addView(bindingButton("MOUSE", mouseLabel(bindings.mouseButton(action))) {
                beginCapture(action, Device.MOUSE)
            }, weighted())
            bindingsRow.addView(bindingButton("PAD", controllerLabel(bindings.controllerKey(action))) {
                beginCapture(action, Device.CONTROLLER)
            }, weighted())
            card.addView(bindingsRow, matchWrap())
            val outer = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = dp(8) }
            rows.addView(card, outer)
        }
    }

    private fun bindingButton(prefix: String, value: String, onClick: () -> Unit): Button =
        Button(this).apply {
            text = "$prefix\n$value"
            isAllCaps = false
            textSize = 11f
            setOnClickListener { onClick() }
        }

    private fun beginCapture(action: GameAction, device: Device) {
        waitingFor = CaptureTarget(action, device)
        instructions.text = when (device) {
            Device.KEYBOARD -> "Waiting for a keyboard key for ${action.name}…"
            Device.MOUSE -> "Waiting for a mouse button for ${action.name}…"
            Device.CONTROLLER -> "Waiting for a controller button for ${action.name}…"
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val target = waitingFor
        if (target != null && event.action == KeyEvent.ACTION_DOWN && target.device != Device.MOUSE) {
            when (target.device) {
                Device.KEYBOARD -> {
                    if (isControllerEvent(event)) return true
                    bindings.setKeyboardKey(target.action, event.keyCode)
                }
                Device.CONTROLLER -> {
                    if (!isControllerEvent(event)) return true
                    bindings.setControllerKey(target.action, event.keyCode)
                }
                Device.MOUSE -> Unit
            }
            waitingFor = null
            instructions.text = "Binding saved."
            renderRows()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val target = waitingFor
        if (target?.device == Device.MOUSE) {
            val button = event.actionButton.takeIf { it != 0 } ?: buttonFromState(event.buttonState)
            if ((event.actionMasked == MotionEvent.ACTION_BUTTON_PRESS ||
                    event.actionMasked == MotionEvent.ACTION_DOWN) && button != 0
            ) {
                bindings.setMouseButton(target.action, button)
                waitingFor = null
                instructions.text = "Mouse binding saved."
                renderRows()
                return true
            }
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val target = waitingFor
        if (target?.device == Device.MOUSE && isMouseEvent(event)) {
            val button = event.actionButton.takeIf { it != 0 } ?: buttonFromState(event.buttonState)
            if ((event.actionMasked == MotionEvent.ACTION_BUTTON_PRESS ||
                    event.actionMasked == MotionEvent.ACTION_DOWN) && button != 0
            ) {
                bindings.setMouseButton(target.action, button)
                waitingFor = null
                instructions.text = "Mouse binding saved."
                renderRows()
                return true
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private fun isControllerEvent(event: KeyEvent): Boolean {
        val source = event.source
        return source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD ||
            source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK ||
            source and InputDevice.SOURCE_DPAD == InputDevice.SOURCE_DPAD
    }

    private fun isMouseEvent(event: MotionEvent): Boolean =
        event.source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE

    private fun buttonFromState(state: Int): Int = when {
        state and MotionEvent.BUTTON_PRIMARY != 0 -> MotionEvent.BUTTON_PRIMARY
        state and MotionEvent.BUTTON_SECONDARY != 0 -> MotionEvent.BUTTON_SECONDARY
        state and MotionEvent.BUTTON_TERTIARY != 0 -> MotionEvent.BUTTON_TERTIARY
        state and MotionEvent.BUTTON_BACK != 0 -> MotionEvent.BUTTON_BACK
        state and MotionEvent.BUTTON_FORWARD != 0 -> MotionEvent.BUTTON_FORWARD
        else -> 0
    }

    private fun keyboardLabel(code: Int): String = readableKey(code)
    private fun controllerLabel(code: Int): String = readableKey(code)

    private fun readableKey(code: Int): String =
        KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_").replace('_', ' ')

    private fun mouseLabel(button: Int): String = when (button) {
        ControlBindings.NO_MOUSE_BUTTON -> "Not set"
        MotionEvent.BUTTON_PRIMARY -> "Left"
        MotionEvent.BUTTON_SECONDARY -> "Right"
        MotionEvent.BUTTON_TERTIARY -> "Middle"
        MotionEvent.BUTTON_BACK -> "Back"
        MotionEvent.BUTTON_FORWARD -> "Forward"
        else -> "Button $button"
    }

    private fun weighted() = LinearLayout.LayoutParams(0, dp(58), 1f)
    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
