package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.wearable.MessageClient
import com.zpi.musicassistant.backend.api.Song
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository,
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _receivedMessage = MutableStateFlow<String?>(null)
    val receivedMessage: StateFlow<String?> = _receivedMessage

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
            else -> {
                Log.d("MessageViewModel", "Unknown message path: ${messageEvent.path}")
            }
        }
    }

    // init block for immediate execution when viewModel is created
    init {
        messageRepository.addMessageReceivedListener(messageListener)
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up listener when ViewModel is cleared
        messageRepository.removeMessageReceivedListener(messageListener)
    }

    fun clearReceivedMessage() {
        _receivedMessage.value = null
    }

    fun sendPlayPause(song: Song?, isPlaying: Boolean) {
        val path = if (isPlaying) "/song/play" else "/song/pause"
        val payload = song?.let { prepareSongPayload(song) }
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

    private fun prepareSongPayload(song: Song): ByteArray {
        val songDetails = """
            {
                "title": "${song.title}",
                "artists": "${song.artists}"
            }
        """.trimIndent()
        return songDetails.toByteArray(Charsets.UTF_8)
    }
}