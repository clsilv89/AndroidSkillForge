package com.caiosilva.skillforge.core.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.caiosilva.skillforge.core.model.Difficulty

@Composable
fun DifficultyBadge(
    difficulty: Difficulty,
    modifier: Modifier = Modifier,
) {
    val (backgroundColor, textColor) = difficultyColors(difficulty)

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = backgroundColor,
    ) {
        Text(
            text = difficulty.label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

private fun difficultyColors(difficulty: Difficulty): Pair<Color, Color> = when (difficulty) {
    Difficulty.JUNIOR -> Color(0xFFA5D6A7) to Color(0xFF1B5E20)
    Difficulty.INTERMEDIATE -> Color(0xFFFFE082) to Color(0xFF6D4C00)
    Difficulty.ADVANCED -> Color(0xFFFFCC80) to Color(0xFFBF360C)
    Difficulty.EXPERT -> Color(0xFFEF9A9A) to Color(0xFF7F0000)
}
