package com.zpi.musicassistant.data

import android.util.Log
import androidx.health.services.client.PassiveListenerService
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import com.zpi.musicassistant.TAG_HS
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class PassiveDataService : PassiveListenerService() {

    @Inject lateinit var triggerRepository: TriggersRepository
    private var triggers: List<Trigger> = emptyList()

    override fun onCreate() {
        super.onCreate()

        // Observe triggerRepository.activeTriggers and update triggers when it changes
        triggerRepository.activeTriggers
            .onEach { newTriggers -> triggers = newTriggers }
            .launchIn(CoroutineScope(Dispatchers.IO))
    }

    override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
        Log.d(TAG_HS, "New data points received: $dataPoints")
        catchTriggers(dataPoints, triggers)
    }

    private fun catchTriggers(dataPointContainer: DataPointContainer, triggers: List<Trigger>) {
        // Gather detected triggers with timestamps
        val detectedTriggers = mutableListOf<TriggerEvent>()

        fun <T> processDataPoints(
            dataPoints: List<T>,
            getValue: (T) -> Double?,
            getDataType: (T) -> DataType<*,*>
        ) {
            dataPoints.forEach { dataPoint ->
                triggers.forEach { trigger ->
                    val triggerDataType = trigger.getDataType()
                    triggerDataType?.let {
                        if (triggerDataType.name == getDataType(dataPoint).name) {
                            val value = getValue(dataPoint)
                            if (value != null && trigger.isTriggered(value)) {
                                val timestamp = System.currentTimeMillis()
                                detectedTriggers.add(TriggerEvent(trigger, value, timestamp))

                                Log.i(TAG_HS, "Trigger detected: ${trigger.dataType} " +
                                        ", value = $value, at $timestamp")
                            }
                        }
                    }
                }
            }
        }

        processDataPoints(
            dataPoints = dataPointContainer.sampleDataPoints,
            getValue = { anyToDouble(it.value) },
            getDataType = { it.dataType }
        )

        processDataPoints(
            dataPoints = dataPointContainer.intervalDataPoints,
            getValue = { anyToDouble(it.value) },
            getDataType = { it.dataType }
        )

//        dataPointContainer.sampleDataPoints.forEach { sampleDataPoint ->
//            triggers.forEach { trigger ->
//                val triggerDataType = trigger.getDataType()
//                triggerDataType?.let {
//                    if (triggerDataType.name == sampleDataPoint.dataType.name) {
//                        if (trigger.isTriggered(sampleDataPoint.value)) {
//
//                            val value = anyToDouble(sampleDataPoint.value)!!
//                            val timestamp = System.currentTimeMillis()
//                            detectedTriggers.add(TriggerEvent(trigger, value, timestamp))
//
//                            Log.i(TAG_HS, "Trigger detected: ${trigger.dataType} " +
//                                    ", value = ${sampleDataPoint.value}, at $timestamp")
//                        }
//                    }
//                }
//            }
//        }
//
//        dataPointContainer.intervalDataPoints.forEach { intervalDataPoint ->
//            triggers.forEach { trigger ->
//                val triggerDataType = trigger.getDataType()
//                triggerDataType?.let {
//                    if (triggerDataType.name == intervalDataPoint.dataType.name) {
//                        if (trigger.isTriggered(intervalDataPoint.value)) {
//
//                            val value = anyToDouble(intervalDataPoint.value)!!
//                            val timestamp = System.currentTimeMillis()
//                            detectedTriggers.add(TriggerEvent(trigger, value, timestamp))
//
//                            Log.i(TAG_HS, "Trigger detected: ${trigger.dataType} " +
//                                    ", value = ${intervalDataPoint.value}, at $timestamp")
//                        }
//                    }
//                }
//
//            }
//        }
        // Notify repository of detected triggers in current data batch
        triggerRepository.reportTriggerEvents(events = detectedTriggers)
    }

    private fun anyToDouble(value: Any): Double? {
        return when (value) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
    }
}