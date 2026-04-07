package com.caiosilva.skillforge.core.data.repository

import com.caiosilva.skillforge.core.data.db.ChallengeProgressEntity
import com.caiosilva.skillforge.core.data.db.ProgressDao
import com.caiosilva.skillforge.core.model.ChallengeProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProgressRepository @Inject constructor(
    private val dao: ProgressDao,
) {

    fun getProgress(challengeId: String): Flow<ChallengeProgress?> =
        dao.getProgress(challengeId).map { it?.toDomain() }

    fun getAllProgress(): Flow<List<ChallengeProgress>> =
        dao.getAllProgress().map { list -> list.map { it.toDomain() } }

    suspend fun saveProgress(progress: ChallengeProgress) {
        dao.upsert(progress.toEntity())
    }

    fun getCompletedCount(): Flow<Int> = dao.getCompletedCount()

    fun getCompletedCountForCategory(categoryId: String): Flow<Int> =
        dao.getCompletedCountForCategory(categoryId)
}

private fun ChallengeProgressEntity.toDomain() = ChallengeProgress(
    challengeId = challengeId,
    isCompleted = isCompleted,
    score = score,
    completedAt = completedAt,
    attempts = attempts,
)

private fun ChallengeProgress.toEntity() = ChallengeProgressEntity(
    challengeId = challengeId,
    isCompleted = isCompleted,
    score = score,
    completedAt = completedAt,
    attempts = attempts,
)
