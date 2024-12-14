package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zpi.musicassistant.backend.domain.TriggersRepository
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
    private val triggerCacheManager: TriggerCacheManager,
    private val triggersRepository: TriggersRepository
): ViewModel(){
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
                triggersRepository.updateTriggers(_triggerSettings.value)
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
            val updatedTriggers = currentTriggers.map {
                if (it.id == trigger.id) trigger else it
            }
            triggerCacheManager.updateTriggerCache(updatedTriggers)
        }
    }

    fun updateTriggers(triggers: List<TriggerSettings>) {
        viewModelScope.launch {
//            Log.d("TriggersViewModel", "Triggers before update: ${triggerSettings.value}")
            triggerCacheManager.updateTriggerCache(triggers)
//            Log.d("TriggersViewModel", "Triggers after update: ${triggerSettings.value}")
        }
    }

    fun deleteTrigger(trigger: TriggerSettings) {
        viewModelScope.launch {
            val currentTriggers = _triggerSettings.value.toMutableList()
//            Log.d("TriggersViewModel", "Triggers before delete: $currentTriggers")
            val updatedTriggers = currentTriggers.filter { it.id != trigger.id }
            // Reassign priority levels to ensure they remain sequential
            val reindexTriggers = updatedTriggers
                .sortedBy { it.priorityLevel }
                .mapIndexed { index, trigger ->
                    trigger.copy(priorityLevel = index + 1)
                }
//            Log.d("TriggersViewModel", "Triggers after delete: $reindexTriggers")
            triggerCacheManager.updateTriggerCache(reindexTriggers)
        }
    }

    fun deleteAllTriggers() {
        viewModelScope.launch {
            triggerCacheManager.updateTriggerCache(emptyList())
        }
    }
}