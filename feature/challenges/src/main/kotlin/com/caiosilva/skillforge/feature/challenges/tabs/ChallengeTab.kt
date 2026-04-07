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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.model.ChecklistItem
import com.caiosilva.skillforge.core.model.ValidationType
import com.caiosilva.skillforge.core.ui.CodeEditor

@Composable
fun ChallengeTab(
    challenge: Challenge,
    checklistState: Map<Int, Boolean>,
    userCode: String,
    isValidating: Boolean,
    onChecklistToggle: (Int) -> Unit,
    onUserCodeChange: (String) -> Unit,
    onValidate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasCodeEditor = hasCodeValidation(challenge.validationType)
    val referenceDescription = extractReferenceDescription(challenge.validationType)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Requirements",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        challenge.requirements.forEachIndexed { index, requirement ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${index + 1}. $requirement",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // Reference description for VisualComparison challenges
        if (referenceDescription.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Expected Output",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = referenceDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // Code editor for UnitTest/VisualComparison challenges
        if (hasCodeEditor) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Your Implementation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Edit the code below to complete the challenge, then tap Validate.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CodeEditor(
                code = userCode,
                onCodeChange = onUserCodeChange,
            )
        }

        // Checklist section
        val checklistItems = extractChecklistItems(challenge.validationType)
        if (checklistItems.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Verification Checklist",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            checklistItems.forEachIndexed { index, item ->
                ChecklistRow(
                    item = item,
                    isChecked = checklistState[index] ?: false,
                    onToggle = { onChecklistToggle(index) },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onValidate,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isValidating,
        ) {
            if (isValidating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text("Validating...")
            } else {
                Text("Validate")
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    item: ChecklistItem,
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = { onToggle() },
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (item.hint.isNotBlank()) {
                    Text(
                        text = item.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun extractChecklistItems(type: ValidationType): List<ChecklistItem> = when (type) {
    is ValidationType.Checklist -> type.items
    is ValidationType.Combined -> type.types.flatMap { extractChecklistItems(it) }
    else -> emptyList()
}

private fun hasCodeValidation(type: ValidationType): Boolean = when (type) {
    is ValidationType.UnitTest -> true
    is ValidationType.VisualComparison -> true
    is ValidationType.Combined -> type.types.any { hasCodeValidation(it) }
    else -> false
}

private fun extractReferenceDescription(type: ValidationType): String = when (type) {
    is ValidationType.VisualComparison -> type.referenceDescription
    is ValidationType.Combined -> type.types.firstNotNullOfOrNull {
        extractReferenceDescription(it).takeIf { desc -> desc.isNotBlank() }
    }.orEmpty()
    else -> ""
}
