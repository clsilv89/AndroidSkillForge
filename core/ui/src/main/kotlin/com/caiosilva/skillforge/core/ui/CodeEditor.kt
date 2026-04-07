package com.caiosilva.skillforge.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val EditorBackground = Color(0xFF1E1E2E)
private val EditorText = Color(0xFFCDD6F4)
private val LineNumberColor = Color(0xFF6C7086)

@Composable
fun CodeEditor(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        color = EditorText,
    )

    val lineCount = remember(code) {
        code.count { it == '\n' } + 1
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = EditorBackground,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 200.dp, max = 400.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Line numbers
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .padding(vertical = 12.dp)
                    .background(EditorBackground),
            ) {
                Text(
                    text = (1..lineCount).joinToString("\n") { it.toString().padStart(3) },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = LineNumberColor,
                    modifier = Modifier.padding(start = 4.dp),
                    lineHeight = 18.sp,
                )
            }

            // Code editor
            BasicTextField(
                value = code,
                onValueChange = onCodeChange,
                textStyle = textStyle.copy(lineHeight = 18.sp),
                cursorBrush = SolidColor(EditorText),
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
            )
        }
    }
}
