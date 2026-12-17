package com.undertale.mobile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView

class MainActivity : Activity() {
    private val preferences by lazy { getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }
    private var selectedMode: InputMode = InputMode.AUTO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedMode = InputMode.fromName(preferences.getString(KEY_INPUT_MODE, null))
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(0xFF101014.toInt())
        }

        val title = TextView(this).apply {
            text = "UNDERTALE MOBILE"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Android porting project • Input setup"
            textSize = 14f
            setTextColor(0xFFB8B8C2.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(24))
        }
        root.addView(subtitle, matchWrap())

        val section = TextView(this).apply {
            text = "CHOOSE YOUR CONTROLS"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
        }
        root.addView(section, matchWrap())

        val radioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(0, dp(8), 0, dp(16))
        }

        InputMode.entries.forEach { mode ->
            val radio = RadioButton(this).apply {
                id = mode.ordinal + 100
                text = "${mode.title} — ${mode.description}"
                textSize = 14f
                setTextColor(0xFFE6E6EB.toInt())
                buttonTintList = android.content.res.ColorStateList.valueOf(0xFFFFD84D.toInt())
                isChecked = mode == selectedMode
                setPadding(0, dp(5), 0, dp(5))
            }
            radioGroup.addView(radio)
        }

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val index = checkedId - 100
            InputMode.entries.getOrNull(index)?.let { mode ->
                selectedMode = mode
                preferences.edit().putString(KEY_INPUT_MODE, mode.name).apply()
            }
        }
        root.addView(radioGroup, matchWrap())

        val openTest = Button(this).apply {
            text = "OPEN INPUT TEST"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, GameActivity::class.java))
            }
        }
        root.addView(openTest, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(52)
        ))

        val note = TextView(this).apply {
            text = "This is the input-test scaffold. The Undertale game runtime has not been connected yet. No game files are included."
            textSize = 12f
            setTextColor(0xFF9B9BA6.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(20), dp(4), 0)
        }
        root.addView(note, matchWrap())

        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val PREFS_NAME = "undertale_mobile"
        const val KEY_INPUT_MODE = "input_mode"
    }
}
