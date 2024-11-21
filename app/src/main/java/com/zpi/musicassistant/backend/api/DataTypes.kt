package com.zpi.musicassistant.backend.api

import com.google.gson.annotations.SerializedName

data class Profile(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("user_id") val user_id: String? = null,
    @SerializedName("trigger_id") val trigger_id: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String,
    @SerializedName("icon") val icon: Int,
    @SerializedName("characteristics_id") val characteristics: List<Characteristic>? = null
)

data class AddProfileResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("profile") val profile: Profile
)

data class ProfileHomeScreen(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String,
    @SerializedName("icon") val icon: Int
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
    NEXT,
    PREVIOUS,
    PLAY,
    REPEAT,
    PAUSE
}

data class Song(
    @SerializedName("id") val id: String,
    @SerializedName("album_cover") val album_cover: String,
    @SerializedName("title") val title: String? = null,
    @SerializedName("artists") val artists: String? = null
)

data class Account(
    @SerializedName("public_id") val public_id: String
)

data class SongDetails(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("artists") val artists: String,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("previewUrl") val previewUrl: String
)

data class RecommendationTrack(
    @SerializedName("id") val id: String,
    @SerializedName("album_cover") val album_cover: String
)

data class TaskResult(
    @SerializedName("tracks") val tracks: List<RecommendationTrack>
)

data class RecommendationResponse(
    @SerializedName("task_id") val task_id: String,
    @SerializedName("task_status") val task_status: String,
    @SerializedName("task_result") val task_result: TaskResult?
)