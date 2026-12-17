package com.undertale.mobile

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.min

/** Preview canvas that lets the user drag each touch control independently. */
class TouchLayoutEditorView(context: Context) : View(context) {
    var selectedControl: TouchControlId = TouchControlId.JOYSTICK
        private set
    var onSelectionChanged: ((TouchControlId) -> Unit)? = null
    var onStyleChanged: ((TouchControlId, TouchControlStyle) -> Unit)? = null

    private val styles = TouchControlId.entries.associateWith {
        TouchLayoutSettings.load(context, it)
    }.toMutableMap()

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
    }
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
    }
    private var dragging: TouchControlId? = null

    private data class Circle(val x: Float, val y: Float, val radius: Float)

    fun styleFor(id: TouchControlId): TouchControlStyle =
        styles[id] ?: TouchLayoutSettings.defaultFor(id)

    fun select(id: TouchControlId) {
        selectedControl = id
        invalidate()
        onSelectionChanged?.invoke(id)
    }

    fun updateStyle(id: TouchControlId, style: TouchControlStyle) {
        styles[id] = style
        TouchLayoutSettings.save(context, id, style)
        invalidate()
        onStyleChanged?.invoke(id, style)
    }

    fun resetLayout() {
        TouchLayoutSettings.reset(context)
        TouchControlId.entries.forEach { styles[it] = TouchLayoutSettings.defaultFor(it) }
        invalidate()
        onSelectionChanged?.invoke(selectedControl)
        onStyleChanged?.invoke(selectedControl, styleFor(selectedControl))
    }

    private fun circle(id: TouchControlId): Circle {
        val style = styleFor(id)
        val minimum = min(width, height).toFloat().coerceAtLeast(1f)
        val base = if (id == TouchControlId.JOYSTICK) 0.195f else 0.087f
        return Circle(style.x * width, style.y * height, minimum * base * style.sizeScale)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFF08080B.toInt())

        // Safe-area guide makes the editable canvas easy to understand.
        stroke.color = 0x443F3F4A
        val inset = dp(12f)
        canvas.drawRect(inset, inset, width - inset, height - inset, stroke)

        TouchControlId.entries.forEach { id ->
            val c = circle(id)
            val style = styleFor(id)
            val alpha = (style.opacity * 2.55f).toInt().coerceIn(0, 255)
            fill.color = Color.argb(alpha, 55, 55, 63)
            canvas.drawCircle(c.x, c.y, c.radius, fill)
            fill.color = Color.argb((alpha * 0.68f).toInt(), 105, 105, 115)
            canvas.drawCircle(c.x, c.y, c.radius * 0.76f, fill)

            stroke.color = if (id == selectedControl) 0xFFFFD84D.toInt() else 0x885E5E68.toInt()
            stroke.strokeWidth = if (id == selectedControl) dp(3f) else dp(1.5f)
            canvas.drawCircle(c.x, c.y, c.radius, stroke)

            val text = when (id) {
                TouchControlId.JOYSTICK -> "●"
                TouchControlId.CONFIRM -> "Z"
                TouchControlId.CANCEL -> "X"
                TouchControlId.MENU -> "C"
            }
            label.textSize = if (id == TouchControlId.JOYSTICK) c.radius * 0.8f else c.radius * 0.95f
            val baseline = c.y - (label.ascent() + label.descent()) / 2f
            canvas.drawText(text, c.x, baseline, label)
            label.textSize = dp(11f)
            canvas.drawText(id.label, c.x, c.y + c.radius + dp(16f), label)
        }

        label.textSize = dp(11f)
        label.color = 0xFFB8B8C2.toInt()
        canvas.drawText("DRAG THE CIRCLES TO REPOSITION THEM", width / 2f, height - dp(14f), label)
        label.color = Color.WHITE
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val hit = TouchControlId.entries
                    .map { it to circle(it) }
                    .filter { (_, c) -> hypot(event.x - c.x, event.y - c.y) <= c.radius * 1.45f }
                    .minByOrNull { (_, c) -> hypot(event.x - c.x, event.y - c.y) }
                    ?.first
                    ?: return false
                dragging = hit
                select(hit)
                moveControl(hit, event.x, event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                dragging?.let { moveControl(it, event.x, event.y) }
                return dragging != null
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val wasDragging = dragging != null
                dragging = null
                performClick()
                return wasDragging
            }
        }
        return dragging != null
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun moveControl(id: TouchControlId, x: Float, y: Float) {
        val old = styleFor(id)
        val c = circle(id)
        val minX = (c.radius / width.coerceAtLeast(1)).coerceAtMost(0.48f)
        val minY = (c.radius / height.coerceAtLeast(1)).coerceAtMost(0.48f)
        updateStyle(
            id,
            old.copy(
                x = (x / width.coerceAtLeast(1)).coerceIn(minX, 1f - minX),
                y = (y / height.coerceAtLeast(1)).coerceIn(minY, 1f - minY)
            )
        )
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
