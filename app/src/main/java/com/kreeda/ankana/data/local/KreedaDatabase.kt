package com.kreeda.ankana.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kreeda.ankana.data.local.dao.BookingDao
import com.kreeda.ankana.data.local.dao.ChallengeDao
import com.kreeda.ankana.data.local.dao.MatchResultDao
import com.kreeda.ankana.data.local.dao.TeamDao
import com.kreeda.ankana.data.local.entity.BookingEntity
import com.kreeda.ankana.data.local.entity.ChallengeEntity
import com.kreeda.ankana.data.local.entity.MatchResultEntity
import com.kreeda.ankana.data.local.entity.TeamEntity

@Database(
    entities = [
        TeamEntity::class,
        BookingEntity::class,
        ChallengeEntity::class,
        MatchResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KreedaDatabase : RoomDatabase() {
    abstract fun teamDao(): TeamDao
    abstract fun bookingDao(): BookingDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun matchResultDao(): MatchResultDao
}
