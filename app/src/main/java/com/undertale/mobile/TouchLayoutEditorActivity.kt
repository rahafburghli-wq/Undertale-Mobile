package com.undertale.mobile

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class TouchLayoutEditorActivity : Activity() {
    private lateinit var editor: TouchLayoutEditorView
    private lateinit var selectedLabel: TextView
    private lateinit var sizeLabel: TextView
    private lateinit var opacityLabel: TextView
    private lateinit var sizeSeek: SeekBar
    private lateinit var opacitySeek: SeekBar
    private var syncing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(0xFF101014.toInt())
        }

        val title = TextView(this).apply {
            text = "TOUCH CONTROL LAYOUT"
            textSize = 21f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val hint = TextView(this).apply {
            text = "Drag any circle anywhere. Select a control below to change its size and opacity."
            textSize = 12f
            setTextColor(0xFFB8B8C2.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(5), dp(4), dp(7))
        }
        root.addView(hint, matchWrap())

        editor = TouchLayoutEditorView(this)
        editor.onSelectionChanged = { id -> syncSliders(id) }
        root.addView(editor, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        selectedLabel = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFFFD84D.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, 0)
        }
        root.addView(selectedLabel, matchWrap())

        val selector = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        TouchControlId.entries.forEach { id ->
            val button = Button(this).apply {
                text = when (id) {
                    TouchControlId.JOYSTICK -> "Stick"
                    TouchControlId.CONFIRM -> "Z"
                    TouchControlId.CANCEL -> "X"
                    TouchControlId.MENU -> "C"
                }
                isAllCaps = false
                setOnClickListener { editor.select(id) }
            }
            selector.addView(button, LinearLayout.LayoutParams(0, dp(44), 1f))
        }
        root.addView(selector, matchWrap())

        sizeLabel = TextView(this).apply {
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 12f
            text = "Size"
        }
        root.addView(sizeLabel, matchWrap())

        sizeSeek = SeekBar(this).apply {
            max = 150 // 0.50x to 2.00x
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && !syncing) updateSelectedStyle(sizeScale = 0.5f + progress / 100f)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        root.addView(sizeSeek, matchWrap())

        opacityLabel = TextView(this).apply {
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 12f
            text = "Opacity"
        }
        root.addView(opacityLabel, matchWrap())

        opacitySeek = SeekBar(this).apply {
            max = 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && !syncing) updateSelectedStyle(opacity = progress.coerceAtLeast(10))
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        root.addView(opacitySeek, matchWrap())

        val footer = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val reset = Button(this).apply {
            text = "RESET"
            setOnClickListener {
                editor.resetLayout()
                syncSliders(editor.selectedControl)
            }
        }
        footer.addView(reset, LinearLayout.LayoutParams(0, dp(48), 1f))
        val done = Button(this).apply {
            text = "DONE"
            setOnClickListener { finish() }
        }
        footer.addView(done, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(footer, matchWrap())

        setContentView(root)
        syncSliders(TouchControlId.JOYSTICK)
    }

    private fun syncSliders(id: TouchControlId) {
        val style = editor.styleFor(id)
        syncing = true
        selectedLabel.text = "Selected: ${id.label}"
        sizeSeek.progress = ((style.sizeScale - 0.5f) * 100f).toInt().coerceIn(0, sizeSeek.max)
        opacitySeek.progress = style.opacity
        sizeLabel.text = "Size: ${"%.2f".format(style.sizeScale)}x"
        opacityLabel.text = "Opacity: ${style.opacity}%"
        syncing = false
    }

    private fun updateSelectedStyle(sizeScale: Float? = null, opacity: Int? = null) {
        val id = editor.selectedControl
        val old = editor.styleFor(id)
        val next = old.copy(
            sizeScale = sizeScale ?: old.sizeScale,
            opacity = opacity ?: old.opacity
        )
        editor.updateStyle(id, next)
        sizeLabel.text = "Size: ${"%.2f".format(next.sizeScale)}x"
        opacityLabel.text = "Opacity: ${next.opacity}%"
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
