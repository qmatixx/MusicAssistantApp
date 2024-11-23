package com.zpi.musicassistant.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.wearable.MessageClient
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.MessageRepository
import com.zpi.musicassistant.data.PlayerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class SongsViewModel @Inject constructor(
    private val connectionRepository: ConnectionRepository,
    private val messageRepository: MessageRepository
): ViewModel(){

    private val _playerState = MutableStateFlow(PlayerState(isPlaying = false))
    val playerState: StateFlow<PlayerState> = _playerState

    private val messageListener = MessageClient.OnMessageReceivedListener { messageEvent ->
        viewModelScope.launch {
            when (messageEvent.path) {
                "/song/play" -> {
                    receivePlay(messageEvent.data)
                }
                "/song/pause" -> {
                    receivePause(messageEvent.data)
                }
                else -> {
                    Log.d("SongsViewModel", "Unknown message path: ${messageEvent.path}")
                }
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

    fun sendPlay() {
        sendMessage("/song/play", null)
    }

    fun sendPause() {
        sendMessage("/song/pause", null)
    }

    fun sendNext() {
        sendMessage("/song/next", null)
    }

    fun sendPrevious() {
        sendMessage("/song/previous", null)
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

    private suspend fun receivePlay(payload: ByteArray?) {
        receiveMessage(true, payload)
    }

    private suspend fun receivePause(payload: ByteArray?) {
        receiveMessage(false, payload)
    }

    private suspend fun receiveMessage(isPlaying: Boolean, payload: ByteArray?) {
        payload?.let {
            try{
                val songJson = JSONObject(payload.toString(Charsets.UTF_8))
                val title = songJson.getString("title")
                val artists = songJson.getString("artists")
//                _playerState.value = PlayerState(isPlaying, title, artists)
                updatePlayerState(isPlaying, title, artists)
            } catch (e: Exception) {
                Log.e("SongsViewModel", "Error parsing payload", e)
            }
        }
        // Update only the player state if payload is null or error occurred
        updatePlayerState(isPlaying)
    }

    private fun updatePlayerState(
        isPlaying: Boolean,
        title: String? = null,
        artists: String? = null
    ) {
        _playerState.value = _playerState.value.copy(
            isPlaying = isPlaying,
            title = title ?: _playerState.value.title,
            artists = artists ?: _playerState.value.artists
        )
    }
}