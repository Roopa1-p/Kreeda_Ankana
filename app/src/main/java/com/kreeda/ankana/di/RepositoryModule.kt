package com.kreeda.ankana.di

import com.kreeda.ankana.data.repository.AuthRepositoryImpl
import com.kreeda.ankana.data.repository.BookingRepositoryImpl
import com.kreeda.ankana.data.repository.ChallengeRepositoryImpl
import com.kreeda.ankana.data.repository.MatchRepositoryImpl
import com.kreeda.ankana.data.repository.TeamRepositoryImpl
import com.kreeda.ankana.domain.repository.AuthRepository
import com.kreeda.ankana.domain.repository.BookingRepository
import com.kreeda.ankana.domain.repository.ChallengeRepository
import com.kreeda.ankana.domain.repository.MatchRepository
import com.kreeda.ankana.domain.repository.TeamRepository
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
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindTeamRepository(impl: TeamRepositoryImpl): TeamRepository

    @Binds
    @Singleton
    abstract fun bindBookingRepository(impl: BookingRepositoryImpl): BookingRepository

    @Binds
    @Singleton
    abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository

    @Binds
    @Singleton
    abstract fun bindMatchRepository(impl: MatchRepositoryImpl): MatchRepository
}
