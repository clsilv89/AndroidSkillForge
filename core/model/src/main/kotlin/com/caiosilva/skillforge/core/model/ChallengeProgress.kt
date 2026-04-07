package com.caiosilva.skillforge.core.model

data class ChallengeProgress(
    val challengeId: String,
    val isCompleted: Boolean = false,
    val score: Int = 0,
    val completedAt: Long? = null,
    val attempts: Int = 0,
)
