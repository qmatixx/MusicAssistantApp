package com.zpi.musicassistant.di

import android.content.Context
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.NodeClient
import com.google.android.gms.wearable.Wearable
import com.zpi.musicassistant.data.ConnectionRepository
import com.zpi.musicassistant.data.MessageRepository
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

    // Provide MessageClient for MessageRepository
    @Provides
    @Singleton
    fun provideMessageClient(@ApplicationContext context: Context): MessageClient {
        return Wearable.getMessageClient(context)
    }

    // Provide MessageRepository
    @Provides
    @Singleton
    fun provideMessageRepository(
        @ApplicationContext context: Context,
        messageClient: MessageClient
    ): MessageRepository {
        return MessageRepository(context, messageClient)
    }

}