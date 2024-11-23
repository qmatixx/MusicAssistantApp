package com.zpi.musicassistant.data

import android.content.Context
import android.util.Log
import androidx.concurrent.futures.await
import androidx.health.services.client.HealthServicesClient
import androidx.health.services.client.PassiveListenerCallback
import androidx.health.services.client.PassiveMonitoringClient
import androidx.health.services.client.clearPassiveListenerService
import androidx.health.services.client.data.ComparisonType
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.DataTypeCondition
import androidx.health.services.client.data.PassiveGoal
import androidx.health.services.client.data.PassiveListenerConfig
import androidx.health.services.client.getCapabilities
import androidx.health.services.client.setPassiveListenerService
import com.zpi.musicassistant.TAG_HS
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class HealthServicesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val passiveMonitoringClient: PassiveMonitoringClient
) {
//    private val observers = mutableListOf<TriggerObserver>()
//
//    fun addObserver(observer: TriggerObserver) {
//        if (!observers.contains(observer)) {
//            observers.add(observer)
//        }
//    }
//
//    fun removeObserver(observer: TriggerObserver) {
//        observers.remove(observer)
//    }
//
//    private fun notifyObservers(trigger: Trigger, timestamp: Long) {
//        observers.forEach { it.onTriggerDetected(trigger, timestamp) }
//    }

    suspend fun getDeviceCapabilities(): Set<DataType<*,*>> {
        val capabilities = passiveMonitoringClient.getCapabilities()
        return capabilities.supportedDataTypesPassiveMonitoring
    }

//    suspend fun getAllDeviceCapabilities(): Set<DataType<*,*>> {
//        val measureCap = healthServicesClient.measureClient.getCapabilities()
//        val exCap = healthServicesClient.exerciseClient.getCapabilities()
//    }

    suspend fun getCapabilities(triggers: List<Trigger>): Set<DataType<*,*>> {
        val deviceCapabilities = getDeviceCapabilities()
        val appSupportedDataTypeNames = triggers.mapNotNull { it.getDataType()?.name }.toSet()

        return deviceCapabilities.filter { dataType ->
            dataType.name in appSupportedDataTypeNames
        }.toSet()
    }

    suspend fun registerForData(
//        dataTypes: Set<DataType<*, *>>,
        triggers: List<Trigger>,
//        threshold: Double,
//        comparisonType: ComparisonType
    ) {
//        val goal by lazy {
//            val condition = DataTypeCondition(
//                dataType = DataType.HEART_RATE_BPM,
//                threshold = threshold,
//                comparisonType = comparisonType,
//            )
//            PassiveGoal(condition)
//        }
        // val dataTypes = triggers.mapNotNull{ it.getDataType() }.toSet()
        val dataTypes = getCapabilities(triggers)
        Log.i(TAG_HS, "Registering listener for $dataTypes")
        val passiveListenerConfig = PassiveListenerConfig.builder()
//            .setDailyGoals(setOf(goal))
            .setDataTypes(dataTypes)
            .setShouldUserActivityInfoBeRequested(false)
            .build()

//        val passiveListenerCallback: PassiveListenerCallback = object : PassiveListenerCallback {
//            override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
//                catchTriggers(dataPoints, triggers)
//            }
//        }

//        passiveMonitoringClient.setPassiveListenerCallback(
//            passiveListenerConfig,
//            passiveListenerCallback
//        )
        passiveMonitoringClient.setPassiveListenerServiceAsync(
            PassiveDataService::class.java,
            passiveListenerConfig
        ).await()
    }

    suspend fun unregisterFromData() {
//        passiveMonitoringClient.clearPassiveListenerService()
        Log.i(TAG_HS, "Unregistering listener")
        passiveMonitoringClient.clearPassiveListenerCallbackAsync().await()
    }
}