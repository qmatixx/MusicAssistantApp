package com.zpi.musicassistant.backend.domain

import com.zpi.musicassistant.data.TriggerSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TriggersRepository @Inject constructor() {
    private val _triggers = MutableStateFlow<List<TriggerSettings>>(emptyList())
    val triggers: StateFlow<List<TriggerSettings>> = _triggers

    fun updateTriggers(triggers: List<TriggerSettings>) {
        _triggers.value = triggers
    }

}