package com.caiosilva.skillforge.core.model

sealed interface ValidationType {
    data class UnitTest(
        val testClassName: String,
        val codeStub: String = "",
        val validationRules: List<CodeValidationRule> = emptyList(),
    ) : ValidationType

    data class VisualComparison(
        val expectedComposableName: String,
        val codeStub: String = "",
        val validationRules: List<CodeValidationRule> = emptyList(),
        val referenceDescription: String = "",
    ) : ValidationType

    data class Quiz(val questions: List<QuizQuestion>) : ValidationType
    data class Checklist(val items: List<ChecklistItem>) : ValidationType
    data class Combined(val types: List<ValidationType>) : ValidationType
}

data class CodeValidationRule(
    val name: String,
    val pattern: String,
    val required: Boolean = true,
    val weight: Int = 1,
    val hint: String = "",
)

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
