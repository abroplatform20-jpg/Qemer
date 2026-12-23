package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.engine.WeaveShape
import com.example.ui.theme.AcaciaSage
import com.example.ui.theme.BrassGold
import com.example.ui.theme.TerracottaWarm
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Authentic minimalist Ethiopian *tibeb* diamond woven border trim.
 */
@Composable
fun TibebBorderStrip(
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    primaryColor: Color = BrassGold,
    accentColor: Color = TerracottaWarm,
    tertiaryColor: Color = AcaciaSage,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val h = size.height
        val w = size.width
        val step = h * 2.2f
        val cy = h / 2f

        // Thin horizontal woven thread lines
        drawLine(
            color = primaryColor.copy(alpha = 0.45f),
            start = Offset(0f, 1f),
            end = Offset(w, 1f),
            strokeWidth = 1f,
        )
        drawLine(
            color = primaryColor.copy(alpha = 0.45f),
            start = Offset(0f, h - 1f),
            end = Offset(w, h - 1f),
            strokeWidth = 1f,
        )

        var x = step / 2f
        var idx = 0
        while (x < w + step) {
            val color = when (idx % 3) {
                0 -> primaryColor
                1 -> accentColor
                else -> tertiaryColor
            }
            val diamond = Path().apply {
                moveTo(x, 1.5f)
                lineTo(x + h * 0.62f, cy)
                lineTo(x, h - 1.5f)
                lineTo(x - h * 0.62f, cy)
                close()
            }
            drawPath(diamond, color = color.copy(alpha = 0.85f))
            drawCircle(
                color = Color(0xFF141110),
                radius = h * 0.14f,
                center = Offset(x, cy),
            )
            x += step
            idx++
        }
    }
}

/**
 * Draws a crisp colorblind-safe geometric weave glyph inside a relic tile or legend.
 */
fun DrawScope.drawWeaveShape(
    shape: WeaveShape,
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float,
) {
    when (shape) {
        WeaveShape.DIAMOND -> {
            val path = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + radius, center.y)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - radius, center.y)
                close()
            }
            drawPath(path, color = color, style = Stroke(width = strokeWidth))
        }

        WeaveShape.CROSS -> {
            drawLine(
                color = color,
                start = Offset(center.x - radius * 0.85f, center.y),
                end = Offset(center.x + radius * 0.85f, center.y),
                strokeWidth = strokeWidth,
            )
            drawLine(
                color = color,
                start = Offset(center.x, center.y - radius * 0.85f),
                end = Offset(center.x, center.y + radius * 0.85f),
                strokeWidth = strokeWidth,
            )
            drawCircle(
                color = color,
                radius = radius * 0.35f,
                center = center,
                style = Stroke(width = strokeWidth * 0.8f),
            )
        }

        WeaveShape.CIRCLE -> {
            drawCircle(
                color = color,
                radius = radius * 0.82f,
                center = center,
                style = Stroke(width = strokeWidth),
            )
        }

        WeaveShape.TRIANGLE -> {
            val path = Path().apply {
                for (i in 0 until 3) {
                    val angle = -PI / 2 + i * (2 * PI / 3)
                    val px = center.x + (radius * cos(angle)).toFloat()
                    val py = center.y + (radius * sin(angle)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(path, color = color, style = Stroke(width = strokeWidth))
        }

        WeaveShape.HEXAGON -> {
            val path = Path().apply {
                for (i in 0 until 6) {
                    val angle = i * (PI / 3)
                    val px = center.x + (radius * cos(angle)).toFloat()
                    val py = center.y + (radius * sin(angle)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(path, color = color, style = Stroke(width = strokeWidth))
        }

        WeaveShape.LOZENGE -> {
            val path = Path().apply {
                moveTo(center.x, center.y - radius * 1.05f)
                lineTo(center.x + radius * 0.68f, center.y)
                lineTo(center.x, center.y + radius * 1.05f)
                lineTo(center.x - radius * 0.68f, center.y)
                close()
            }
            drawPath(path, color = color, style = Stroke(width = strokeWidth))
        }
    }
}
