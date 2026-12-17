package com.undertale.mobile

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

/** Floating mobile controls with independently persisted position, size, and opacity. */
class UndertaleTouchControlsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    var onActionChanged: ((GameAction, Boolean) -> Unit)? = null

    private val styles = TouchControlId.entries.associateWith {
        TouchLayoutSettings.load(context, it)
    }

    private val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
    }
    private val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x99303035.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
    }
    private val joystickPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var joystickPointer = INVALID_POINTER
    private var joystickX = 0f
    private var joystickY = 0f
    private val activeDirections = mutableSetOf<GameAction>()
    private val buttonPointers = mutableMapOf<Int, GameAction>()

    private data class Circle(val x: Float, val y: Float, val radius: Float)

    private fun style(id: TouchControlId) =
        styles[id] ?: TouchLayoutSettings.defaultFor(id)

    private fun circle(id: TouchControlId): Circle {
        val s = style(id)
        val minimum = min(width, height).toFloat()
        val base = if (id == TouchControlId.JOYSTICK) 0.195f else 0.087f
        return Circle(s.x * width, s.y * height, minimum * base * s.sizeScale)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawJoystick(canvas)
        drawActionButton(canvas, TouchControlId.CONFIRM, "Z", GameAction.CONFIRM)
        drawActionButton(canvas, TouchControlId.CANCEL, "X", GameAction.CANCEL)
        drawActionButton(canvas, TouchControlId.MENU, "C", GameAction.MENU)
    }

    private fun setAlphaColor(paint: Paint, color: Int, opacity: Int) {
        val alpha = (Color.alpha(color) * opacity / 100f).toInt().coerceIn(0, 255)
        paint.color = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun drawJoystick(canvas: Canvas) {
        val c = circle(TouchControlId.JOYSTICK)
        val alpha = style(TouchControlId.JOYSTICK).opacity
        setAlphaColor(outerPaint, 0xFF2B2B30.toInt(), alpha)
        setAlphaColor(innerPaint, 0xFF3A3A40.toInt(), alpha)
        setAlphaColor(edgePaint, 0xFF111115.toInt(), alpha)
        setAlphaColor(joystickPaint, 0xFF4A4A50.toInt(), alpha)
        canvas.drawCircle(c.x, c.y, c.radius, outerPaint)
        canvas.drawCircle(c.x, c.y, c.radius * 0.76f, innerPaint)
        canvas.drawCircle(c.x, c.y, c.radius * 0.69f, edgePaint)

        val knobX = if (joystickPointer == INVALID_POINTER) c.x else joystickX
        val knobY = if (joystickPointer == INVALID_POINTER) c.y else joystickY
        canvas.drawCircle(knobX, knobY, c.radius * 0.57f, joystickPaint)
        canvas.drawCircle(knobX, knobY, c.radius * 0.57f, edgePaint)
    }

    private fun drawActionButton(
        canvas: Canvas,
        id: TouchControlId,
        label: String,
        action: GameAction
    ) {
        val c = circle(id)
        val alpha = style(id).opacity
        setAlphaColor(outerPaint, 0xFF2B2B30.toInt(), alpha)
        setAlphaColor(innerPaint, 0xFF44444B.toInt(), alpha)
        setAlphaColor(edgePaint, 0xFF111115.toInt(), alpha)
        setAlphaColor(letterPaint, 0xFF303035.toInt(), alpha)
        canvas.drawCircle(c.x, c.y, c.radius, outerPaint)
        canvas.drawCircle(c.x, c.y, c.radius * 0.77f, innerPaint)
        canvas.drawCircle(c.x, c.y, c.radius * 0.77f, edgePaint)
        letterPaint.textSize = c.radius * 0.92f
        val baseline = c.y - (letterPaint.ascent() + letterPaint.descent()) / 2f
        canvas.drawText(label, c.x, baseline, letterPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex
                val id = event.getPointerId(index)
                val x = event.getX(index)
                val y = event.getY(index)

                val joystick = circle(TouchControlId.JOYSTICK)
                if (joystickPointer == INVALID_POINTER &&
                    hypot(x - joystick.x, y - joystick.y) <= joystick.radius * 1.18f
                ) {
                    joystickPointer = id
                    updateJoystick(x, y)
                    invalidate()
                    return true
                }

                val hit = listOf(
                    TouchControlId.CONFIRM to GameAction.CONFIRM,
                    TouchControlId.CANCEL to GameAction.CANCEL,
                    TouchControlId.MENU to GameAction.MENU
                ).firstOrNull { (control, _) ->
                    val c = circle(control)
                    hypot(x - c.x, y - c.y) <= c.radius * 1.25f
                }
                if (hit != null) {
                    buttonPointers[id] = hit.second
                    onActionChanged?.invoke(hit.second, true)
                    invalidate()
                    return true
                }
                return hasActiveTouches()
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    if (event.getPointerId(i) == joystickPointer) {
                        updateJoystick(event.getX(i), event.getY(i))
                    }
                }
                invalidate()
                return hasActiveTouches()
            }

            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP -> {
                val id = event.getPointerId(event.actionIndex)
                val hadPointer = id == joystickPointer || buttonPointers.containsKey(id)
                if (id == joystickPointer) {
                    joystickPointer = INVALID_POINTER
                    setDirections(emptySet())
                }
                buttonPointers.remove(id)?.let { onActionChanged?.invoke(it, false) }
                invalidate()
                return hadPointer || hasActiveTouches()
            }

            MotionEvent.ACTION_CANCEL -> {
                releaseAll()
                invalidate()
                return true
            }
        }
        return hasActiveTouches()
    }

    private fun hasActiveTouches() =
        joystickPointer != INVALID_POINTER || buttonPointers.isNotEmpty()

    private fun updateJoystick(x: Float, y: Float) {
        val base = circle(TouchControlId.JOYSTICK)
        val dx = x - base.x
        val dy = y - base.y
        val maxDistance = base.radius * 0.58f
        val distance = hypot(dx, dy).coerceAtLeast(0.001f)
        val scale = min(1f, maxDistance / distance)
        joystickX = base.x + dx * scale
        joystickY = base.y + dy * scale

        val deadZone = base.radius * 0.18f
        val next = mutableSetOf<GameAction>()
        if (abs(dx) > deadZone && abs(dx) >= abs(dy) * 0.72f) {
            next += if (dx < 0) GameAction.LEFT else GameAction.RIGHT
        }
        if (abs(dy) > deadZone && abs(dy) >= abs(dx) * 0.72f) {
            next += if (dy < 0) GameAction.UP else GameAction.DOWN
        }
        setDirections(next)
    }

    private fun setDirections(next: Set<GameAction>) {
        (activeDirections - next).forEach { onActionChanged?.invoke(it, false) }
        (next - activeDirections).forEach { onActionChanged?.invoke(it, true) }
        activeDirections.clear()
        activeDirections.addAll(next)
    }

    private fun releaseAll() {
        setDirections(emptySet())
        buttonPointers.values.toSet().forEach { onActionChanged?.invoke(it, false) }
        buttonPointers.clear()
        joystickPointer = INVALID_POINTER
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density

    companion object {
        private const val INVALID_POINTER = -1
    }
}
