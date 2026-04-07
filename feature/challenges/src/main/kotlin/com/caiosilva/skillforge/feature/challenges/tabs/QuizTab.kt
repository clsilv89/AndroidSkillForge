package com.caiosilva.skillforge.feature.challenges.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.QuizQuestion
import com.caiosilva.skillforge.core.model.ValidationType
import com.caiosilva.skillforge.core.ui.CodeBlock

@Composable
fun QuizTab(
    challenge: Challenge,
    answers: Map<Int, Int>,
    onAnswer: (questionIndex: Int, answerIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val questions = extractQuizQuestions(challenge.validationType)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        itemsIndexed(
            items = questions,
            key = { index, _ -> "quiz_$index" },
        ) { index, question ->
            QuizQuestionCard(
                questionNumber = index + 1,
                question = question,
                selectedAnswer = answers[index],
                onAnswer = { answerIndex -> onAnswer(index, answerIndex) },
            )
        }
    }
}

@Composable
private fun QuizQuestionCard(
    questionNumber: Int,
    question: QuizQuestion,
    selectedAnswer: Int?,
    onAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Question $questionNumber",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = question.question,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )

        val snippet = question.codeSnippet
        if (snippet != null) {
            Spacer(Modifier.height(8.dp))
            CodeBlock(code = snippet)
        }

        Spacer(Modifier.height(12.dp))

        question.options.forEachIndexed { optionIndex, option ->
            val isSelected = selectedAnswer == optionIndex
            val isCorrect = selectedAnswer != null && optionIndex == question.correctIndex
            val isWrong = selectedAnswer == optionIndex && optionIndex != question.correctIndex

            val borderColor = when {
                isCorrect && selectedAnswer != null -> MaterialTheme.colorScheme.primary
                isWrong -> MaterialTheme.colorScheme.error
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            val containerColor = when {
                isCorrect && selectedAnswer != null ->
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                isWrong ->
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                else -> MaterialTheme.colorScheme.surface
            }

            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable(enabled = selectedAnswer == null) { onAnswer(optionIndex) },
                border = BorderStroke(
                    width = if (isSelected || (isCorrect && selectedAnswer != null)) 2.dp else 1.dp,
                    color = borderColor,
                ),
                colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        if (selectedAnswer != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = question.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun extractQuizQuestions(type: ValidationType): List<QuizQuestion> = when (type) {
    is ValidationType.Quiz -> type.questions
    is ValidationType.Combined -> type.types.flatMap { extractQuizQuestions(it) }
    else -> emptyList()
}
