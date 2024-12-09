package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.health.services.client.data.ComparisonType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.wearable.MessageClient
import com.zpi.musicassistant.TAG_HS
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.HealthServicesRepository
import com.zpi.musicassistant.data.MessageRepository
import com.zpi.musicassistant.data.TRIGGER_COOLDOWN
import com.zpi.musicassistant.data.Trigger
import com.zpi.musicassistant.data.TriggerEvent
import com.zpi.musicassistant.data.TriggersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TriggersViewModel @Inject constructor(
    private val healthServicesRepository: HealthServicesRepository,
    private val connectionRepository: ConnectionRepository,
    private val messageRepository: MessageRepository,
    private val triggersRepository: TriggersRepository
) : ViewModel() {

    // TODO temporary, remove when available trigger fetching is implemented
    private val triggers = mutableListOf<Trigger>(
        Trigger("HEART_RATE_BPM", 80.0, ComparisonType.GREATER_THAN, 1, 1),
        Trigger("RUNNING", 10.0, ComparisonType.GREATER_THAN_OR_EQUAL, 2, 2),
        Trigger("WALKING", 10.0, ComparisonType.GREATER_THAN_OR_EQUAL, 3, 3),
    )
    // TODO temporary, remove when currently playing profile fetching is implemented
    private val currentProfileId = 2

    // State flow detecting trigger events updates
    // provided by PassiveDataService via triggersRepository
    private val detectedTriggerEvents = triggersRepository.detectedTriggerEvents

    // Variable to store trigger events from previous batch
    // Used to compare with new trigger events
    private var prevTriggerEvents: List<TriggerEvent> = emptyList()

    // MutableStateFlow and StateFlow to expose TriggerEvent (the one to be displayed) to UI
    private val _triggerEventToDisplay = MutableStateFlow<TriggerEvent?>(null)
    val triggerEventToDisplay: StateFlow<TriggerEvent?> = _triggerEventToDisplay


    private val messageListener = MessageClient.OnMessageReceivedListener { messageEvent ->
        viewModelScope.launch {
            when (messageEvent.path) {
                "/profile/play" -> {
                    receiveProfilePlay(messageEvent.data)
                }
                "/trigger/supported" -> {
                    receiveTriggers(messageEvent.data)
                }
                else -> {
                    Log.d("TriggersViewModel", "Unknown message path: ${messageEvent.path}")
                }
            }
        }
    }

    // init block for immediate execution when viewModel is created
    init {
//        checkCapabilities()
//        viewModelScope.launch {
//            healthServicesRepository.registerForData(triggers)
//        }
        // TODO change the logic so it waits for message from phone app with triggers
        // TODO and updates them when message is received, unregisters and registers the listener
        onDetectedTriggerEventsChange()
        triggersRepository.updateActiveTriggers(triggers)
        messageRepository.addMessageReceivedListener(messageListener)
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up listener when ViewModel is cleared
        messageRepository.removeMessageReceivedListener(messageListener)
        unregisterFromTriggers()
    }

    private fun onDetectedTriggerEventsChange() {
        viewModelScope.launch {
            // collect makes sure the coroutine is running until the ViewModel is cleared
            detectedTriggerEvents.collect { newTriggerEvents ->
                val processedTriggerEvents = processNewTriggerEvents(
                    prevTriggerEvents,
                    newTriggerEvents
                )
                Log.i(TAG_HS, "Previous trigger events: $prevTriggerEvents")
                Log.i(TAG_HS, "Processed trigger events: $processedTriggerEvents")
                prevTriggerEvents = processedTriggerEvents
                // Get first and only trigger event that should be displayed
                _triggerEventToDisplay.value = processedTriggerEvents.firstOrNull { triggerEvent ->
                    triggerEvent.display
                }
            }
        }
    }

    private fun processNewTriggerEvents(
        prevTriggerEvents: List<TriggerEvent>,
        newTriggerEvents: List<TriggerEvent>
    ): List<TriggerEvent> {
        // Create a copy of newTriggerEvents and modify it further
        val result = newTriggerEvents.map { it.copy() }.toMutableList()

        result.forEach { currTE ->
            // If trigger is assigned to currently playing profile, don't display it
            if (currTE.trigger.assignedProfileId == currentProfileId) {
                currTE.display = false
            }
            // Get TE from previous batch with the same trigger dataType
            val prevTE = prevTriggerEvents.firstOrNull {
                it.trigger.dataType == currTE.trigger.dataType
            }
            prevTE?.let {
                // If this trigger was displayed last time, or
                // If the last time of prevTE display was less than TRIGGER_COOLDOWN ago, or
                // don't display it again
                if (it.display || (currTE.timestamp - it.timestamp < TRIGGER_COOLDOWN)) {
                    currTE.display = false
                }
                currTE.timestamp = it.timestamp
            } ?: run {
                // Trigger is detected first time since app launch, so cooldown doesn't apply
                currTE.timestamp = 0L
            }
        }

        // Add all TEs from previous batch that didn't occur in new batch with display = false
        val addPrevTEs = mutableListOf<TriggerEvent>()
        prevTriggerEvents.forEach { prevTE ->
            if (!result.any { it.trigger.dataType == prevTE.trigger.dataType }) {
                val prevTECopy = prevTE.copy(display = false)
                addPrevTEs.add(prevTECopy)
            }
        }
        result.addAll(addPrevTEs)

        // Find the most important trigger event
        val highestPriorityTE = result
            .filter { it.display } // Consider only those with display = true
            .minByOrNull { it.trigger.priorityLevel } // Find the most important one
        // Set timestamp of the most important TE to current time
        highestPriorityTE?.let { it.timestamp = System.currentTimeMillis() }
        // Set display = true for the most important TE, for the rest set display = false
        result.forEach { te ->
            te.display = (te == highestPriorityTE)
        }

        return result
    }

    fun registerForTriggers() {
        viewModelScope.launch {
            healthServicesRepository.registerForData(triggers)
        }
    }

    fun unregisterFromTriggers() {
        viewModelScope.launch {
            healthServicesRepository.unregisterFromData()
        }
    }

    // TODO implement
    private fun receiveProfilePlay(payload: ByteArray?) {}
    private fun receiveTriggers(payload: ByteArray?) {}
}