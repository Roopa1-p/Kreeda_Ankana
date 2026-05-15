package com.kreeda.ankana.di

import android.content.Context
import androidx.room.Room
import com.kreeda.ankana.core.Constants
import com.kreeda.ankana.data.local.KreedaDatabase
import com.kreeda.ankana.data.local.dao.BookingDao
import com.kreeda.ankana.data.local.dao.ChallengeDao
import com.kreeda.ankana.data.local.dao.MatchResultDao
import com.kreeda.ankana.data.local.dao.TeamDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideKreedaDatabase(@ApplicationContext context: Context): KreedaDatabase {
        return Room.databaseBuilder(context, KreedaDatabase::class.java, Constants.DB_NAME)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTeamDao(db: KreedaDatabase): TeamDao = db.teamDao()

    @Provides
    fun provideBookingDao(db: KreedaDatabase): BookingDao = db.bookingDao()

    @Provides
    fun provideChallengeDao(db: KreedaDatabase): ChallengeDao = db.challengeDao()

    @Provides
    fun provideMatchResultDao(db: KreedaDatabase): MatchResultDao = db.matchResultDao()
}
