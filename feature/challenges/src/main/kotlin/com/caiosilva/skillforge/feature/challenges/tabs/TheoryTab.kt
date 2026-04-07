package com.caiosilva.skillforge.feature.challenges.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.caiosilva.skillforge.core.model.Challenge
import com.caiosilva.skillforge.core.ui.CodeBlock
import com.caiosilva.skillforge.core.ui.DifficultyBadge

@Composable
fun TheoryTab(
    challenge: Challenge,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DifficultyBadge(difficulty = challenge.difficulty)

        Text(
            text = challenge.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        TheoryContent(content = challenge.theoryContent)

        if (challenge.hints.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Hints",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            challenge.hints.forEachIndexed { index, hint ->
                Text(
                    text = "${index + 1}. $hint",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TheoryContent(
    content: String,
    modifier: Modifier = Modifier,
) {
    val parts = splitByCodeBlocks(content)
    Column(modifier = modifier.fillMaxWidth()) {
        parts.forEach { part ->
            if (part.isCode) {
                CodeBlock(code = part.text)
                Spacer(Modifier.height(8.dp))
            } else {
                Text(
                    text = part.text.trim(),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

private data class ContentPart(val text: String, val isCode: Boolean)

private fun splitByCodeBlocks(content: String): List<ContentPart> {
    val parts = mutableListOf<ContentPart>()
    val regex = Regex("```\\w*\\n(.*?)```", RegexOption.DOT_MATCHES_ALL)
    var lastIndex = 0

    regex.findAll(content).forEach { match ->
        if (match.range.first > lastIndex) {
            val textBefore = content.substring(lastIndex, match.range.first)
            if (textBefore.isNotBlank()) {
                parts.add(ContentPart(textBefore, isCode = false))
            }
        }
        parts.add(ContentPart(match.groupValues[1].trim(), isCode = true))
        lastIndex = match.range.last + 1
    }

    if (lastIndex < content.length) {
        val remaining = content.substring(lastIndex)
        if (remaining.isNotBlank()) {
            parts.add(ContentPart(remaining, isCode = false))
        }
    }

    if (parts.isEmpty()) {
        parts.add(ContentPart(content, isCode = false))
    }

    return parts
}
