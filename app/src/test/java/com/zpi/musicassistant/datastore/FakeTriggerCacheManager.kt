//package com.zpi.musicassistant.datastore
//
//import com.zpi.musicassistant.TriggerCache
//import com.zpi.musicassistant.data.TriggerSettings
//import com.zpi.musicassistant.interfaces.ITriggerCacheManager
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.update
//
//class FakeTriggerCacheManager : ITriggerCacheManager {
//
//    private val _triggerCache = MutableStateFlow<List<TriggerCache>>(emptyList())
//    override val triggerCache: Flow<List<TriggerCache>> = _triggerCache.asStateFlow()
//
//    override suspend fun updateTriggerCache(triggers: List<TriggerCache>) {
//        _triggerCache.value = triggers
//    }
//
//    override suspend fun addTrigger(trigger: TriggerCache) {
//        _triggerCache.update { currentCache ->
//            currentCache + trigger
//        }
//    }
//
//    override suspend fun updateTrigger(triggerId: String, updatedTrigger: TriggerCache) {
//        _triggerCache.update { currentCache ->
//            currentCache.map {
//                if (it.id == triggerId) updatedTrigger else it
//            }
//        }
//    }
//}
