package com.zpi.musicassistant.data

import androidx.health.services.client.data.ComparisonType
import androidx.health.services.client.data.DataType

data class PlayerState (
    val isPlaying: Boolean,
    val title: String? = null,
    val artists: String? = null
)

// Define trigger data types here
enum class TriggerDataType(val key: String, val dataType: DataType<*, *>) {
    HEART_RATE_BPM("HEART_RATE_BPM", DataType.HEART_RATE_BPM),
    RUNNING("RUNNING", DataType.RUNNING_STEPS),
    WALKING("WALKING", DataType.STEPS),
    SPEED("SPEED", DataType.SPEED);


    companion object {
        fun mapToDataType(key: String): DataType<*, *>? {
            return entries.firstOrNull { it.key == key }?.dataType
        }
    }
}

data class Trigger (
    val dataType: String,
    val threshold: Double,
    val comparisonType: ComparisonType,
    val priorityLevel: Int, // Lower values are higher priority
    val assignedProfileId: Int
) {
    fun getDataType(): DataType<*,*>? {
        return TriggerDataType.mapToDataType(dataType)
    }

    fun isTriggered(value: Any): Boolean {
        val number = anyToDouble(value) ?: return false
        return when (comparisonType) {
            ComparisonType.GREATER_THAN_OR_EQUAL -> number >= threshold
            ComparisonType.GREATER_THAN -> number > threshold
            ComparisonType.LESS_THAN -> number < threshold
            ComparisonType.LESS_THAN_OR_EQUAL -> number <= threshold
            else -> false
        }
    }

    private fun anyToDouble(value: Any): Double? {
        return when (value) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
    }
}

data class TriggerEvent(
    val trigger: Trigger,
    val eventValue: Double,
    var timestamp: Long,
    var display: Boolean
) {
    override fun toString(): String {
        val comparisonString = when(trigger.comparisonType) {
            ComparisonType.GREATER_THAN_OR_EQUAL -> ">="
            ComparisonType.GREATER_THAN -> ">"
            ComparisonType.LESS_THAN -> "<"
            ComparisonType.LESS_THAN_OR_EQUAL -> "<="
            else -> ""
        }
        return "TriggerEvent(${trigger.dataType} of value $eventValue $comparisonString " +
                "${trigger.threshold}, timestamp=$timestamp, display=$display)"
    }
}