package com.robotopia.solarsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun EarthIntroScreen(modifier: Modifier = Modifier) {
    val scrollProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier
            .fillMaxSize()
            .background(AppTheme.Colors.AppBackground)
            .verticalDragGestures(
                onPointerDown = {
                    scope.launch {
                        scrollProgress.snapTo(scrollProgress.value)
                    }
                },
                onScroll = { dragAmount ->
                    scope.launch {
                        scrollProgress.snapTo((scrollProgress.value - dragAmount / 600f).coerceIn(0f, 1f))
                    }
                },
                onDragEnd = { velocity ->
                    scope.launch {
                        val velocityThreshold = 5f
                        val target = if (abs(velocity) > velocityThreshold) {
                            if (velocity < 0) 1f else 0f
                        } else {
                            if (scrollProgress.value < 0.5f) 0f else 1f
                        }
                        scrollProgress.animateTo(
                            target,
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessVeryLow, visibilityThreshold = 0.0001f)
                        )
                    }
                }
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f - scrollProgress.value }
                .background(AppTheme.Brushes.BackgroundGradientOne),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrollProgress.value }
                .background(AppTheme.Brushes.BackgroundGradientTwo),
        )

        Image(
            painter = painterResource(R.drawable.stars),
            contentDescription = "stars",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .wrapContentSize(unbounded = true, align = Alignment.CenterStart)
                .offset(x = (-150).dp)
                .width(800.dp)
        )

        Image(
            painter = painterResource(R.drawable.earth),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .wrapContentSize(align = Alignment.TopCenter, unbounded = true)
                .size(644.dp)
                .graphicsLayer {
                    val scale = 1f - (1f - 200f / 644f) * scrollProgress.value
                    scaleX = scale
                    scaleY = scale

                    val initialCenterY = 240.dp.toPx()
                    val finalCenterY = 36.dp.toPx() + 100.dp.toPx() - 322.dp.toPx()
                    translationY = initialCenterY + (finalCenterY - initialCenterY) * scrollProgress.value

                    alpha = 1f - (1f - 0.5f) * scrollProgress.value
                }
                .glow(
                    color = Color(0x404197E7),
                    blurRadius = 50.dp,
                    inset = 35.dp,
                    shapeRadius = 322.dp
                ),
        )

        EarthHeader(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = -scrollProgress.value * 400.dp.toPx()
                }
        )

        SolarSystemHeader(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 98.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = (1f - scrollProgress.value) * -400.dp.toPx()
                }
        )

        SwipeHint(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .graphicsLayer {
                    translationY = scrollProgress.value * 400.dp.toPx()
                }
        )

    }
}

@Composable
private fun EarthHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Earth",
            style = AppTheme.Typography.Headline,
            color = AppTheme.Colors.TextPrimary,
            modifier = Modifier.padding(top = 56.dp),
        )
        Text(
            text = "A tiny blue world drifting\nthrough the endless dark.",
            style = AppTheme.Typography.Tagline,
            color = AppTheme.Colors.TextPrimary,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SolarSystemHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Our Solar System",
            style = AppTheme.Typography.SectionTitle,
            color = AppTheme.Colors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Earth is only one small part of a much larger\nstory.",
            style = AppTheme.Typography.SectionDescription,
            color = AppTheme.Colors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SwipeHint(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "swipeHint")

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arrowCycle"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.arrow),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer { alpha = progress.getArrowAlpha(0) },
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.arrow),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .padding(top = 24.dp)
                .size(28.dp)
                .graphicsLayer { alpha = progress.getArrowAlpha(1) },
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.arrow),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .padding(top = 48.dp)
                .size(28.dp)
                .graphicsLayer { alpha = progress.getArrowAlpha(2) },
        )
        Text(
            text = "Swipe up to explore",
            style = AppTheme.Typography.BodyLarge,
            color = Color.White,
            modifier = Modifier
                .padding(top = 86.dp)
        )
    }
}

fun Float.getArrowAlpha(arrowIndex: Int): Float {
    val state = toInt() % 3
    return when (arrowIndex) {
        0 if state == 0 -> 1f
        0 if state == 1 -> 0.7f
        0 if state == 2 -> 0.4f
        1 if state == 0 -> 0.7f
        1 if state == 1 -> 0.4f
        1 if state == 2 -> 1f
        2 if state == 0 -> 0.4f
        2 if state == 1 -> 1f
        2 if state == 2 -> 0.7f
        else -> 0.4f
    }
}

private fun Modifier.verticalDragGestures(
    onPointerDown: Density.() -> Unit,
    onScroll: Density.(Float) -> Unit,
    onDragEnd: Density.(velocity: Float) -> Unit
): Modifier = this.pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown()
        onPointerDown()

        var lastY = down.position.y
        var lastVelocity = 0f
        var isDragging = true
        while (isDragging) {
            val event = awaitPointerEvent()
            val changes = event.changes
            if (changes.isNotEmpty()) {
                val change = changes[0]
                if (change.pressed) {
                    val dragAmountPx = change.position.y - lastY
                    lastY = change.position.y
                    lastVelocity = dragAmountPx
                    change.consume()

                    onScroll(dragAmountPx)
                } else {
                    isDragging = false
                }
            }
        }

        onDragEnd(lastVelocity)
    }
}

@Preview(
    name = "State 1 · Earth",
    showSystemUi = true,
    device = "spec:width=360dp,height=800dp,dpi=360",
)
@Composable
private fun EarthIntroPreview() {
    EarthIntroScreen()
}
