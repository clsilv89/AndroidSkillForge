package com.caiosilva.skillforge.core.model

sealed interface ValidationType {
    data class UnitTest(val testClassName: String) : ValidationType
    data class VisualComparison(val expectedComposableName: String) : ValidationType
    data class Quiz(val questions: List<QuizQuestion>) : ValidationType
    data class Checklist(val items: List<ChecklistItem>) : ValidationType
    data class Combined(val types: List<ValidationType>) : ValidationType
}

data class QuizQuestion(
    val question: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class ChecklistItem(
    val description: String,
    val hint: String,
    val isAutoVerifiable: Boolean = false,
)
