package com.example.satalignsolutions.di

import com.example.satalignsolutions.data.repository.AlignmentRepositoryImpl
import com.example.satalignsolutions.data.repository.AuthRepositoryImpl
import com.example.satalignsolutions.data.repository.SatelliteRepositoryImpl
import com.example.satalignsolutions.domain.repository.AlignmentRepository
import com.example.satalignsolutions.domain.repository.AuthRepository
import com.example.satalignsolutions.domain.repository.SatelliteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSatelliteRepository(
        impl: SatelliteRepositoryImpl
    ): SatelliteRepository

    @Binds
    @Singleton
    abstract fun bindAlignmentRepository(
        impl: AlignmentRepositoryImpl
    ): AlignmentRepository
}
