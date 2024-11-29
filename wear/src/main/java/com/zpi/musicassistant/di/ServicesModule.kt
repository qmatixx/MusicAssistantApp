package com.zpi.musicassistant.di

import android.content.Context
import androidx.health.services.client.HealthServices
import androidx.health.services.client.HealthServicesClient
import androidx.health.services.client.PassiveMonitoringClient
import com.zpi.musicassistant.data.HealthServicesRepository
import com.zpi.musicassistant.data.TriggersRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServicesModule {
    // Provide health services client for HealthServicesRepository
    @Provides
    @Singleton
    fun provideHealthServicesClient(
        @ApplicationContext context: Context
    ): HealthServicesClient {
        return HealthServices.getClient(context)
    }
    // Provide passive monitoring client for HealthServicesRepository
    @Provides
    @Singleton
    fun providePassiveMonitoringClient(
        healthClient: HealthServicesClient
    ): PassiveMonitoringClient {
        return healthClient.passiveMonitoringClient
    }
    // Provide HealthServicesRepository
    @Provides
    @Singleton
    fun provideHealthServicesRepository(
        @ApplicationContext context: Context,
        passiveMonitoringClient: PassiveMonitoringClient
    ): HealthServicesRepository {
        return HealthServicesRepository(context, passiveMonitoringClient)
    }

    // Provide TriggersRepository
    @Provides
    @Singleton
    fun provideTriggersRepository(): TriggersRepository {
        return TriggersRepository()
    }

}