package com.zpi.musicassistant.backend.api

import com.google.gson.annotations.SerializedName
import java.sql.Timestamp
import java.util.Date
import kotlin.time.Duration

data class Profile(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String,
    @SerializedName("icon") val icon: Int,
    @SerializedName("characteristics") val characteristics: List<Characteristic>?
)

//data class ProfileImage(
//    @SerializedName("url") val url: String,
//    @SerializedName("height") val height: Int?,
//    @SerializedName("width") val width: Int?
//)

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

data class Playback(
    @SerializedName("userID") val userID: String,
    @SerializedName("songID") val songId: String,
    @SerializedName("event") val event: Event,
    @SerializedName("eventDate") val eventDate: Long,
    @SerializedName("playbackTime") val playbackTime: Double
)

enum class Event {
    PLAY,
    PAUSE,
    NEXT,
    REPEAT,
    PREVIOUS
}

data class Song(
    @SerializedName("id") val id: String
)

data class Account(
    @SerializedName("spotify_id") val spotify_id: String
)

data class SongDetails(
    val id: String,
    val title: String,
    val artists: String,
    val imageUrl: String,
    val previewUrl: String
)