package com.zpi.musicassistant.datastore

import android.content.Context
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.zpi.musicassistant.Trigger
import com.zpi.musicassistant.TriggerCache
import com.zpi.musicassistant.data.TriggerSettings
import com.zpi.musicassistant.data.WearProfile
import com.zpi.musicassistant.interfaces.ITriggerCacheManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

object TriggerCacheSerializer : Serializer<TriggerCache> {
    override val defaultValue: TriggerCache = TriggerCache.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): TriggerCache {
        try {
            return TriggerCache.parseFrom(input)
        } catch (exception: Exception) {
            throw exception
        }
    }

    override suspend fun writeTo(t: TriggerCache, output: OutputStream) {
        t.writeTo(output)
    }
}

class TriggerCacheManager @Inject constructor(private val context: Context) : ITriggerCacheManager{
    private val Context.triggerCacheDataStore by dataStore(
        fileName = "trigger_cache.pb",
        serializer = TriggerCacheSerializer
    )

    override val triggerCache: Flow<TriggerCache> = context.triggerCacheDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(TriggerCache.getDefaultInstance())
            } else {
                throw exception
            }
        }

    override suspend fun updateTriggerCache(triggers: List<TriggerSettings>) {
        context.triggerCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .clearTriggers()
                .addAllTriggers(triggers.map { it.toProto() })
                .build()
        }
    }

    override suspend fun addTrigger(trigger: TriggerSettings) {
        context.triggerCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .addTriggers(trigger.toProto())
                .build()
        }
    }
//
//    suspend fun updateTrigger(index: Int, trigger: TriggerSettings) {
//        context.triggerCacheDataStore.updateData { currentCache ->
//            currentCache.toBuilder()
//                .setTriggers(index, trigger.toProto())
//                .build()
//        }
//    }
//
//    suspend fun removeTrigger(index: Int) {
//        context.triggerCacheDataStore.updateData { currentCache ->
//            currentCache.toBuilder()
//                .removeTriggers(index)
//                .build()
//        }
//    }

    private fun TriggerSettings.toProto(): Trigger {
        val builder = Trigger.newBuilder()
            .setId(id)
            .setDataType(dataType)
            .setThreshold(threshold)
            .setComparisonType(comparisonType)
            .setPriorityLevel(priorityLevel)
            .setAssignedProfileId(assignedProfile.id)
            .setAssignedProfileName(assignedProfile.name)
//        assignedProfile?.let {
//            builder.setAssignedProfileId(it.id)
//            builder.setAssignedProfileName(it.name)
//        }
        return builder.build()
    }
}

fun TriggerCache.toDomain(): List<TriggerSettings> {
    return triggersList.map { trigger ->
        TriggerSettings(
            id = trigger.id,
            dataType = trigger.dataType,
            threshold = trigger.threshold,
            comparisonType = trigger.comparisonType,
            priorityLevel = trigger.priorityLevel,
            assignedProfile = WearProfile(
                id = trigger.assignedProfileId,
                name = trigger.assignedProfileName
            )
//            if (trigger.hasAssignedProfileId() && trigger.hasAssignedProfileName()) {
//                WearProfile(
//                    id = trigger.assignedProfileId,
//                    name = trigger.assignedProfileName
//                )
//            } else null
        )
    }
}

//fun Trigger.toDomain(): TriggerSettings {
//    return TriggerSettings(
//        id = id,
//        dataType = dataType,
//        threshold = threshold,
//        comparisonType = comparisonType,
//        priorityLevel = priorityLevel,
//        assignedProfile =
//        if (hasAssignedProfileId() && hasAssignedProfileName()) {
//            WearProfile(
//                id = assignedProfileId,
//                name = assignedProfileName
//            )
//        } else null
//    )
//}