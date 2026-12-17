package com.undertale.mobile

enum class GameAction {
    UP, DOWN, LEFT, RIGHT, CONFIRM, CANCEL, MENU
}

data class GameInputEvent(
    val action: GameAction,
    val pressed: Boolean,
    val source: InputMode
)

interface GameInputSink {
    fun onGameInput(event: GameInputEvent)
    fun onPointerMoved(x: Float, y: Float)
}
