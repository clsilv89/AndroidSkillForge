package com.caiosilva.skillforge.feature.challenges

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiosilva.skillforge.core.data.repository.ProgressRepository
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChallengeProgress
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.CriterionResult
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.ValidationResult
import com.caiosilva.skillforge.core.model.ValidationType
import com.caiosilva.skillforge.feature.challenges.validation.CodeValidator
import com.caiosilva.skillforge.feature.home.ChallengeDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val challengeDataSource: ChallengeDataSource,
    private val progressRepository: ProgressRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChallengeUiState>(ChallengeUiState.Loading)
    val uiState: StateFlow<ChallengeUiState> = _uiState.asStateFlow()

    private val _quizAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val quizAnswers: StateFlow<Map<Int, Int>> = _quizAnswers.asStateFlow()

    private val _checklistState = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val checklistState: StateFlow<Map<Int, Boolean>> = _checklistState.asStateFlow()

    private val _validationResult = MutableStateFlow<ValidationResult?>(null)
    val validationResult: StateFlow<ValidationResult?> = _validationResult.asStateFlow()

    private val _userCode = MutableStateFlow("")
    val userCode: StateFlow<String> = _userCode.asStateFlow()

    private val _isValidating = MutableStateFlow(false)
    val isValidating: StateFlow<Boolean> = _isValidating.asStateFlow()

    private val _validationEvent = MutableSharedFlow<ValidationEvent>()
    val validationEvent: SharedFlow<ValidationEvent> = _validationEvent.asSharedFlow()

    fun loadChallenge(challengeId: String) {
        val challenge = challengeDataSource.getChallengeById(challengeId)
        if (challenge == null) {
            _uiState.value = ChallengeUiState.Error("Challenge not found")
            return
        }

        _uiState.value = ChallengeUiState.Success(challenge = challenge)
        _quizAnswers.value = emptyMap()
        _checklistState.value = emptyMap()
        _validationResult.value = null
        _userCode.value = extractCodeStub(challenge.validationType)
    }

    fun answerQuiz(questionIndex: Int, answerIndex: Int) {
        _quizAnswers.update { it + (questionIndex to answerIndex) }
    }

    fun toggleChecklist(itemIndex: Int) {
        _checklistState.update { current ->
            current + (itemIndex to !(current[itemIndex] ?: false))
        }
    }

    fun updateUserCode(code: String) {
        _userCode.value = code
    }

    fun validate() {
        if (_isValidating.value) return
        val state = _uiState.value as? ChallengeUiState.Success ?: return
        val challenge = state.challenge

        viewModelScope.launch {
            _isValidating.value = true

            // Brief delay for visual feedback on fast validations
            delay(300)

            val result = runValidation(challenge)
            _validationResult.value = result

            progressRepository.saveProgress(
                ChallengeProgress(
                    challengeId = challenge.id,
                    isCompleted = result.passed,
                    score = result.score,
                    completedAt = if (result.passed) System.currentTimeMillis() else null,
                    attempts = 1,
                ),
            )

            _isValidating.value = false

            val summary = if (result.passed) {
                "Passed! Score: ${result.score}%"
            } else {
                val passedCount = result.criteria.count { it.passed }
                "$passedCount/${result.criteria.size} criteria met. Score: ${result.score}%"
            }
            _validationEvent.emit(ValidationEvent.NavigateToResults)
            _validationEvent.emit(ValidationEvent.ShowSnackbar(summary))
        }
    }

    private fun runValidation(challenge: Challenge): ValidationResult {
        return when (val type = challenge.validationType) {
            is ValidationType.Quiz -> validateQuiz(type.questions)
            is ValidationType.Checklist -> validateChecklist(type.items)
            is ValidationType.UnitTest -> validateUnitTest(type)
            is ValidationType.VisualComparison -> validateVisualComparison(type)
            is ValidationType.Combined -> validateCombined(type.types)
        }
    }

    private fun validateQuiz(questions: List<QuizQuestion>): ValidationResult {
        val answers = _quizAnswers.value
        val criteria = questions.mapIndexed { index, question ->
            val userAnswer = answers[index]
            val passed = userAnswer == question.correctIndex
            CriterionResult(
                name = "Question ${index + 1}",
                passed = passed,
                message = if (passed) "Correct" else "Wrong. ${question.explanation}",
            )
        }
        val correctCount = criteria.count { it.passed }
        val score = if (questions.isNotEmpty()) (correctCount * 100) / questions.size else 0
        return ValidationResult(
            passed = score >= 70,
            score = score,
            criteria = criteria,
        )
    }

    private fun validateChecklist(items: List<ChecklistItem>): ValidationResult {
        val state = _checklistState.value
        val criteria = items.mapIndexed { index, item ->
            val checked = state[index] ?: false
            CriterionResult(
                name = item.description,
                passed = checked,
                message = if (checked) "Completed" else "Not yet completed. Hint: ${item.hint}",
            )
        }
        val completedCount = criteria.count { it.passed }
        val score = if (items.isNotEmpty()) (completedCount * 100) / items.size else 0
        return ValidationResult(
            passed = completedCount == items.size,
            score = score,
            criteria = criteria,
        )
    }

    private fun validateUnitTest(type: ValidationType.UnitTest): ValidationResult {
        return CodeValidator.validate(_userCode.value, type.validationRules)
    }

    private fun validateVisualComparison(type: ValidationType.VisualComparison): ValidationResult {
        return CodeValidator.validate(_userCode.value, type.validationRules)
    }

    private fun validateCombined(types: List<ValidationType>): ValidationResult {
        val results = types.map { type ->
            when (type) {
                is ValidationType.Quiz -> validateQuiz(type.questions)
                is ValidationType.Checklist -> validateChecklist(type.items)
                is ValidationType.UnitTest -> validateUnitTest(type)
                is ValidationType.VisualComparison -> validateVisualComparison(type)
                is ValidationType.Combined -> validateCombined(type.types)
            }
        }
        val allCriteria = results.flatMap { it.criteria }
        val totalScore = if (results.isNotEmpty()) results.sumOf { it.score } / results.size else 0
        return ValidationResult(
            passed = results.all { it.passed },
            score = totalScore,
            criteria = allCriteria,
        )
    }

    private fun extractCodeStub(type: ValidationType): String = when (type) {
        is ValidationType.UnitTest -> type.codeStub
        is ValidationType.VisualComparison -> type.codeStub
        is ValidationType.Combined -> type.types.firstNotNullOfOrNull { sub ->
            extractCodeStub(sub).takeIf { it.isNotBlank() }
        }.orEmpty()
        else -> ""
    }
}

sealed interface ChallengeUiState {
    data object Loading : ChallengeUiState
    data class Success(val challenge: Challenge) : ChallengeUiState
    data class Error(val message: String) : ChallengeUiState
}

sealed interface ValidationEvent {
    data class ShowSnackbar(val message: String) : ValidationEvent
    data object NavigateToResults : ValidationEvent
}
