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
