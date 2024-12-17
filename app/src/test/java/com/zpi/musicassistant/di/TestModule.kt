package com.musicassistant.musicassistant.di//package com.zpi.musicassistant.di
//
//import android.content.Context
//import com.zpi.musicassistant.backend.api.FakeAccountsAPI
//import com.zpi.musicassistant.backend.api.FakeProfilesAPI
//import com.zpi.musicassistant.backend.api.FakeSongsAPI
//import com.zpi.musicassistant.backend.api.FakeSurveyAPI
//import com.zpi.musicassistant.data.FakeProfilesRepository
//import com.zpi.musicassistant.datastore.FakeDataStoreManager
//import com.zpi.musicassistant.datastore.FakePreferencesManager
//import com.zpi.musicassistant.interfaces.IAccountsAPI
//import com.zpi.musicassistant.interfaces.IDataStoreManager
//import com.zpi.musicassistant.interfaces.IPlayer
//import com.zpi.musicassistant.interfaces.IPreferencesManager
//import com.zpi.musicassistant.interfaces.IProfilesAPI
//import com.zpi.musicassistant.interfaces.IProfilesRepository
//import com.zpi.musicassistant.interfaces.ISongsAPI
//import com.zpi.musicassistant.interfaces.ISpotifyAPI
//import com.zpi.musicassistant.interfaces.ISurveyAPI
//import com.zpi.musicassistant.spotify.api.FakeSpotifyAPI
//import com.zpi.musicassistant.utils.FakePlayer
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.components.SingletonComponent
//import org.mockito.Mockito.mock
//import javax.inject.Singleton
//
//@Module
//@InstallIn(SingletonComponent::class)
//object TestModule {
//    @Provides
//    @Singleton
//    fun provideSpotifyAPI(): ISpotifyAPI {
//        return FakeSpotifyAPI()
//    }
//
//    @Provides
//    @Singleton
//    fun provideAccountsAPI(): IAccountsAPI {
//        return FakeAccountsAPI()
//    }
//
//    @Provides
//    @Singleton
//    fun provideProfilesAPI(): IProfilesAPI {
//        return FakeProfilesAPI()
//    }
//
//    @Provides
//    @Singleton
//    fun provideSongsAPI(): ISongsAPI {
//        return FakeSongsAPI()
//    }
//
//    @Provides
//    @Singleton
//    fun provideSurveyAPI(): ISurveyAPI {
//        return FakeSurveyAPI()
//    }
//
//    @Provides
//    @Singleton
//    fun provideProfilesRepository(): IProfilesRepository {
//        return FakeProfilesRepository()
//    }
//
//    @Provides
//    @Singleton
//    fun provideDataStoreManager(): IDataStoreManager {
//        return FakeDataStoreManager()
//    }
//    @Provides
//    @Singleton
//    fun providePreferencesManager(): IPreferencesManager {
//        return FakePreferencesManager()
//    }
//
//    @Provides
//    @Singleton
//    fun providePlayer(): IPlayer {
//        return FakePlayer()
//    }
//
//    @Provides
//    @Singleton
//    fun provideContext(): Context {
//        return mock(Context::class.java)
//    }
//}