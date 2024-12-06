package com.zpi.musicassistant.data

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.NodeClient
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.AvailabilityException
import com.google.android.gms.common.api.GoogleApi
import kotlinx.coroutines.tasks.await
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// Object for checking API availability
object ApiAvailability {
    suspend fun isAvailable(api: GoogleApi<*>): Boolean {
        return try {
            GoogleApiAvailability.getInstance()
                .checkApiAvailability(api)
                .await()

            true
        } catch (e: AvailabilityException) {
            Log.e(
                "ApiAvailability",
                "${api.javaClass.simpleName} API is not available on this device.",
            )
            false
        }
    }
}

class ConnectionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val nodeClient: NodeClient
){
    // Check if Wearable API is available on the device
    private suspend fun isWearableApiAvailable(context: Context): Boolean {
        val apiClient = Wearable.getCapabilityClient(context)
        return ApiAvailability.isAvailable(apiClient)
    }

    suspend fun isAnyDeviceConnected(): Boolean {
        if (!isWearableApiAvailable(context)) { return false }

        val nodes = nodeClient.connectedNodes.await()
        return nodes.any { it.isNearby }
    }

    suspend fun fetchNearbyNodesIds(): List<String> {
        if (!isWearableApiAvailable(context)) { return emptyList() }

        val nodes = nodeClient.connectedNodes.await()
        return nodes.filter { it.isNearby }.map { it.id }
    }

    suspend fun fetchAllNodesIds(): List<String> {
        if (!isWearableApiAvailable(context)) { return emptyList() }
        val nodes = nodeClient.connectedNodes.await()
        return nodes.map { it.id }
    }
}