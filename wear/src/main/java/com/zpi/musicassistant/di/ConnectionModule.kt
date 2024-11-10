package com.zpi.musicassistant.di

import android.content.Context
import com.google.android.gms.wearable.NodeClient
import com.google.android.gms.wearable.Wearable
import com.zpi.musicassistant.data.ConnectionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ConnectionModule {
    // Provide NodeClient for ConnectionRepository
    @Provides
    @Singleton
    fun provideNodeClient(@ApplicationContext context: Context): NodeClient {
        return Wearable.getNodeClient(context)
    }

    // Provide ConnectionRepository
    @Provides
    @Singleton
    fun provideConnectionRepository(
        @ApplicationContext context: Context,
        nodeClient: NodeClient
    ): ConnectionRepository {
        return ConnectionRepository(context, nodeClient)
    }
}