package com.zpi.musicassistant.data

import android.content.Context
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.NodeClient
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.tasks.await
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ConnectionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val nodeClient: NodeClient
){
//    private val nodeClient: NodeClient = Wearable.getNodeClient(context)

    suspend fun isAnyDeviceConnected(): Boolean {
        val nodes = nodeClient.connectedNodes.await()
        return nodes.any { it.isNearby }
    }

    suspend fun fetchNearbyNodesIds(): List<String> {
        val nodes = nodeClient.connectedNodes.await()
        return nodes.filter { it.isNearby }.map { it.id }
    }

    suspend fun fetchAllNodesIds(): List<String> {
        val nodes = nodeClient.connectedNodes.await()
        return nodes.map { it.id }
    }
}