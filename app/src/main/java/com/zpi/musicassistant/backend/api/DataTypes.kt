package com.zpi.musicassistant.backend.api

import com.google.gson.annotations.SerializedName

data class Profile(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("icon") val icon: ProfileImage?,
    @SerializedName("characteristics") val characteristics: List<Characteristic>?
)

data class ProfileImage(
    @SerializedName("url") val url: String,
    @SerializedName("height") val height: Int?,
    @SerializedName("width") val width: Int?
)

data class Characteristic(
    @SerializedName("name") val name: CharacteristicName,
    @SerializedName("value") val value: Float
)

enum class CharacteristicName(val value: String) {
    ACOUSTICNESS("acousticness"),
    DANCEABILITY("danceability"),
    ENERGY("energy"),
    INSTRUMENTALNESS("instrumentalness"),
    LIVENESS("liveness"),
    LOUDNESS("loudness"),
    SPEECHINESS("speechiness"),
    TEMPO("tempo"),
    VALENCE("valence");

    override fun toString(): String {
        return value
    }
}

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