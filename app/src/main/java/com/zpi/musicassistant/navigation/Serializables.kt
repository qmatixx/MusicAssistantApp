package com.zpi.musicassistant.navigation

import kotlinx.serialization.Serializable

// Serializable objects for navigation
@Serializable
object HomeScreen

@Serializable
object AddProfileScreen

@Serializable
data class ProfileDetailsScreen(
    val profileId: String
)

@Serializable
object SettingsScreen

@Serializable
object SongsScreen

@Serializable
object SurveyScreen

@Serializable
object TrackDetailsScreen