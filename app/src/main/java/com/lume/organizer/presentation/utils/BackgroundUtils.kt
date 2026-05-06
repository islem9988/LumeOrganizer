package com.lume.organizer.presentation.utils

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class BgColors(val bg: Color, val pattern: Color)

object BackgroundUtils {
    fun getBackgroundColors(background: String, themePrimary: Color = Color(0xFF3B82F6)): BgColors {
        return when (background) {
            "stars" -> BgColors(Color(0xFF0F172A), Color.White)
            "dots" -> BgColors(Color(0xFF1E293B), themePrimary)
            "waves" -> BgColors(Color(0xFF0F172A), themePrimary)
            "hex" -> BgColors(Color(0xFF1E1B4B), themePrimary)
            "cross" -> BgColors(Color(0xFF1E293B), themePrimary)
            else -> BgColors(Color.Transparent, Color.Transparent)
        }
    }
}

@Composable
fun StarsBackground(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    starCount: Int = 120
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val random = kotlin.random.Random(42)
        repeat(starCount) {
            val x = random.nextFloat() * size.width
            val y = random.nextFloat() * size.height
            val radius = random.nextFloat() * 2.5f + 0.5f
            val alpha = random.nextFloat() * 0.7f + 0.3f
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
        repeat(8) {
            val x = random.nextFloat() * size.width
            val y = random.nextFloat() * size.height
            drawStar(Offset(x, y), 8f, 4f, 5, color.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun DotsBackground(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.15f),
    spacing: Float = 35f
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val dotRadius = 3f
        var y = spacing
        while (y < size.height) {
            var x = spacing
            while (x < size.width) {
                drawCircle(
                    color = color,
                    radius = dotRadius,
                    center = Offset(x, y)
                )
                x += spacing
            }
            y += spacing
        }
    }
}

@Composable
fun WavesBackground(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.12f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val waveCount = 5
        for (w in 0 until waveCount) {
            val path = Path()
            val baseY = size.height * (w + 1) / (waveCount + 1)
            path.moveTo(0f, baseY)
            var x = 0f
            while (x < size.width) {
                val controlY = baseY + if (w % 2 == 0) -35f else 35f
                path.quadraticBezierTo(x + 50f, controlY, x + 100f, baseY)
                x += 100f
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
fun HexBackground(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.1f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val hexRadius = 28f
        val hSpacing = hexRadius * 1.5f
        val vSpacing = hexRadius * 1.732f
        var row = 0
        var y = hexRadius
        while (y < size.height + hexRadius) {
            val offsetX = if (row % 2 == 0) 0f else hSpacing * 0.5f
            var x = offsetX + hexRadius
            while (x < size.width + hexRadius) {
                val hexPath = Path()
                for (i in 0 until 6) {
                    val angle = Math.PI / 180 * (60 * i - 30)
                    val hx = x + hexRadius * kotlin.math.cos(angle).toFloat()
                    val hy = y + hexRadius * kotlin.math.sin(angle).toFloat()
                    if (i == 0) hexPath.moveTo(hx, hy)
                    else hexPath.lineTo(hx, hy)
                }
                hexPath.close()
                drawPath(
                    path = hexPath,
                    color = color,
                    style = Stroke(width = 1.dp.toPx())
                )
                x += hSpacing
            }
            y += vSpacing
            row++
        }
    }
}

@Composable
fun CrossBackground(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.12f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val spacing = 50f
        val lineLen = 12f
        var y = spacing
        while (y < size.height) {
            var x = spacing
            while (x < size.width) {
                drawLine(
                    color = color,
                    start = Offset(x - lineLen, y),
                    end = Offset(x + lineLen, y),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = color,
                    start = Offset(x, y - lineLen),
                    end = Offset(x, y + lineLen),
                    strokeWidth = 2.dp.toPx()
                )
                x += spacing
            }
            y += spacing
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    points: Int,
    color: Color
) {
    val path = Path()
    val angle = Math.PI / points
    for (i in 0 until 2 * points) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val theta = Math.PI / 2 + i * angle
        val x = center.x + r * kotlin.math.cos(theta).toFloat()
        val y = center.y - r * kotlin.math.sin(theta).toFloat()
        if (i == 0) path.moveTo(x, y)
        else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
