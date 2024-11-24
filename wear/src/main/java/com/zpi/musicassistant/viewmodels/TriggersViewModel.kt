package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.health.services.client.data.ComparisonType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.wearable.MessageClient
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.HealthServicesRepository
import com.zpi.musicassistant.data.MessageRepository
import com.zpi.musicassistant.data.Trigger
import com.zpi.musicassistant.data.TriggersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
        Trigger("HEART_RATE_BPM", 80.0, ComparisonType.GREATER_THAN, 1),
        Trigger("RUNNING", 10.0, ComparisonType.GREATER_THAN_OR_EQUAL, 2),
        Trigger("WALKING", 290.0, ComparisonType.GREATER_THAN_OR_EQUAL, 3),
    )

    val detectedTriggerEvents = triggersRepository.detectedTriggerEvents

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
                    Log.d("SongsViewModel", "Unknown message path: ${messageEvent.path}")
                }
            }
        }
    }

    // init block for immediate execution when viewModel is created
    init {
        // healthServicesRepository.addObserver(this)
        checkCapabilities()
//        viewModelScope.launch {
//            healthServicesRepository.registerForData(triggers)
//        }
        // TODO change the logic so it waits for message from phone app with triggers
        // TODO and updates them when message is received, unregisters and registers the listener
        triggersRepository.updateActiveTriggers(triggers)
        messageRepository.addMessageReceivedListener(messageListener)
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up listener when ViewModel is cleared
        messageRepository.removeMessageReceivedListener(messageListener)
        unregisterFromTriggers()
        // healthServicesRepository.removeObserver(this)
    }

//    override fun onTriggerDetected(trigger: Trigger, timestamp: Long) {
//        Log.d("TriggersViewModel", "Trigger detected: ${trigger.dataType} at $timestamp")
//    }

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

    private fun receiveProfilePlay(payload: ByteArray?) {}
    private fun receiveTriggers(payload: ByteArray?) {}

    private fun checkCapabilities() {
        viewModelScope.launch {
            val cap = healthServicesRepository.getDeviceCapabilities()
            val appCap = healthServicesRepository.getCapabilities(triggers)
            Log.d("TriggersViewModel", "Capabilities: $cap")
            Log.d("TriggersViewModel", "App capabilities: $appCap")
        }
    }
}