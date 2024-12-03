package com.zpi.musicassistant.data

data class WearProfile (
    val id: Int,
    val name: String
)

data class TriggerSettings (
    val id: String,
    val dataType: String,
    val threshold: Double,
    val comparisonType: String,
    val priorityLevel: Int, // Lower values are higher priority
    val assignedProfile: WearProfile?
)