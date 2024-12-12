package com.zpi.musicassistant.interfaces

interface IPreferencesManager {
    fun getOrCreateSalt(): String
}
