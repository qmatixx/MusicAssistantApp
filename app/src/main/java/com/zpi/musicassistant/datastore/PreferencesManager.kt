@file:Suppress("DEPRECATION")

package com.zpi.musicassistant.datastore

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.zpi.musicassistant.interfaces.IPreferencesManager
import com.zpi.musicassistant.utils.EnvConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(context: Context) : IPreferencesManager {

    private val sharedPreferences = EncryptedSharedPreferences.create(
        "secure_prefs",
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val saltKey = "hash_salt"
    private val salt = EnvConfig.salt

    override fun getOrCreateSalt(): String {
        return sharedPreferences.getString(saltKey, null) ?: run {
            storeSalt(salt)
            salt
        }
    }

    private fun storeSalt(salt: String) {
        sharedPreferences.edit().putString(saltKey, salt).apply()
    }
}
