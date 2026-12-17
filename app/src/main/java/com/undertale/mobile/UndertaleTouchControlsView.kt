package com.undertale.mobile

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

/**
 * Screenshot-inspired Undertale touch overlay:
 * a large floating joystick on the lower left and Z/X/C circles staggered on the right.
 * It draws above the game surface; no game artwork is bundled or redrawn here.
 */
class UndertaleTouchControlsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    var onActionChanged: ((GameAction, Boolean) -> Unit)? = null

    private val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xB52B2B30.toInt() }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xA83A3A40.toInt() }
    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xA944444B.toInt() }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x7B111115.toInt()
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
    }
    private val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x99303035.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
    }
    private val joystickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xC04A4A50.toInt() }

    private var joystickPointer = INVALID_POINTER
    private var joystickX = 0f
    private var joystickY = 0f
    private val activeDirections = mutableSetOf<GameAction>()
    private val buttonPointers = mutableMapOf<Int, GameAction>()

    private data class Circle(val x: Float, val y: Float, val radius: Float)

    private fun joystickBase(): Circle {
        val h = height.toFloat()
        return Circle(width * 0.235f, h * 0.775f, h * 0.195f)
    }

    private fun actionCircles(): Map<GameAction, Circle> {
        val h = height.toFloat()
        val r = h * 0.087f
        return mapOf(
            GameAction.CONFIRM to Circle(width * 0.635f, h * 0.885f, r), // Z, lower-left
            GameAction.CANCEL to Circle(width * 0.737f, h * 0.795f, r),  // X, middle
            GameAction.MENU to Circle(width * 0.835f, h * 0.705f, r)     // C, upper-right
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawJoystick(canvas)
        drawActionButton(canvas, GameAction.CONFIRM, "Z")
        drawActionButton(canvas, GameAction.CANCEL, "X")
        drawActionButton(canvas, GameAction.MENU, "C")
    }

    private fun drawJoystick(canvas: Canvas) {
        val base = joystickBase()
        canvas.drawCircle(base.x, base.y, base.radius, outerPaint)
        canvas.drawCircle(base.x, base.y, base.radius * 0.76f, ringPaint)
        canvas.drawCircle(base.x, base.y, base.radius * 0.69f, edgePaint)

        val knobX = if (joystickPointer == INVALID_POINTER) base.x else joystickX
        val knobY = if (joystickPointer == INVALID_POINTER) base.y else joystickY
        canvas.drawCircle(knobX, knobY, base.radius * 0.57f, joystickPaint)
        canvas.drawCircle(knobX, knobY, base.radius * 0.57f, edgePaint)
    }

    private fun drawActionButton(canvas: Canvas, action: GameAction, label: String) {
        val circle = actionCircles().getValue(action)
        canvas.drawCircle(circle.x, circle.y, circle.radius, outerPaint)
        canvas.drawCircle(circle.x, circle.y, circle.radius * 0.77f, facePaint)
        canvas.drawCircle(circle.x, circle.y, circle.radius * 0.77f, edgePaint)
        letterPaint.textSize = circle.radius * 0.92f
        val baseline = circle.y - (letterPaint.ascent() + letterPaint.descent()) / 2f
        canvas.drawText(label, circle.x, baseline, letterPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex
                val id = event.getPointerId(index)
                val x = event.getX(index)
                val y = event.getY(index)
                val base = joystickBase()
                val distance = hypot(x - base.x, y - base.y)
                if (joystickPointer == INVALID_POINTER && distance <= base.radius * 1.18f) {
                    joystickPointer = id
                    updateJoystick(x, y)
                } else {
                    val hit = actionCircles().entries
                        .firstOrNull { (_, circle) -> hypot(x - circle.x, y - circle.y) <= circle.radius * 1.25f }
                    if (hit != null) {
                        buttonPointers[id] = hit.key
                        onActionChanged?.invoke(hit.key, true)
                    }
                }
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    if (id == joystickPointer) updateJoystick(event.getX(i), event.getY(i))
                }
                invalidate()
                return true
            }

            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val index = if (event.actionMasked == MotionEvent.ACTION_CANCEL) -1 else event.actionIndex
                if (event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    releaseAll()
                } else {
                    val id = event.getPointerId(index)
                    if (id == joystickPointer) {
                        joystickPointer = INVALID_POINTER
                        joystickX = 0f
                        joystickY = 0f
                        setDirections(emptySet())
                    }
                    buttonPointers.remove(id)?.let { onActionChanged?.invoke(it, false) }
                }
                invalidate()
                return true
            }
        }
        return true
    }

    private fun updateJoystick(x: Float, y: Float) {
        val base = joystickBase()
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
