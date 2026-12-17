package com.undertale.mobile

import android.content.Context

enum class TouchControlId(val label: String) {
    JOYSTICK("Joystick"),
    CONFIRM("Z button"),
    CANCEL("X button"),
    MENU("C button")
}

data class TouchControlStyle(
    val x: Float,
    val y: Float,
    val sizeScale: Float = 1f,
    val opacity: Int = 68
)

object TouchLayoutSettings {
    private const val PREFS = "undertale_mobile_touch_layout"

    fun load(context: Context, id: TouchControlId): TouchControlStyle {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val defaults = defaultFor(id)
        return TouchControlStyle(
            x = prefs.getFloat("${id.name}_x", defaults.x).coerceIn(0.02f, 0.98f),
            y = prefs.getFloat("${id.name}_y", defaults.y).coerceIn(0.02f, 0.98f),
            sizeScale = prefs.getFloat("${id.name}_size", defaults.sizeScale).coerceIn(0.5f, 2f),
            opacity = prefs.getInt("${id.name}_opacity", defaults.opacity).coerceIn(10, 100)
        )
    }

    fun save(context: Context, id: TouchControlId, style: TouchControlStyle) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putFloat("${id.name}_x", style.x.coerceIn(0.02f, 0.98f))
            .putFloat("${id.name}_y", style.y.coerceIn(0.02f, 0.98f))
            .putFloat("${id.name}_size", style.sizeScale.coerceIn(0.5f, 2f))
            .putInt("${id.name}_opacity", style.opacity.coerceIn(10, 100))
            .apply()
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun defaultFor(id: TouchControlId): TouchControlStyle = when (id) {
        TouchControlId.JOYSTICK -> TouchControlStyle(0.235f, 0.775f, 1f, 68)
        TouchControlId.CONFIRM -> TouchControlStyle(0.635f, 0.885f, 1f, 68)
        TouchControlId.CANCEL -> TouchControlStyle(0.737f, 0.795f, 1f, 68)
        TouchControlId.MENU -> TouchControlStyle(0.835f, 0.705f, 1f, 68)
    }
}
