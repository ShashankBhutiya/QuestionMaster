package com.shash.questionmaster.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.verticalScrollbar(
    state: ScrollState,
    width: Dp = 6.dp,
    color: Color = Color.DarkGray,
    alpha: Float = 0.5f
): Modifier = composed {
    drawWithContent {
        drawContent()

        val viewportHeight = size.height
        val totalHeight = state.maxValue.toFloat() + viewportHeight

        // Prevent division by zero or unnecessary drawing if content fits in viewport
        if (state.maxValue <= 0) return@drawWithContent

        val scrollbarHeight = (viewportHeight / totalHeight) * viewportHeight
        val scrollOffset = state.value.toFloat()

        // Calculate Y position
        // The scrollbar moves within [0, viewportHeight - scrollbarHeight]
        // Content scrolls within [0, maxValue]
        val scrollbarY = (scrollOffset / state.maxValue.toFloat()) * (viewportHeight - scrollbarHeight)

        drawRoundRect(
            color = color,
            topLeft = Offset(size.width - width.toPx(), scrollbarY),
            size = Size(width.toPx(), scrollbarHeight),
            alpha = alpha,
            cornerRadius = CornerRadius(width.toPx() / 2)
        )
    }
}
