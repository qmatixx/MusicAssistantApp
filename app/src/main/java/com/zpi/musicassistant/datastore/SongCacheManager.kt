package com.zpi.musicassistant.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.zpi.musicassistant.TrackCache
import com.zpi.musicassistant.backend.api.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

object TrackCacheSerializer : Serializer<TrackCache> {
    override val defaultValue: TrackCache = TrackCache.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): TrackCache {
        try {
            return TrackCache.parseFrom(input)
        } catch (exception: Exception) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: TrackCache, output: OutputStream) {
        t.writeTo(output)
    }
}

class TrackCacheManager @Inject constructor(private val context: Context) {

    private val Context.trackCacheDataStore by dataStore(
        fileName = "track_cache.pb",
        serializer = TrackCacheSerializer
    )

    val trackCache: Flow<TrackCache> = context.trackCacheDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(TrackCache.getDefaultInstance())
            } else {
                throw exception
            }
        }

    suspend fun updateCache(tracks: List<Track>, currentIndex: Int, playbackPosition: Double?) {
        context.trackCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .clearTracks()
                .addAllTracks(tracks.map { it.toProto() })
                .setCurrentIndex(currentIndex)
                .setPlaybackPosition(playbackPosition ?: 0.0)
                .build()
        }
        Log.d("TrackCacheManager", "Cached data saved: ${context.trackCacheDataStore.data}")
    }

    private fun Track.toProto(): com.zpi.musicassistant.Track {
        return com.zpi.musicassistant.Track.newBuilder()
            .setId(id)
            .setUrl(url)
            .setName(name)
            .setDurationMs(durationMs)
            .setExplicit(explicit)
            .setPopularity(popularity)
            .setPreviewUrl(previewUrl.orEmpty())
            .setAlbum(album.toProto())
            .addAllArtists(artists.map { it.toProto() })
            .build()
    }

    private fun com.zpi.musicassistant.backend.api.Album.toProto(): com.zpi.musicassistant.Album {
        return com.zpi.musicassistant.Album.newBuilder()
            .setId(id)
            .setUrl(url)
            .setName(name)
            .setReleaseDate(releaseDate)
            .setTotalTracks(totalTracks)
            .addAllArtists(artists.map { it.toProto() })
            .addAllImages(images.map { it.toProto() })
            .build()
    }

    private fun com.zpi.musicassistant.backend.api.Image.toProto(): com.zpi.musicassistant.Image {
        return com.zpi.musicassistant.Image.newBuilder()
            .setUrl(url)
            .setWidth(width)
            .setHeight(height)
            .build()
    }

    private fun com.zpi.musicassistant.backend.api.Artist.toProto(): com.zpi.musicassistant.Artist {
        return com.zpi.musicassistant.Artist.newBuilder()
            .setId(id)
            .setUrl(url)
            .setName(name)
            .build()
    }
}

fun TrackCache.toDomain(): Pair<List<Track>, Int> {
    return tracksList.map { track ->
        Track(
            id = track.id,
            url = track.url,
            name = track.name,
            durationMs = track.durationMs,
            explicit = track.explicit,
            popularity = track.popularity,
            previewUrl = track.previewUrl,
            album = track.album.toDomain(),
            artists = track.artistsList.map { it.toDomain() }
        )
    } to currentIndex
}

private fun com.zpi.musicassistant.Album.toDomain(): com.zpi.musicassistant.backend.api.Album {
    return com.zpi.musicassistant.backend.api.Album(
        id = id,
        url = url,
        name = name,
        releaseDate = releaseDate,
        totalTracks = totalTracks,
        artists = artistsList.map { it.toDomain() },
        images = imagesList.map { it.toDomain() }
    )
}

private fun com.zpi.musicassistant.Artist.toDomain(): com.zpi.musicassistant.backend.api.Artist {
    return com.zpi.musicassistant.backend.api.Artist(
        id = id,
        url = url,
        name = name
    )
}

private fun com.zpi.musicassistant.Image.toDomain(): com.zpi.musicassistant.backend.api.Image {
    return com.zpi.musicassistant.backend.api.Image(
        url = url,
        width = width,
        height = height
    )
}
