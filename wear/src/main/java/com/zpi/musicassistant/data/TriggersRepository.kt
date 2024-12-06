package com.zpi.musicassistant.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

// Trigger cooldown in milliseconds
const val TRIGGER_COOLDOWN = 120000L // 2 minutes

// TriggersRepository acts as single source of truth for active triggers defined by user
// and trigger events detected by Health Services
@Singleton
class TriggersRepository @Inject constructor() {
    private val _activeTriggers = MutableStateFlow<List<Trigger>>(emptyList())
    val activeTriggers: StateFlow<List<Trigger>> = _activeTriggers

    private val _detectedTriggerEvents = MutableStateFlow<List<TriggerEvent>>(emptyList())
    val detectedTriggerEvents: StateFlow<List<TriggerEvent>> = _detectedTriggerEvents

    fun updateActiveTriggers(triggers: List<Trigger>) {
        _activeTriggers.value = triggers
    }

    fun reportTriggerEvents(events: List<TriggerEvent>) {
        _detectedTriggerEvents.value = events
    }
}