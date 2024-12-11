package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.wearable.MessageClient
import com.zpi.musicassistant.backend.api.Song
import com.zpi.musicassistant.backend.api.Track
import com.zpi.musicassistant.backend.domain.TriggersRepository
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.MessageRepository
import com.zpi.musicassistant.data.TriggerSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository,
    private val messageRepository: MessageRepository,
    private val triggersRepository: TriggersRepository
) : ViewModel() {
    // Defined as an alternative for repository which would communicate with SongsViewModel
    private val _receivedMessage = MutableStateFlow<String?>(null)
    val receivedMessage: StateFlow<String?> = _receivedMessage

    // Trigger message handling defined properly through repository
    private val triggers = triggersRepository.triggers


    private val messageListener = MessageClient.OnMessageReceivedListener { messageEvent ->
        when(messageEvent.path) {
            "/song/play" -> {
                viewModelScope.launch {
                    _receivedMessage.value = "play"
                }
            }
            "/song/pause" -> {
                viewModelScope.launch {
                    _receivedMessage.value = "pause"
                }
            }
            "/song/previous" -> {
                viewModelScope.launch {
                    _receivedMessage.value = "previous"
                }
            }
            "/song/next" -> {
                viewModelScope.launch {
                    _receivedMessage.value = "next"
                }
            }
            "/triggers/request" -> {
                // When request from wearable is received, simply send current triggers list
                sendTriggersUpdate(triggers.value)
            }
            "/triggers/switch_profile" -> {
                // TODO switch currently playing profile of given id
            }
            else -> {
                Log.d("MessageViewModel", "Unknown message path: ${messageEvent.path}")
            }
        }
    }

    fun clearReceivedMessage() {
        _receivedMessage.value = null
    }

    // Observe triggers list changes emitted by TriggersViewModel via TriggersRepository
    // And send updates to the wearable
    private fun onDetectedTriggersChange() {
        viewModelScope.launch {
            triggers.collect { newTriggers ->
                sendTriggersUpdate(newTriggers)
            }
        }
    }

    // init block for immediate execution when viewModel is created
    init {
        messageRepository.addMessageReceivedListener(messageListener)
        onDetectedTriggersChange()
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up listener when ViewModel is cleared
        messageRepository.removeMessageReceivedListener(messageListener)
    }

    fun sendPlayPause(track: Track?, isPlaying: Boolean) {
        val path = if (isPlaying) "/song/play" else "/song/pause"
        val payload = track?.let { prepareSongPayload(track) }
        sendMessage(path, payload)
    }

    private fun sendTriggersUpdate(triggers: List<TriggerSettings>) {
        val path = "/triggers/update"
        val payload = prepareTriggersListPayload(triggers)
        Log.d("MessageViewModel", "Sending message to wearable with triggers update")
        sendMessage(path, payload)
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
                    Log.e("MessageViewModel", "Error sending message by $path", e)
                }
            } else {
                Log.d("MessageViewModel", "No nearby nodes found")
            }
        }
    }

    private fun prepareSongPayload(track: Track): ByteArray {
        // TODO add current profile info to payload (id and name)
        val songDetails = """
            {
                "title": "${track.name}",
                "artists": "${track.artists.joinToString(", ") { it.name }}"
            }
        """.trimIndent()
        return songDetails.toByteArray(Charsets.UTF_8)
    }

    private fun prepareTriggersListPayload(triggers: List<TriggerSettings>): ByteArray {
        val serializer = ListSerializer(TriggerSettings.serializer())
        val json = Json.encodeToString(serializer, triggers)
        return json.toByteArray(Charsets.UTF_8)
    }
}