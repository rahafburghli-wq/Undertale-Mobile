package com.undertale.mobile

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView

class GameActivity : Activity(), GameInputSink {
    private lateinit var inputRouter: InputRouter
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedMode = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
            .getString(MainActivity.KEY_INPUT_MODE, null)
        inputRouter = InputRouter(this, this).apply {
            mode = InputMode.fromName(savedMode)
        }

        val root = FrameLayout(this).apply { setBackgroundColor(0xFF050507.toInt()) }

        val note = TextView(this).apply {
            text = "GAME RUNTIME NOT CONNECTED\n\nThis screen tests your touch, mouse, keyboard and controller inputs."
            textSize = 15f
            setTextColor(0xFF777780.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(note, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        status = TextView(this).apply {
            text = "Input test • ${inputRouter.mode.title}"
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(8), dp(10), dp(8))
            setBackgroundColor(0x99202026.toInt())
        }
        val statusParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL
        ).apply { topMargin = dp(10) }
        root.addView(status, statusParams)

        val controls = UndertaleTouchControlsView(this).apply {
            onActionChanged = { action, pressed -> inputRouter.sendTouch(action, pressed) }
            contentDescription = "Customizable Undertale touch controls"
        }
        root.addView(controls, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val back = Button(this).apply {
            text = "BACK"
            setOnClickListener { finish() }
        }
        val backParams = FrameLayout.LayoutParams(dp(88), dp(46), Gravity.TOP or Gravity.END)
            .apply { topMargin = dp(8); marginEnd = dp(8) }
        root.addView(back, backParams)

        setContentView(root)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        inputRouter.handleKeyEvent(event) || super.dispatchKeyEvent(event)

    override fun dispatchTouchEvent(event: MotionEvent): Boolean =
        inputRouter.handleMouseTouchEvent(event) || super.dispatchTouchEvent(event)

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
        inputRouter.handleGenericMotion(event) || super.dispatchGenericMotionEvent(event)

    override fun onGameInput(event: GameInputEvent) {
        runOnUiThread {
            status.text = "${event.source.title.uppercase()} • ${event.action.name} • ${if (event.pressed) "DOWN" else "UP"}"
        }
    }

    override fun onPointerMoved(x: Float, y: Float) {
        runOnUiThread { status.text = "MOUSE • ${x.toInt()}, ${y.toInt()}" }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
