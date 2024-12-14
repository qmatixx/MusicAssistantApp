package com.zpi.musicassistant.di

import android.content.Context
import com.zpi.musicassistant.backend.api.AccountsAPI
import com.zpi.musicassistant.backend.api.AccountsAPIService
import com.zpi.musicassistant.backend.api.ProfilesAPI
import com.zpi.musicassistant.backend.api.ProfilesAPIService
import com.zpi.musicassistant.backend.api.SongsAPI
import com.zpi.musicassistant.backend.api.SongsAPIService
import com.zpi.musicassistant.backend.api.SurveyAPI
import com.zpi.musicassistant.backend.api.SurveyAPIService
import com.zpi.musicassistant.backend.domain.TriggersRepository
import com.zpi.musicassistant.data.ProfilesRepository
import com.zpi.musicassistant.datastore.DataStoreManager
import com.zpi.musicassistant.datastore.PreferencesManager
import com.zpi.musicassistant.datastore.ProfileCacheManager
import com.zpi.musicassistant.datastore.TriggerCacheManager
import com.zpi.musicassistant.interfaces.IDataStoreManager
import com.zpi.musicassistant.interfaces.IPreferencesManager
import com.zpi.musicassistant.spotify.api.SpotifyAPI
import com.zpi.musicassistant.spotify.api.SpotifyAPIService
import com.zpi.musicassistant.utils.Player
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Provide Retrofit for Spotify API
    @Named("SpotifyRetrofit")
    @Provides
    @Singleton
    fun provideSpotifyRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.spotify.com/v1/")  // Spotify API URL
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Provide SpotifyAPIService and SpotifyAPI
    @Provides
    @Singleton
    fun provideSpotifyAPIService(
        @Named("SpotifyRetrofit") retrofit: Retrofit
    ): SpotifyAPIService {
        return retrofit.create(SpotifyAPIService::class.java)
    }

    @Provides
    @Singleton
    fun provideSpotifyAPI(spotifyAPIService: SpotifyAPIService): SpotifyAPI {
        return SpotifyAPI(spotifyAPIService)
    }

    // Provide Retrofit for SongsAPI, AccountsAPI and ProfilesAPI
    @Named("BackendRetrofit")
    @Provides
    @Singleton
    fun provideBackendRetrofit(): Retrofit {
        // TODO change for real backend baseUrl once backend is ready
        return Retrofit.Builder()
            .baseUrl("https://spotiprofile.duckdns.org/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Provide AccountsAPIService and AccountsAPI
    @Provides
    @Singleton
    fun provideAccountsAPIService(
        @Named("BackendRetrofit") retrofit: Retrofit
    ): AccountsAPIService {
        return retrofit.create(AccountsAPIService::class.java)
    }

    @Provides
    @Singleton
    fun provideAccountsAPI(accountsAPIService: AccountsAPIService): AccountsAPI {
        return AccountsAPI(accountsAPIService)
    }

    // Provide ProfilesAPIService and ProfilesAPI
    @Provides
    @Singleton
    fun provideProfilesAPIService(
        @Named("BackendRetrofit") retrofit: Retrofit
    ): ProfilesAPIService {
        return retrofit.create(ProfilesAPIService::class.java)
    }

    @Provides
    @Singleton
    fun provideProfilesAPI(profilesAPIService: ProfilesAPIService): ProfilesAPI {
        return ProfilesAPI(profilesAPIService)
    }

    // Provide SongsAPIService and SongsAPI
    @Provides
    @Singleton
    fun provideSongsAPIService(
        @Named("BackendRetrofit") retrofit: Retrofit
    ): SongsAPIService {
        return retrofit.create(SongsAPIService::class.java)
    }

    @Provides
    @Singleton
    fun provideSongsAPI(songsAPIService: SongsAPIService): SongsAPI {
        return SongsAPI(songsAPIService)
    }

    @Provides
    @Singleton
    fun provideSurveyAPIService(
        @Named("BackendRetrofit") retrofit: Retrofit
    ): SurveyAPIService {
        return retrofit.create(SurveyAPIService::class.java)
    }

    @Provides
    @Singleton
    fun provideSurveyAPI(surveyAPIService: SurveyAPIService): SurveyAPI {
        return SurveyAPI(surveyAPIService)
    }

//    @Provides
//    @Singleton
//    fun provideIDataStoreManager(@ApplicationContext context: Context): IDataStoreManager {
//        return DataStoreManager(context)
//    }

    @Provides
    @Singleton
    fun provideDataStoreManager(@ApplicationContext context: Context): DataStoreManager {
        return DataStoreManager(context)
    }

//    @Provides
//    @Singleton
//    fun provideIProfileCacheManager(@ApplicationContext context: Context): IProfileCacheManager {
//        return ProfileCacheManager(context)
//    }

    @Provides
    @Singleton
    fun provideProfileCacheManager(@ApplicationContext context: Context): ProfileCacheManager {
        return ProfileCacheManager(context)
    }

//    @Provides
//    @Singleton
//    fun provideIPreferencesManager(@ApplicationContext context: Context): IPreferencesManager {
//        return PreferencesManager(context)
//    }

    @Provides
    @Singleton
    fun provideTriggerCacheManager(@ApplicationContext context: Context): TriggerCacheManager {
        return TriggerCacheManager(context)
    }

    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        return PreferencesManager(context)
    }

    @Provides
    @Singleton
    fun providePlayer(): Player {
        return Player()
    }

    // Provide TriggersRepository
    @Provides
    @Singleton
    fun provideTriggersRepository(): TriggersRepository {
        return TriggersRepository()
    }

    @Module
    @InstallIn(SingletonComponent::class)
    object CoroutineModule {
        @Provides
        @Singleton
        fun provideAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    @Provides
    @Singleton
    fun provideProfilesRepository(
        profileCacheManager: ProfileCacheManager,
        appScope: CoroutineScope
    ): ProfilesRepository {
        return ProfilesRepository(profileCacheManager, appScope)
    }
}