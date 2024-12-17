package com.zpi.musicassistant.interfaces

import com.zpi.musicassistant.TriggerCache
import com.zpi.musicassistant.data.TriggerSettings
import kotlinx.coroutines.flow.Flow

interface ITriggerCacheManager {
    val triggerCache: Flow<TriggerCache>

    suspend fun updateTriggerCache(triggers: List<TriggerSettings>)
    suspend fun addTrigger(trigger: TriggerSettings)
}
