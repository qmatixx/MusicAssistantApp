package com.zpi.musicassistant.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.zpi.musicassistant.backend.api.Song
import com.zpi.musicassistant.SongCache
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

object SongCacheSerializer : Serializer<SongCache> {
    override val defaultValue: SongCache = SongCache.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): SongCache {
        try {
            return SongCache.parseFrom(input)
        } catch (exception: Exception) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: SongCache, output: OutputStream) {
        t.writeTo(output)
    }
}

class SongCacheManager @Inject constructor(private val context: Context) {

    private val Context.songCacheDataStore by dataStore(
        fileName = "song_cache.pb",
        serializer = SongCacheSerializer
    )

    val songCache: Flow<SongCache> = context.songCacheDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(SongCache.getDefaultInstance())
            } else {
                throw exception
            }
        }

    suspend fun updateCache(songs: List<Song>, currentIndex: Int, playbackPosition: Double?) {
        context.songCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .clearSongs()
                .addAllSongs(songs.map { it.toProto() })
                .setCurrentIndex(currentIndex)
                .setPlaybackPosition(playbackPosition ?: 0.0)
                .build()
        }
        Log.d("SongCacheManager", "Cached data saved: ${context.songCacheDataStore.data}")
    }

    private fun Song.toProto(): com.zpi.musicassistant.Song {
        return com.zpi.musicassistant.Song.newBuilder()
            .setId(id)
            .setAlbumCover(album_cover)
            .setTitle(title.orEmpty())
            .setArtists(artists.orEmpty())
            .setDurationMs(durationMs)
            .build()
    }
}

fun SongCache.toDomain(): Pair<List<Song>, Int> {
    return songsList.map { song ->
        Song(
            id = song.id,
            album_cover = song.albumCover,
            title = song.title,
            artists = song.artists,
            durationMs = song.durationMs
        )
    } to currentIndex
}

