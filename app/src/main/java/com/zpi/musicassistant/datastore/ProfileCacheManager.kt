package com.zpi.musicassistant.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.zpi.musicassistant.AlbumProto
import com.zpi.musicassistant.ArtistProto
import com.zpi.musicassistant.ImageProto
import com.zpi.musicassistant.backend.api.*
import com.zpi.musicassistant.ProfilesProto
import com.zpi.musicassistant.ProfileProto
import com.zpi.musicassistant.RatingProto
import com.zpi.musicassistant.TrackProto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

object ProfileSerializer : Serializer<ProfilesProto> {
    override val defaultValue: ProfilesProto = ProfilesProto.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): ProfilesProto {
        try {
            return ProfilesProto.parseFrom(input)
        } catch (exception: Exception) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: ProfilesProto, output: OutputStream) {
        t.writeTo(output)
    }
}

class ProfileCacheManager @Inject constructor(private val context: Context) {

    private val Context.profileCacheDataStore by dataStore(
        fileName = "profiles_proto_cache.pb",
        serializer = ProfileSerializer
    )

    val profileCache: Flow<ProfilesProto> = context.profileCacheDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(ProfilesProto.getDefaultInstance())
            } else {
                throw exception
            }
        }

    suspend fun updateCache(profiles: List<ProfileFromProto>, currentProfile: Int, sort: String) {
        context.profileCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .clearProfiles()
                .addAllProfiles(profiles.map { it.toProto() })
                .setCurrentProfile(currentProfile)
                .setSort(sort)
                .build()
        }
        context.profileCacheDataStore.data.collect { cache ->
            for (profile in cache.profilesList)
                Log.d("ProfileCacheManager", "Cached data: Profile ${profile.id} with current track ${profile.currentTrack}")
        }
    }

    suspend fun updateCacheWithoutCurrent(profiles: List<ProfileFromProto>) {
        context.profileCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder()
                .clearProfiles()
                .addAllProfiles(profiles.map { it.toProto() })
                .build()
        }
        Log.d("ProfileCacheManager", "Cached data saved: ${context.profileCacheDataStore.data}")
    }

    suspend fun updateProfileTracks(profileId: String, tracks: List<Track>, currentTrack: Int) {
        context.profileCacheDataStore.updateData { currentCache ->
            currentCache.toBuilder().apply {
                profilesList.find { it.id == profileId }?.let { profile ->
                    clearProfiles()
                    addAllProfiles(
                        profilesList.map {
                            if (it.id == profileId) {
                                profile.toBuilder()
                                    .clearTracks()
                                    .addAllTracks(tracks.map { track -> track.toProto() })
                                    .build()
                            } else it
                        }
                    )
                }
            }.build()
        }
        Log.d("ProfileCacheManager", "Updated tracks for profile: $profileId")
    }

    private fun ProfileFromProto.toProto(): ProfileProto {
        return ProfileProto.newBuilder()
            .setId(id)
            .setName(name)
            .setColor(color)
            .setIcon(icon)
            .setCreatedAt(created_at ?: 0L)
            .addAllTracks(tracks.map { it.toProto() })
            .addAllRatings(ratings.map { it.toProto() })
            .setCurrentTrack(current_track)
            .build()
    }

    private fun Rating.toProto(): RatingProto {
        return RatingProto.newBuilder()
            .setId(id)
            .setRating(rating)
            .build()
    }

    private fun Track.toProto(): TrackProto {
        return TrackProto.newBuilder()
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

    private fun Album.toProto(): AlbumProto {
        return AlbumProto.newBuilder()
            .setId(id)
            .setUrl(url)
            .setName(name)
            .setReleaseDate(releaseDate)
            .setTotalTracks(totalTracks)
            .addAllArtists(artists.map { it.toProto() })
            .addAllImages(images.map { it.toProto() })
            .build()
    }

    private fun Artist.toProto(): ArtistProto {
        return ArtistProto.newBuilder()
            .setId(id)
            .setUrl(url)
            .setName(name)
            .build()
    }

    private fun Image.toProto(): ImageProto {
        return ImageProto.newBuilder()
            .setUrl(url)
            .setWidth(width)
            .setHeight(height)
            .build()
    }
}

fun ProfilesProto.toDomain(): Triple<List<ProfileFromProto>, Int, String> {
    val profiles = profilesList.map { profile ->
        ProfileFromProto(
            id = profile.id,
            name = profile.name,
            color = profile.color,
            icon = profile.icon,
            created_at = profile.createdAt,
            current_track = profile.currentTrack,
            tracks = profile.tracksList.map { it.toDomain() },
            ratings = profile.ratingsList.map { it.toDomain() }
        )
    }
    return Triple(profiles, currentProfile, sort)
}

private fun RatingProto.toDomain(): Rating {
    return Rating(
        id = id,
        rating = rating
    )
}

private fun TrackProto.toDomain(): Track {
    return Track(
        id = id,
        url = url,
        name = name,
        durationMs = durationMs,
        explicit = explicit,
        popularity = popularity,
        previewUrl = previewUrl,
        album = album.toDomain(),
        artists = artistsList.map { it.toDomain() }
    )
}

private fun AlbumProto.toDomain(): Album {
    return Album(
        id = id,
        url = url,
        name = name,
        releaseDate = releaseDate,
        totalTracks = totalTracks,
        artists = artistsList.map { it.toDomain() },
        images = imagesList.map { it.toDomain() }
    )
}

private fun ArtistProto.toDomain(): Artist {
    return Artist(
        id = id,
        url = url,
        name = name
    )
}

private fun ImageProto.toDomain(): Image {
    return Image(
        url = url,
        width = width,
        height = height
    )
}
