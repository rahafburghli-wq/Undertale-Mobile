package com.undertale.mobile

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class GameActivity : Activity(), GameInputSink {
    private lateinit var inputRouter: InputRouter
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedMode = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
            .getString(MainActivity.KEY_INPUT_MODE, null)
        inputRouter = InputRouter(this).apply {
            mode = InputMode.fromName(savedMode)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(0xFF09090D.toInt())
        }

        val modeLabel = TextView(this).apply {
            text = "INPUT TEST • ${inputRouter.mode.title.uppercase()}"
            textSize = 16f
            setTextColor(0xFFFFD84D.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(modeLabel, matchWrap())

        status = TextView(this).apply {
            text = "Press a control to test input."
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(14))
        }
        root.addView(status, matchWrap())

        val instruction = TextView(this).apply {
            text = "Keyboard: arrows/WASD • Z confirm • X cancel • C menu\nMouse: left confirm • right cancel • move pointer\nController: D-pad / left stick • A confirm • B cancel • Y menu"
            textSize = 12f
            setTextColor(0xFFB8B8C2.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(instruction, matchWrap())

        val playArea = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        }

        val dpad = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        // A proper three-row D-pad: up, left/right, down.
        dpad.addView(buttonRow(null, GameAction.UP, null))
        dpad.addView(buttonRow(GameAction.LEFT, null, GameAction.RIGHT))
        dpad.addView(buttonRow(null, GameAction.DOWN, null))
        playArea.addView(dpad, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        actions.addView(actionButton("Z  CONFIRM", GameAction.CONFIRM))
        actions.addView(actionButton("X  CANCEL", GameAction.CANCEL))
        actions.addView(actionButton("C  MENU", GameAction.MENU))
        playArea.addView(actions, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        root.addView(playArea, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        val back = Button(this).apply {
            text = "BACK TO SETTINGS"
            setOnClickListener { finish() }
        }
        root.addView(back, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(48)
        ))

        setContentView(root)
    }

    private fun buttonRow(left: GameAction?, middle: GameAction?, right: GameAction?): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(controlButton(left, " "))
            addView(controlButton(middle, labelFor(middle)))
            addView(controlButton(right, " "))
        }
    }

    private fun labelFor(action: GameAction?): String = when (action) {
        GameAction.UP -> "↑"
        GameAction.DOWN -> "↓"
        GameAction.LEFT -> "←"
        GameAction.RIGHT -> "→"
        else -> " "
    }

    private fun controlButton(action: GameAction?, label: String): View {
        if (action == null) {
            return TextView(this).apply {
                text = ""
                layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
            }
        }
        return touchButton(label, action, 64)
    }

    private fun actionButton(label: String, action: GameAction): View =
        touchButton(label, action, 54).apply {
            layoutParams = LinearLayout.LayoutParams(dp(150), dp(54)).also {
                it.setMargins(dp(6), dp(5), dp(6), dp(5))
            }
        }

    private fun touchButton(label: String, action: GameAction, size: Int): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(dp(size), dp(size)).also {
                it.setMargins(dp(3), dp(3), dp(3), dp(3))
            }
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> inputRouter.sendTouch(action, true)
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> inputRouter.sendTouch(action, false)
                }
                true
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        return inputRouter.handleKeyEvent(event) || super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        return inputRouter.handleGenericMotion(event) || super.dispatchGenericMotionEvent(event)
    }

    override fun onGameInput(event: GameInputEvent) {
        runOnUiThread {
            status.text = "${event.source.title.uppercase()}  •  ${event.action.name}  •  ${if (event.pressed) "DOWN" else "UP"}"
        }
    }

    override fun onPointerMoved(x: Float, y: Float) {
        runOnUiThread {
            status.text = "MOUSE POINTER  •  ${x.toInt()}, ${y.toInt()}"
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
