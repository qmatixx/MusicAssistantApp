package com.zpi.musicassistant.backend.api

import com.google.gson.annotations.SerializedName

data class Profile(
    @SerializedName("public_id") val public_id: String? = null,
    @SerializedName("user_public_id") val user_public_id: String? = null,
    @SerializedName("trigger_id") val trigger_id: Int? = null,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String,
    @SerializedName("icon") val icon: Int,
    @SerializedName("characteristics") val characteristics: Characteristic? = null,
    @SerializedName("created_at") val created_at: Long? = null
)

data class ProfileRequest(
    @SerializedName("trigger_id") val trigger_id: Int? = null,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String,
    @SerializedName("icon") val icon: Int,
    @SerializedName("characteristics") val characteristics: Characteristic? = null,
    @SerializedName("created_at") val created_at: Long? = null,
    @SerializedName("base_tack_ids") val base_tack_ids: List<String>? = null
)

//data class AddProfileResponse(
//    @SerializedName("success") val success: Boolean,
//    @SerializedName("profile") val profile: Profile
//)

data class ProfileHomeScreen(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String,
    @SerializedName("icon") val icon: Int,
    @SerializedName("created_at") val created_at: Long? = null,
)

data class Rating(
    @SerializedName("id") val id: String,
    @SerializedName("rating") val rating: Int
)

data class ProfileFromProto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("color") val color: String,
    @SerializedName("icon") val icon: Int,
    @SerializedName("created_at") val created_at: Long? = null,
    @SerializedName("current_track") var current_track: Int = 0,
    @SerializedName("tracks") var tracks: List<Track>,
    @SerializedName("ratings") var ratings: List<Rating> = emptyList()
)

data class Profiles(
    @SerializedName("profiles") val profiles: List<Profile>
)

data class Characteristic(
    @SerializedName("acousticness") val acousticness: Double,
    @SerializedName("danceability") val danceability: Double,
    @SerializedName("energy") val energy: Double,
    @SerializedName("instrumentalness") val instrumentalness: Double,
    @SerializedName("liveness") val liveness: Double,
    @SerializedName("loudness") val loudness: Double,
    @SerializedName("speechiness") val speechiness: Double,
    @SerializedName("tempo") val tempo: Double,
    @SerializedName("valence") val valence: Double,
    @SerializedName("tempo_normalized") val tempo_normalized: Double,
    @SerializedName("loudness_normalized") val loudness_normalized: Double,
)

data class RateRequest(
    @SerializedName("profile_public_id") val profile_public_id: String,
    @SerializedName("track_id") val track_id: String,
    @SerializedName("rating") val rating: Int
)

data class RateResponse(
    @SerializedName("profile_public_id") val profile_public_id: String,
    @SerializedName("track_id") val track_id: String,
    @SerializedName("rating") val rating: Int,
    @SerializedName("last_update") val ast_update: String
)

data class Playback(
    @SerializedName("profile_public_id") val profile_public_id: String,
    @SerializedName("track_id") val track_id: String,
    @SerializedName("event") val event: Event,
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("percent") val percent: Double
)

enum class Event {
    NEXT,
    PREVIOUS,
    REPEAT
}

data class Song(
    @SerializedName("id") val id: String,
    @SerializedName("album_cover") val album_cover: String,
    @SerializedName("title") val title: String? = null,
    @SerializedName("artists") val artists: String? = null,
    @SerializedName("duration_ms") val durationMs: Int
)

data class Account(
    @SerializedName("public_id") val public_id: String
)

//data class SongDetails(
//    @SerializedName("id") val id: String,
//    @SerializedName("title") val title: String,
//    @SerializedName("artists") val artists: String,
//    @SerializedName("imageUrl") val imageUrl: String,
//    @SerializedName("previewUrl") val previewUrl: String
//)

//data class RecommendationTrack(
//    @SerializedName("id") val id: String,
//    @SerializedName("album_cover") val album_cover: String
//)

data class RecommendationResponse(
    @SerializedName("task_id") val task_id: String,
    @SerializedName("task_status") val task_status: String,
    @SerializedName("task_result") val task_result: BatchWithRatings?
)

data class SurveyImages(
    @SerializedName("image_ids") val image_ids: List<String>
)

data class SurveyTracks(
    @SerializedName("track_ids") val track_ids: List<String>
)

data class Artist(
    @SerializedName("id") val id: String,
    @SerializedName("url") val url: String,
    @SerializedName("name") val name: String
)

data class Image(
    @SerializedName("url") val url: String,
    @SerializedName("width") val width: Int,
    @SerializedName("height") val height: Int
)

data class Album(
    @SerializedName("id") val id: String,
    @SerializedName("url") val url: String,
    @SerializedName("name") val name: String,
    @SerializedName("release_date") val releaseDate: String,
    @SerializedName("total_tracks") val totalTracks: Int,
    @SerializedName("artists") val artists: List<Artist>,
    @SerializedName("images") val images: List<Image>
)

data class Track(
    @SerializedName("id") val id: String,
    @SerializedName("url") val url: String,
    @SerializedName("name") val name: String,
    @SerializedName("duration_ms") val durationMs: Int,
    @SerializedName("explicit") val explicit: Boolean,
    @SerializedName("popularity") val popularity: Int,
    @SerializedName("preview_url") val previewUrl: String?,
    @SerializedName("album") val album: Album,
    @SerializedName("artists") val artists: List<Artist>
)

data class Batch(
    @SerializedName("tracks") val tracks: List<Track>
)

data class BatchWithRatings(
    @SerializedName("batch") val batch: Batch,
    @SerializedName("ratings") val ratings: Map<String, Int?>
)
