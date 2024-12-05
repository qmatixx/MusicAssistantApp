package com.zpi.musicassistant.data

import android.content.Context
import com.google.android.gms.wearable.MessageClient
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class MessageRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val messageClient: MessageClient
){
    suspend fun sendMessage(nodeId: String, path: String, payload: ByteArray? = null) {
        messageClient.sendMessage(nodeId, path, payload).await()
    }

//    suspend fun broadcastMessage(nodeIds: List<String>, path: String, payload: ByteArray? = null) {
//        nodeIds.forEach { nodeId ->
//            messageClient.sendMessage(nodeId, path, payload).await()
//        }
//    }

    fun addMessageReceivedListener(listener: MessageClient.OnMessageReceivedListener) {
        messageClient.addListener(listener)
    }

    fun removeMessageReceivedListener(listener: MessageClient.OnMessageReceivedListener) {
        messageClient.removeListener(listener)
    }
}