package com.caiosilva.skillforge.core.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM challenge_progress WHERE challengeId = :challengeId")
    fun getProgress(challengeId: String): Flow<ChallengeProgressEntity?>

    @Query("SELECT * FROM challenge_progress")
    fun getAllProgress(): Flow<List<ChallengeProgressEntity>>

    @Upsert
    suspend fun upsert(entity: ChallengeProgressEntity)

    @Query("SELECT COUNT(*) FROM challenge_progress WHERE isCompleted = 1")
    fun getCompletedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM challenge_progress WHERE isCompleted = 1 AND challengeId LIKE :categoryPrefix || '%'")
    fun getCompletedCountForCategory(categoryPrefix: String): Flow<Int>
}
