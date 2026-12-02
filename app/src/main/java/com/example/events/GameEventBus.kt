package com.example.events

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface GameEvent {
    data class ProgressAwarded(val xpDelta: Int, val coinDelta: Int) : GameEvent
    data class LevelUp(val newLevel: Int) : GameEvent
    data class ComboMilestone(val combo: Int) : GameEvent
    data class PetStateUpdated(val moodState: String) : GameEvent
}

/**
 * Shared real-time Event Bus synchronizing XP, Coin, Level, Combo, and Pet animations
 * across ViewModels and Compose screens.
 */
object GameEventBus {
    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 32)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    fun emit(event: GameEvent) {
        _events.tryEmit(event)
    }
}
