package com.zpi.musicassistant.backend.api

import com.google.gson.annotations.SerializedName

data class RateRequest(
    @SerializedName("userID") val userID: String,
    @SerializedName("songID") val songId: String,
    @SerializedName("rating") val rating: Int
)

data class EventHistory(
    @SerializedName("userID") val userId: String,
    @SerializedName("events") val events: List<Event>
)

data class Event(
    @SerializedName("songID") val songId: String,
    @SerializedName("eventType") val eventType: String,
    @SerializedName("timestamp") val timestamp: String
)

data class Song(
    @SerializedName("id") val id: String
)
