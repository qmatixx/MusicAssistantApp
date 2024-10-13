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
    @SerializedName("name") val name: String,
    @SerializedName("value") val value: Float
)