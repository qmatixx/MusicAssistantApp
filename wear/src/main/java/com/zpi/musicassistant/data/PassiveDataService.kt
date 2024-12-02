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

        detectedTriggers.addAll(
            processDataPoints(
                dataPoints = dataPointContainer.sampleDataPoints,
                triggers = triggers,
                getValue = { anyToDouble(it.value) },
                getDataType = { it.dataType }
            )
        )
        detectedTriggers.addAll(
            processDataPoints(
                dataPoints = dataPointContainer.intervalDataPoints,
                triggers = triggers,
                getValue = { anyToDouble(it.value) },
                getDataType = { it.dataType }
            )
        )

        // Remove same trigger type duplicates
        detectedTriggers.filterTriggersByDataType()

        // Notify repository of detected triggers in current data batch
        Log.i(TAG_HS, "Detected triggers: $detectedTriggers")
        triggerRepository.reportTriggerEvents(events = detectedTriggers)
    }

    private fun <T> processDataPoints(
        dataPoints: List<T>,
        triggers: List<Trigger>,
        getValue: (T) -> Double?,
        getDataType: (T) -> DataType<*,*>
    ): List<TriggerEvent> {
        val detectedEvents = mutableListOf<TriggerEvent>()

        dataPoints.forEach { dataPoint ->
            triggers.forEach { trigger ->
                val triggerDataType = trigger.getDataType()
                triggerDataType?.let {
                    if (triggerDataType.name == getDataType(dataPoint).name) {
                        val value = getValue(dataPoint)
                        if (value != null && trigger.isTriggered(value)) {
                            val timestamp = System.currentTimeMillis()
                            detectedEvents.add(TriggerEvent(trigger, value, timestamp, true))
                            // TODO temp logging, remove
//                            Log.i(TAG_HS, "Detected trigger before filtering: $trigger, value: $value")
                        }
                    }
                }
            }
        }
        return detectedEvents
    }

    // Remove duplicate events (triggers of the same DataType) and leave the ones with highest
    // value difference from threshold
    private fun MutableList<TriggerEvent>.filterTriggersByDataType() {
        val filteredEvents = this
            .groupBy { it.trigger.dataType } // Group TriggerEvents by their dataType
            .map { (_, eventsGroup) ->
                // For each group, find the event with the max difference from the threshold
                eventsGroup.maxByOrNull {
                    kotlin.math.abs(it.eventValue - it.trigger.threshold)
                }!!
            }
        // Clear and add the filtered results back into the mutable list
        this.clear()
        this.addAll(filteredEvents)
    }

    private fun anyToDouble(value: Any): Double? {
        return when (value) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
    }
}