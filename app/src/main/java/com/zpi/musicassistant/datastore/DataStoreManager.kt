package com.zpi.musicassistant.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zpi.musicassistant.interfaces.IDataStoreManager
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class DataStoreManager @Inject constructor(context: Context) : IDataStoreManager {
    private val Context.dataStore by preferencesDataStore(name = "user_preferences")

    companion object {
        private val USER_ID_KEY = stringPreferencesKey("user_id")
    }

    private val dataStore = context.dataStore

    override val userId = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[USER_ID_KEY]
        }

    override suspend fun saveUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
        }
        Log.d("DataStoreManager", "User ID saved: $userId")
    }
}
