package com.zpi.musicassistant

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

const val TAG_HS = "MusicAssistantHS"
const val PERMISSION_ACT_REC = android.Manifest.permission.ACTIVITY_RECOGNITION
const val PERMISSION_BS = android.Manifest.permission.BODY_SENSORS
//const val PERMISSION_BS_BACK = android.Manifest.permission.BODY_SENSORS_BACKGROUND

@HiltAndroidApp
class MusicAssistantApp : Application() {
}