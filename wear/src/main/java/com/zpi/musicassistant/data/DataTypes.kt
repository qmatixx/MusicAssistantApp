package com.zpi.musicassistant.data

import androidx.health.services.client.data.ComparisonType
import androidx.health.services.client.data.DataType

data class PlayerState (
    val isPlaying: Boolean,
    val title: String? = null,
    val artists: String? = null
)

// Trigger health services data types
enum class TriggerHSDataType(val key: String, val dataType: DataType<*, *>) {
    HEART_RATE_BPM(TriggerDataType.HEART_RATE_BPM.key, DataType.HEART_RATE_BPM),
    DISTANCE(TriggerDataType.DISTANCE.key, DataType.DISTANCE),
    WALKING(TriggerDataType.WALKING.key, DataType.STEPS);

    companion object {
//        fun toHSDataType(key: String): DataType<*, *>? {
//            return entries.firstOrNull { it.key == key }?.dataType
//        }
        fun fromHSDataType(dataType: DataType<*, *>): TriggerHSDataType? {
            return entries.firstOrNull { it.dataType == dataType }
        }
        fun fromKey(key: String): TriggerHSDataType? {
            return entries.firstOrNull { it.key == key }
        }
    }
}

enum class TriggerHSComparisonType(val key: String, val comparisonType: ComparisonType) {
    GREATER_THAN(
        TriggerComparisonType.GREATER_THAN.key,
        ComparisonType.GREATER_THAN
    ),
    GREATER_THAN_OR_EQUAL(
        TriggerComparisonType.GREATER_THAN_OR_EQUAL.key,
        ComparisonType.GREATER_THAN_OR_EQUAL
    ),
    LESS_THAN(
        TriggerComparisonType.LESS_THAN.key,
        ComparisonType.LESS_THAN
    ),
    LESS_THAN_OR_EQUAL(
        TriggerComparisonType.LESS_THAN_OR_EQUAL.key,
        ComparisonType.LESS_THAN_OR_EQUAL
    );

    companion object {
        fun fromComparisonType(comparisonType: ComparisonType): TriggerHSComparisonType? {
            return entries.firstOrNull { it.comparisonType == comparisonType }
        }
        fun fromKey(key: String): TriggerHSComparisonType? {
            return entries.firstOrNull { it.key == key }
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
//        return TriggerHSDataType.toHSDataType(dataType)
        return TriggerHSDataType.fromKey(dataType)?.dataType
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