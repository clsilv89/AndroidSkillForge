package com.caiosilva.skillforge.core.model

data class ValidationResult(
    val passed: Boolean,
    val score: Int,
    val criteria: List<CriterionResult>,
)

data class CriterionResult(
    val name: String,
    val passed: Boolean,
    val message: String,
)
