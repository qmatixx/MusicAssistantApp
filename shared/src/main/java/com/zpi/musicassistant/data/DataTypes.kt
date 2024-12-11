package com.zpi.musicassistant.data

import kotlinx.serialization.Serializable

// Profile data representation needed by triggers and wear module
@Serializable
data class WearProfile (
    val id: String,
    val name: String
)

// Used as a domain trigger in app module
@Serializable
data class TriggerSettings (
    val id: String,
    val dataType: String, // stores TriggerDataType key
    val threshold: Double,
    val comparisonType: String, // stores TriggerComparisonType key
    val priorityLevel: Int, // Lower values are higher priority
    val assignedProfile: WearProfile
)

data class TriggerUserData(
    val dataType: String = "",
    val threshold: Double? = null,
    val comparisonType: String = "",
)

// Key is used for identification and conversion in between modules,
// displayName is used for UI display
enum class TriggerDataType(val key: String, val displayName: String) {
    HEART_RATE_BPM("HEART_RATE_BPM", "Heart Rate (BPM)"),
    DISTANCE("DISTANCE", "Distance (meters)"),
    WALKING("WALKING", "Walking (steps)");

    companion object {
        fun fromKey(key: String): TriggerDataType? = entries.find { it.key == key }

        fun fromDisplayName(displayName: String): TriggerDataType? = entries.find {
            it.displayName == displayName

        }
        fun getDisplayNames(): List<String> = entries.map { it.displayName }
    }
}

enum class TriggerComparisonType(val key: String, val displayName: String) {
    GREATER_THAN("GREATER_THAN", ">"),
    GREATER_THAN_OR_EQUAL("GREATER_THAN_OR_EQUAL", ">="),
    LESS_THAN("LESS_THAN", "<"),
    LESS_THAN_OR_EQUAL("LESS_THAN_OR_EQUAL", "<=");

    companion object {
        fun fromKey(key: String): TriggerComparisonType? {
            return entries.firstOrNull { it.key == key }
        }

        fun fromDisplayName(displayName: String): TriggerComparisonType? {
            return entries.firstOrNull { it.displayName == displayName }
        }

        fun getDisplayNames(): List<String> = entries.map { it.displayName }
    }
}
