package com.zpi.musicassistant.viewmodels

import android.util.Log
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
import com.zpi.musicassistant.data.TriggerHSComparisonType
import com.zpi.musicassistant.data.TriggerHSDataType
import com.zpi.musicassistant.data.TriggerSettings
import com.zpi.musicassistant.data.TriggersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class TriggersViewModel @Inject constructor(
    private val healthServicesRepository: HealthServicesRepository,
    private val connectionRepository: ConnectionRepository,
    private val messageRepository: MessageRepository,
    private val triggersRepository: TriggersRepository
) : ViewModel() {
    private val _currentProfileId = MutableStateFlow<String>("")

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
                "/triggers/update" -> {
                    handleTriggersUpdateFromPhone(messageEvent.data)
                }
                "/profile/update" -> {
                    handleProfileUpdateFromPhone(messageEvent.data)
                }
                else -> {
                    Log.d("TriggersViewModel", "Unknown message path: ${messageEvent.path}")
                }
            }
        }
    }

    // init block for immediate execution when ViewModel is created
    init {
        // Observe trigger events changes emitted by TriggersRepository
        onDetectedTriggerEventsChange()
        // Add message listener for messages from phone app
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
                Log.d(TAG_HS, "Previous trigger events: $prevTriggerEvents")
                Log.d(TAG_HS, "Processed trigger events: $processedTriggerEvents")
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
            if (currTE.trigger.assignedProfile.id == _currentProfileId.value) {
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

    private fun registerForTriggers(newTriggers: List<Trigger>) {
        viewModelScope.launch {
            healthServicesRepository.registerForData(newTriggers)
        }
    }

    fun unregisterFromTriggers() {
        viewModelScope.launch {
            healthServicesRepository.unregisterFromData()
        }
    }

    private fun handleTriggersUpdateFromPhone(payload: ByteArray?) {
        payload?.let {
            val newTriggers = processTriggerSettingsPayload(it)
            unregisterFromTriggers()
            triggersRepository.updateActiveTriggers(newTriggers)
            if (newTriggers.isNotEmpty()) {
                registerForTriggers(newTriggers)
            }
        }
    }

    private fun handleProfileUpdateFromPhone(payload: ByteArray?) {
        viewModelScope.launch {
            payload?.let {
                try {
                    val json = JSONObject(payload.toString(Charsets.UTF_8))
                    val id = json.getString("profile_id")
                    val name = json.getString("profile_name")
                    _currentProfileId.value = id
                } catch (e: Exception) {
                    Log.e("TriggersViewModel", "Error parsing payload", e)
                }
            }
        }
    }

    private fun processTriggerSettingsPayload(payload: ByteArray): List<Trigger> {
        val serializer = ListSerializer(TriggerSettings.serializer())
        val json = String(payload, Charsets.UTF_8)
        val triggerSettingsList: List<TriggerSettings> = Json.decodeFromString(serializer, json)

        // Map TriggerSettings list into Trigger list and validate DataType and ComparisonType
        val triggersList: List<Trigger> = triggerSettingsList.mapNotNull { triggerSettings ->
            val isValidDataType = TriggerHSDataType.fromKey(triggerSettings.dataType) != null
            val comparisonType = TriggerHSComparisonType
                .fromKey(triggerSettings.comparisonType)?.comparisonType
            if (isValidDataType && comparisonType != null) {
                Trigger(
                    dataType = triggerSettings.dataType,
                    threshold = triggerSettings.threshold,
                    comparisonType = comparisonType,
                    priorityLevel = triggerSettings.priorityLevel,
                    assignedProfile = triggerSettings.assignedProfile
                )
            } else {
                null
            }
        }
        return triggersList
    }

    fun sendTriggersUpdateRequestToPhone() {
        sendMessage("/triggers/request", null)
    }

    fun sendProfileSwitchRequest(profileId: String) {
        sendMessage("/triggers/switch_profile", profileId.toByteArray())
    }

    private fun sendMessage(path: String, payload: ByteArray?) {
        viewModelScope.launch {
            val nearbyNodeId = connectionRepository.fetchNearbyNodesIds().firstOrNull()
            if (nearbyNodeId != null) {
                try {
                    messageRepository.sendMessage(
                        nodeId = nearbyNodeId,
                        path = path,
                        payload = payload
                    )
                } catch (e: Exception) {
                    Log.e("SongsViewModel", "Error sending message by $path", e)
                }
            } else {
                Log.d("SongsViewModel", "No nearby nodes found")
            }
        }
    }
}