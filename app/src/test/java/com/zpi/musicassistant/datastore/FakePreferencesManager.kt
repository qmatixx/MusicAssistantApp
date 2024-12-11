package com.zpi.musicassistant.datastore

import com.zpi.musicassistant.interfaces.IPreferencesManager

class FakePreferencesManager : IPreferencesManager {

    private var salt: String? = null

    override fun getOrCreateSalt(): String {
        return salt ?: run {
            val defaultSalt = "default_fake_salt"
            salt = defaultSalt
            defaultSalt
        }
    }
}
