package com.zpi.musicassistant.data

import android.content.Context
import android.util.Log
import androidx.concurrent.futures.await
import androidx.health.services.client.PassiveMonitoringClient
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.PassiveListenerConfig
import androidx.health.services.client.getCapabilities
import com.zpi.musicassistant.TAG_HS
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class HealthServicesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val passiveMonitoringClient: PassiveMonitoringClient
) {

    private suspend fun getDeviceCapabilities(): Set<DataType<*,*>> {
        val capabilities = passiveMonitoringClient.getCapabilities()
        return capabilities.supportedDataTypesPassiveMonitoring
    }

    private suspend fun getCapabilities(triggers: List<Trigger>): Set<DataType<*,*>> {
        val deviceCapabilities = getDeviceCapabilities()
        Log.d(TAG_HS, "Device capabilities: $deviceCapabilities")
        val appSupportedDataTypeNames = triggers.mapNotNull { it.getDataType()?.name }.toSet()

        return deviceCapabilities.filter { dataType ->
            dataType.name in appSupportedDataTypeNames
        }.toSet()
    }

    suspend fun registerForData(triggers: List<Trigger>) {
        val dataTypes = getCapabilities(triggers)
        if (dataTypes.isEmpty()) {
            Log.w(TAG_HS, "No supported data types found for the given triggers.")
            return // Early return if no data types are available
        }
        Log.d(TAG_HS, "Supported data types: $dataTypes")

        val passiveListenerConfig = PassiveListenerConfig.builder()
            .setDataTypes(dataTypes)
            .setShouldUserActivityInfoBeRequested(false)
            .build()

        Log.i(TAG_HS, "Registering HS listener for $dataTypes")

        passiveMonitoringClient.setPassiveListenerServiceAsync(
            PassiveDataService::class.java,
            passiveListenerConfig
        ).await()
    }

    suspend fun unregisterFromData() {
        Log.i(TAG_HS, "Unregistering HS listener")
        passiveMonitoringClient.clearPassiveListenerCallbackAsync().await()
    }
}