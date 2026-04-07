package com.caiosilva.skillforge.core.model

data class Challenge(
    val id: String,
    val categoryId: String,
    val title: String,
    val difficulty: Difficulty,
    val theoryContent: String,
    val requirements: List<String>,
    val validationType: ValidationType,
    val hints: List<String> = emptyList(),
    val relatedTopics: List<String> = emptyList(),
)
