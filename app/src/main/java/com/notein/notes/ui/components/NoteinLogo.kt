package com.notein.notes.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.notein.notes.ui.theme.LocalNoteinTheme

@Composable
fun NoteinLogo(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val theme = LocalNoteinTheme.current
    val shape = RoundedCornerShape(size * 0.25f)

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                if (theme.glowIntensity > 0f) {
                    drawRoundRect(
                        color = theme.glowColor.copy(alpha = 0.35f * theme.glowIntensity),
                        topLeft = Offset(-3.dp.toPx(), -3.dp.toPx()),
                        size = Size(this.size.width + 6.dp.toPx(), this.size.height + 6.dp.toPx()),
                        cornerRadius = CornerRadius((size * 0.28f).toPx())
                    )
                }
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        theme.cardBackgroundAlt,
                        theme.cardBackground
                    )
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(theme.accentBright, theme.accent, theme.accentDim)
                ),
                shape = shape
            )
            .padding(size * 0.16f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Notebook page
            val pageLeft = w * 0.08f
            val pageTop = h * 0.12f
            val pageW = w * 0.58f
            val pageH = h * 0.78f
            drawRoundRect(
                color = Color(0xFFFFF7E6),
                topLeft = Offset(pageLeft, pageTop),
                size = Size(pageW, pageH),
                cornerRadius = CornerRadius(w * 0.08f)
            )

            // Notebook lines
            val lineColor = theme.accent.copy(alpha = 0.65f)
            for (i in 0..3) {
                val ly = pageTop + pageH * (0.24f + i * 0.18f)
                val lineEnd = if (i == 3) pageLeft + pageW * 0.55f else pageLeft + pageW * 0.78f
                drawLine(
                    color = lineColor,
                    start = Offset(pageLeft + pageW * 0.16f, ly),
                    end = Offset(lineEnd, ly),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
            }

            // Theme-colored feather quill
            val featherPath = Path().apply {
                moveTo(w * 0.92f, h * 0.08f)
                cubicTo(
                    w * 0.72f, h * 0.14f,
                    w * 0.55f, h * 0.36f,
                    w * 0.48f, h * 0.64f
                )
                lineTo(w * 0.54f, h * 0.68f)
                cubicTo(
                    w * 0.70f, h * 0.55f,
                    w * 0.90f, h * 0.32f,
                    w * 0.92f, h * 0.08f
                )
                close()
            }
            drawPath(
                path = featherPath,
                brush = Brush.linearGradient(
                    colors = listOf(theme.accentBright, theme.accent)
                )
            )
            // Quill spine
            drawLine(
                color = theme.accentDim,
                start = Offset(w * 0.46f, h * 0.72f),
                end = Offset(w * 0.88f, h * 0.14f),
                strokeWidth = w * 0.04f,
                cap = StrokeCap.Round
            )
            // Subtle border around feather
            drawPath(
                path = featherPath,
                color = theme.accentBright.copy(alpha = 0.6f),
                style = Stroke(width = w * 0.015f)
            )
        }
    }
}
