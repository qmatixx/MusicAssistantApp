package com.zpi.musicassistant.data

data class WearProfile (
    val id: String,
    val name: String
)

data class TriggerSettings (
    val id: String,
    val dataType: String,
    val threshold: Double,
    val comparisonType: String,
    val priorityLevel: Int, // Lower values are higher priority
    val assignedProfile: WearProfile
)

data class TriggerUserData(
    val dataType: String = "",
    val threshold: Double? = null,
    val comparisonType: String = "",
)
