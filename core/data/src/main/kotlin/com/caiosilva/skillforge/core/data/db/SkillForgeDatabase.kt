package com.caiosilva.skillforge.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ChallengeProgressEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SkillForgeDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
}
