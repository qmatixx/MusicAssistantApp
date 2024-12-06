package com.zpi.musicassistant.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.data.TriggerSettings
import com.zpi.musicassistant.datastore.TriggerCacheManager
import com.zpi.musicassistant.datastore.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TriggersViewModel @Inject constructor(
    private val triggerCacheManager: TriggerCacheManager
): ViewModel(){
    // TODO Implement CRUD operations and messaging with wear os
    // Stateflow for observing state of triggers
    private val _triggerSettings = MutableStateFlow<List<TriggerSettings>>(emptyList())
    val triggerSettings: StateFlow<List<TriggerSettings>> = _triggerSettings.asStateFlow()

    init {
        observeTriggerCacheChanges()
    }

    // Observe changes in the trigger cache and update view model's stateflow accordingly
    private fun observeTriggerCacheChanges() {
        viewModelScope.launch {
            triggerCacheManager.triggerCache.collect { cache ->
                _triggerSettings.value = cache.toDomain()
            }
        }
    }

    fun addTrigger(trigger: TriggerSettings) {
        viewModelScope.launch {
            val currentTriggers = _triggerSettings.value.toMutableList()
            currentTriggers.add(trigger)
            triggerCacheManager.updateTriggerCache(currentTriggers)
        }
    }

    fun updateTrigger(trigger: TriggerSettings) {
        viewModelScope.launch {
            val currentTriggers = _triggerSettings.value.toMutableList()
            currentTriggers.map {
                if (it.id == trigger.id) trigger else it
            }
            triggerCacheManager.updateTriggerCache(currentTriggers)
        }
    }

    fun deleteTrigger(trigger: TriggerSettings) {
        viewModelScope.launch {
            val currentTriggers = _triggerSettings.value.toMutableList()
            currentTriggers.filter { it.id != trigger.id }
            triggerCacheManager.updateTriggerCache(currentTriggers)
        }
    }
}