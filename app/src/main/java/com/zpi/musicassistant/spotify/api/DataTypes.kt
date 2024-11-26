package com.zpi.musicassistant.spotify.api

import com.google.gson.annotations.SerializedName

data class SpotifyUser(
    @SerializedName("id") val id: String,
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("country") val country: String?,
    @SerializedName("followers") val followers: Followers?,
    @SerializedName("images") val images: List<Image>?
)

data class Followers(
    @SerializedName("total") val total: Int
)

data class Image(
    @SerializedName("url") val url: String,
    @SerializedName("height") val height: Int?,
    @SerializedName("width") val width: Int?
)

data class TrackDetails(
    @SerializedName("album") val album: Album,
    @SerializedName("artists") val artists: List<Artist>,
    @SerializedName("available_markets") val availableMarkets: List<String>,
    @SerializedName("disc_number") val discNumber: Int,
    @SerializedName("duration_ms") val durationMs: Long,
    @SerializedName("explicit") val explicit: Boolean,
    @SerializedName("external_ids") val externalIds: ExternalIds,
    @SerializedName("external_urls") val externalUrls: ExternalUrls,
    @SerializedName("href") val href: String,
    @SerializedName("id") val id: String,
    @SerializedName("is_playable") val isPlayable: Boolean?,
    @SerializedName("name") val name: String,
    @SerializedName("popularity") val popularity: Int,
    @SerializedName("preview_url") val previewUrl: String?,
    @SerializedName("track_number") val trackNumber: Int,
    @SerializedName("type") val type: String,
    @SerializedName("uri") val uri: String,
    @SerializedName("is_local") val isLocal: Boolean
)

data class Album(
    @SerializedName("album_type") val albumType: String,
    @SerializedName("total_tracks") val totalTracks: Int,
    @SerializedName("available_markets") val availableMarkets: List<String>,
    @SerializedName("external_urls") val externalUrls: ExternalUrls,
    @SerializedName("href") val href: String,
    @SerializedName("id") val id: String,
    @SerializedName("images") val images: List<Image>,
    @SerializedName("name") val name: String,
    @SerializedName("release_date") val releaseDate: String,
    @SerializedName("release_date_precision") val releaseDatePrecision: String,
    @SerializedName("restrictions") val restrictions: Restrictions?,
    @SerializedName("type") val type: String,
    @SerializedName("uri") val uri: String,
    @SerializedName("artists") val artists: List<Artist>
)

data class Artist(
    @SerializedName("external_urls") val externalUrls: ExternalUrls,
    @SerializedName("href") val href: String,
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: String,
    @SerializedName("uri") val uri: String
)

data class ExternalIds(
    @SerializedName("isrc") val isrc: String?,
    @SerializedName("ean") val ean: String?,
    @SerializedName("upc") val upc: String?
)

data class ExternalUrls(
    @SerializedName("spotify") val spotify: String
)

data class Restrictions(
    @SerializedName("reason") val reason: String
)

//
//data class ArtistGenre(
//    val external_urls: ExternalUrls,
//    val followers: Followers,
//    val genres: List<String>,
//    val href: String,
//    val id: String,
//    val images: List<Image>,
//    val name: String,
//    val popularity: Int,
//    val type: String,
//    val uri: String
//)
//
//data class ExternalUrlsGenre(
//    val spotify: String
//)
//
//data class FollowersGenre(
//    val href: String?,
//    val total: Int
//)
//
//data class ImageGenre(
//    val url: String,
//    val height: Int,
//    val width: Int
//)
//data class AudioFeatures(
//    val danceability: Double,
//    val energy: Double,
//    val key: Int,
//    val loudness: Double,
//    val mode: Int,
//    val speechiness: Double,
//    val acousticness: Double,
//    val instrumentalness: Double,
//    val liveness: Double,
//    val valence: Double,
//    val tempo: Double,
//    val type: String,
//    val id: String,
//    val uri: String,
//    val track_href: String,
//    val analysis_url: String,
//    val duration_ms: Int,
//    val time_signature: Int
//)
