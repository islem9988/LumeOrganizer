package com.lume.organizer.presentation.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lume.organizer.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val shimmerProgress = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.8f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(600, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        while (true) {
            shimmerProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(2000, easing = LinearEasing)
            )
            shimmerProgress.snapTo(0f)
        }
    }

    LaunchedEffect(Unit) {
        delay(3000)
        onTimeout()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ShimmerBackground()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .graphicsLayer {
                        this.alpha = alpha.value
                        this.scaleX = scale.value
                        this.scaleY = scale.value
                    }
            ) {
                AlgeriaMapIcon(shimmerProgress.value)

                Text(
                    text = "Sirius",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Lume Organizer",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AlgeriaMapIcon(shimmerProgress: Float) {
    val shimmerColor = Color.White.copy(alpha = 0.8f)

    Box(
        modifier = Modifier.size(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_algeria_map),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(120.dp)
        )

        Canvas(modifier = Modifier.size(120.dp)) {
            val shimmerWidth = size.width * 0.3f
            val shimmerStartX = (size.width + shimmerWidth) * shimmerProgress - shimmerWidth
            clipRect(
                left = shimmerStartX,
                top = 0f,
                right = shimmerStartX + shimmerWidth,
                bottom = size.height
            ) {
                drawRect(
                    color = shimmerColor,
                    size = size,
                    blendMode = BlendMode.SrcAtop
                )
            }
        }
    }
}

@Composable
fun ShimmerBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset"
    )

    val c1 = MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)
    val c2 = MaterialTheme.colorScheme.secondary.copy(alpha = 0.03f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val s1 = 300f
        val x1 = offset * (size.width - s1)
        val y1 = (1 - offset) * (size.height * 0.4f)
        drawCircle(c1, s1, Offset(x1 + s1 / 2, y1 + s1 / 2))

        val s2 = 250f
        val x2 = (1 - offset) * (size.width - s2)
        val y2 = offset * (size.height * 0.3f) + size.height * 0.3f
        drawCircle(c2, s2, Offset(x2 + s2 / 2, y2 + s2 / 2))
    }
}
