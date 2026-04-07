package com.caiosilva.skillforge.feature.challenges.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.caiosilva.skillforge.core.model.CriterionResult
import com.caiosilva.skillforge.core.model.ValidationResult
import com.caiosilva.skillforge.core.model.ValidationType

@Composable
fun ResultsTab(
    validationResult: ValidationResult?,
    validationType: ValidationType,
    modifier: Modifier = Modifier,
) {
    if (validationResult == null) {
        EmptyResultsState(
            validationType = validationType,
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "score_header") {
            ScoreHeader(result = validationResult)
        }

        items(
            items = validationResult.criteria,
            key = { it.name },
        ) { criterion ->
            CriterionCard(criterion = criterion)
        }
    }
}

@Composable
private fun EmptyResultsState(
    validationType: ValidationType,
    modifier: Modifier = Modifier,
) {
    val (icon, message) = emptyStateContent(validationType)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun emptyStateContent(type: ValidationType): Pair<ImageVector, String> = when (type) {
    is ValidationType.UnitTest -> Icons.Filled.Code to
        "Write your implementation in the code editor on the Challenge tab, then tap Validate."
    is ValidationType.VisualComparison -> Icons.Filled.Code to
        "Implement the Composable in the code editor on the Challenge tab, then tap Validate to check your solution."
    is ValidationType.Quiz -> Icons.Filled.Quiz to
        "Answer the quiz questions on the Quiz tab, then go to the Challenge tab and tap Validate."
    is ValidationType.Checklist -> Icons.Filled.Checklist to
        "Complete all checklist items on the Challenge tab, then tap Validate."
    is ValidationType.Combined -> Icons.Outlined.PlayArrow to
        "Complete all sections (code, quiz, checklist) as applicable, then tap Validate on the Challenge tab."
}

@Composable
private fun ScoreHeader(
    result: ValidationResult,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val color = if (result.passed) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.error

        Icon(
            imageVector = if (result.passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = color,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (result.passed) "Passed" else "Not Yet",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Text(
            text = "Score: ${result.score}%",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CriterionCard(
    criterion: CriterionResult,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = if (criterion.passed) Icons.Filled.CheckCircle
                else Icons.Filled.Cancel,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (criterion.passed) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = criterion.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = criterion.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
