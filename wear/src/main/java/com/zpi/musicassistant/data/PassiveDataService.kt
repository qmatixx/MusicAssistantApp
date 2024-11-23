package com.zpi.musicassistant.data

import android.util.Log
import androidx.health.services.client.PassiveListenerService
import androidx.health.services.client.data.DataPointContainer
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

//    // TODO temporary, remove when available trigger fetching is implemented
//    private val triggers = mutableListOf<Trigger>(
//        Trigger("HEART_RATE_BPM", 70.0, ComparisonType.GREATER_THAN),
//        Trigger("RUNNING", 10.0, ComparisonType.GREATER_THAN_OR_EQUAL),
//        Trigger("WALKING", 290.0, ComparisonType.GREATER_THAN_OR_EQUAL),
//    )

    private fun catchTriggers(dataPointContainer: DataPointContainer, triggers: List<Trigger>) {
//        triggers.forEach { trigger ->
//            val triggerDataType = trigger.getDataType()
//            triggerDataType?.let {
//                if (it is AggregateDataType<*, *>) {
//                    dataPointContainer.getData(it).forEach { dataPoint ->
//                    }
//                } else if (it is DeltaDataType<*, *>) {
//                    val data = dataPointContainer.getData(it)
//                    // Process the data as needed
//                }
//            }
//        }
        // Gather detected triggers with timestamps
        val detectedTriggers = mutableListOf<TriggerEvent>()

        dataPointContainer.sampleDataPoints.forEach { sampleDataPoint ->
            triggers.forEach { trigger ->
                val triggerDataType = trigger.getDataType()
                triggerDataType?.let {
                    if (triggerDataType.name == sampleDataPoint.dataType.name) {
                        if (trigger.isTriggered(sampleDataPoint.value)) {

                            val value = anyToDouble(sampleDataPoint.value)!!
                            val timestamp = System.currentTimeMillis()
                            detectedTriggers.add(TriggerEvent(trigger, value, timestamp))

                            Log.i(TAG_HS, "Trigger detected: ${trigger.dataType} " +
                                    ", value = ${sampleDataPoint.value}, at $timestamp")
                        }
                    }
                }
            }
        }

        dataPointContainer.intervalDataPoints.forEach { intervalDataPoint ->
            triggers.forEach { trigger ->
                val triggerDataType = trigger.getDataType()
                triggerDataType?.let {
                    if (triggerDataType.name == intervalDataPoint.dataType.name) {
                        if (trigger.isTriggered(intervalDataPoint.value)) {

                            val value = anyToDouble(intervalDataPoint.value)!!
                            val timestamp = System.currentTimeMillis()
                            detectedTriggers.add(TriggerEvent(trigger, value, timestamp))

                            Log.i(TAG_HS, "Trigger detected: ${trigger.dataType} " +
                                    ", value = ${intervalDataPoint.value}, at $timestamp")
                        }
                    }
                }

            }
        }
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