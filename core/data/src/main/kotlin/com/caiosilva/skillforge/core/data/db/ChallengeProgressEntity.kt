package com.caiosilva.skillforge.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenge_progress")
data class ChallengeProgressEntity(
    @PrimaryKey val challengeId: String,
    val isCompleted: Boolean = false,
    val score: Int = 0,
    val completedAt: Long? = null,
    val attempts: Int = 0,
)
