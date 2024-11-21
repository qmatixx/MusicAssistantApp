@file:Suppress("DEPRECATION")

package com.zpi.musicassistant.datastore

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(context: Context) {

    private val sharedPreferences = EncryptedSharedPreferences.create(
        "secure_prefs",
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val saltKey = "hash_salt"

    fun getOrCreateSalt(): String {
        return sharedPreferences.getString(saltKey, null) ?: run {
            storeSalt("d00a90194b5024c0fa2a3380756991ef")
            "d00a90194b5024c0fa2a3380756991ef"
        }
    }

    private fun storeSalt(salt: String) {
        sharedPreferences.edit().putString(saltKey, salt).apply()
    }
}
