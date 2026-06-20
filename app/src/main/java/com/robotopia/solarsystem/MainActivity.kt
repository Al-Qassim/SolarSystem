package com.robotopia.solarsystem

import android.graphics.BlurMaskFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0x00000000),
            navigationBarStyle = SystemBarStyle.dark(0x00000000)
        )
        setContent {
            SolarSystemScreen()
        }
    }
}

@Composable
fun SolarSystemScreen(modifier: Modifier = Modifier) {
    val scrollProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier
            .fillMaxSize()
            .background(AppTheme.Colors.Background)
            .verticalDragGestures(
                onPointerDown = {
                    scope.launch {
                        scrollProgress.snapTo(scrollProgress.value)
                    }
                },
                onScroll = { dragAmount ->
                    scope.launch {
                        scrollProgress.snapTo(
                            (scrollProgress.value - dragAmount / 600f).coerceIn(0f, 1f)
                        )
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
                            animationSpec = spring(
                                dampingRatio = 0.8f,
                                stiffness = Spring.StiffnessVeryLow,
                                visibilityThreshold = 0.0001f
                            )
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
                    translationY =
                        initialCenterY + (finalCenterY - initialCenterY) * scrollProgress.value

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

        PlanetsList(
            planets = remember { Planet.planets },
            onHideList = {
                scope.launch {
                    scrollProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.8f,
                            stiffness = Spring.StiffnessVeryLow,
                            visibilityThreshold = 0.0001f
                        )
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .padding(top = 290.dp, start = 20.dp)
                .fillMaxSize()
                .graphicsLayer { translationY = (1f - scrollProgress.value) * 600.dp.toPx() }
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
            animation = tween(1200, easing = LinearEasing),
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
                .graphicsLayer { alpha = getArrowAlpha(progress) },
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.arrow),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .padding(top = 24.dp)
                .size(28.dp)
                .graphicsLayer { alpha = getArrowAlpha((progress + 1) % 3) },
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.arrow),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .padding(top = 48.dp)
                .size(28.dp)
                .graphicsLayer { alpha = getArrowAlpha((progress + 2) % 3) },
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


@Composable
fun PlanetsList(
    planets: List<Planet>,
    onHideList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentItem = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val scrollDisablingHelper = remember { ScrollDisablingHelper() }
    val density = LocalDensity.current

    val planetStates = rememberPlanetStates(planets)

    val itemHeightPx = with(density) { 242.dp.toPx() }
    val spaceBetweenPx = with(density) { 32.dp.toPx() }
    val collapsedSpaceBetweenPx = with(density) { 16.dp.toPx() }
    val stridePx = itemHeightPx + spaceBetweenPx

    val visibleIndices by remember {
        derivedStateOf {
            val currentIdx = currentItem.value
            (0..ceil(currentIdx + 3).toInt())
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalDragGestures(
                onPointerDown = {
                    if (scrollDisablingHelper.isScrollingDisabled) return@verticalDragGestures
                    scope.launch { currentItem.snapTo(currentItem.value) }
                },
                onScroll = { dragAmount ->
                    if (scrollDisablingHelper.isScrollingDisabled) return@verticalDragGestures
                    if (currentItem.value == 0f && dragAmount > 0f) {
                        onHideList()
                        scrollDisablingHelper.disableScrollFor(DISABLE_PLANETS_LIST_SCROLL_DURATION_MS)
                    } else scope.launch {
                        currentItem.snapTo(
                            (currentItem.value - dragAmount / stridePx)
                                .coerceIn(0f, (planets.size - 1).toFloat())
                        )
                    }
                },
                onDragEnd = { velocity ->
                    if (scrollDisablingHelper.isScrollingDisabled) return@verticalDragGestures
                    scope.launch {
                        val velocityThreshold = 5f
                        val shoot = abs(velocity) / velocityThreshold / 25
                        val target = when {
                            velocity < -velocityThreshold -> ceil(currentItem.value + shoot)
                            velocity > velocityThreshold -> floor(currentItem.value - shoot)
                            else -> currentItem.value.roundToInt().toFloat()
                        }.coerceIn(0f, (planets.size - 1).toFloat())
                        currentItem.snapTo(target)
                    }
                }
            )
    ) {
        LaunchedEffect(planetStates) {
            snapshotFlow { currentItem.value }
                .collectLatest { currentScrollValue ->
                    planetStates.forEach { state ->
                        launch {
                            state.planetRelativeIndexAnimated.animateTo(
                                state.index - currentScrollValue,
                                animationSpec = spring(0.75f, 100f, 0.0001f)
                            )
                        }

                        launch {
                            val target = collapsedSpaceBetweenPx * state.index +
                                    if (state.index > currentScrollValue) {
                                        (itemHeightPx + collapsedSpaceBetweenPx) * (state.index - currentScrollValue)
                                    } else {
                                        0f
                                    }
                            state.translationYAnimated.animateTo(
                                target,
                                animationSpec = spring(0.75f, 100f, 0.0001f)
                            )
                        }
                    }
                }
        }

        planetStates.forEach { state ->
            if (state.index in visibleIndices) {
                key(state.index) {
                    PlanetInfoCard(
                        planet = state.planet,
                        imageAlpha = {
                            lerp(
                                1f,
                                0.32f,
                                (-0.5f - state.planetRelativeIndexAnimated.value).coerceIn(0f, 0.5f) / 0.5f
                            )
                        },
                        backgroundAlpha = {
                            if (state.index == 0) {
                                lerp(
                                    0.80f,
                                    1f,
                                    (-state.planetRelativeIndexAnimated.value).coerceIn(0f, 0.5f) / 0.5f
                                )
                            } else {
                                lerp(
                                    0.80f,
                                    1f,
                                    (0.5f - state.planetRelativeIndexAnimated.value).coerceIn(0f, 0.5f) / 0.5f
                                )
                            }
                        },
                        modifier = Modifier.graphicsLayer {
                            translationY = state.translationYAnimated.value
                        }
                    )
                }
            }
        }
    }
}

class PlanetState(
    val planet: Planet,
    val index: Int
) {
    val translationYAnimated = Animatable(0f)
    val planetRelativeIndexAnimated = Animatable(0f)
}

@Composable
fun rememberPlanetStates(planets: List<Planet>): List<PlanetState> {
    return remember(planets) {
        planets.mapIndexed { index, planet -> PlanetState(planet, index) }
    }
}

class ScrollDisablingHelper {
    private var diableTime: Long = 0L
    private var disableScrollDuration: Long = 0
    val isScrollingDisabled get() = System.currentTimeMillis() - diableTime < disableScrollDuration

    fun disableScrollFor(duration: Long) {
        disableScrollDuration = duration
        diableTime = System.currentTimeMillis()
    }

}

private const val DISABLE_PLANETS_LIST_SCROLL_DURATION_MS = 1000L

fun getArrowAlpha(value: Float): Float {
    return lerp(1f, 0.7f, value.coerceIn(0f, 1f)) +
            lerp(0f, 0.4f - 0.7f, (value - 1).coerceIn(0f, 1f)) +
            lerp(0f, 1f - 0.4f, (value - 2).coerceIn(0f, 1f))
}

fun Modifier.verticalDragGestures(
    onPointerDown: PointerInputChange.() -> Unit,
    onScroll: Density.(Float) -> Unit,
    onDragEnd: Density.(velocity: Float) -> Unit
): Modifier = this.pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        onPointerDown(down)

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

private fun Modifier.detectVerticalDragDirection(
    onDragUp: () -> Unit,
    onDragDown: () -> Unit,
    onDownEvent: (PointerInputChange.() -> Unit)? = null
): Modifier = this.pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown()
        onDownEvent?.invoke(down)

        var lastY = down.position.y
        val movementThreshold = 0f
        var decided = false
        var isDragUp = false

        while (!decided) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull()
            if (change != null && change.pressed) {
                val dragAmountPx = change.position.y - lastY
                if (abs(dragAmountPx) > movementThreshold) {
                    decided = true
                    isDragUp = dragAmountPx < 0
                }
                lastY = change.position.y
            } else {
                break
            }
        }

        if (isDragUp) onDragUp() else onDragDown()
    }
}

data class Planet(
    val name: String,
    val nickname: String,
    val weightChange: String,
    val dayLength: String,
    val temperature: String,
    val additionalInfo: String,
    val drawableRes: Int,
    val shadowColor: Long
) {
    companion object {
        val planets: List<Planet> = listOf(
            Planet(
                name = "Saturn",
                nickname = "The Ring Master",
                weightChange = "70kg → 74kg",
                dayLength = "10.7 Hours",
                temperature = "-178°C, Bring a jacket",
                additionalInfo = "Lighter than water",
                drawableRes = R.drawable.saturn,
                shadowColor = 0x80AB4F20
            ),
            Planet(
                name = "Mars",
                nickname = "The next colony",
                weightChange = "70kg → 27kg",
                dayLength = "24.6 Hours",
                temperature = "-65°C, Bring a jacket",
                additionalInfo = "Red Dust Storms",
                drawableRes = R.drawable.mars,
                shadowColor = 0x80FF844E
            ),
            Planet(
                name = "Mercury",
                nickname = "The Fastest Planet",
                weightChange = "70kg → 26kg",
                dayLength = "1,408 Hours",
                temperature = "167°C",
                additionalInfo = "Birthday every 88 days",
                drawableRes = R.drawable.mercury,
                shadowColor = 0x80095B91
            ),
            Planet(
                name = "Venus",
                nickname = "The Toxic Beauty",
                weightChange = "70kg → 63kg",
                dayLength = "243 Days",
                temperature = "465°C",
                additionalInfo = "Sun rises from West",
                drawableRes = R.drawable.venus,
                shadowColor = 0x80C69E4A
            ),
            Planet(
                name = "Jupiter",
                nickname = "The Heavy Giant",
                weightChange = "70kg → 177kg",
                dayLength = "9.9 Hours",
                temperature = "-110°C, Bring a jacket",
                additionalInfo = "Has 95 Moons",
                drawableRes = R.drawable.jupiter,
                shadowColor = 0x80FF8332
            ),
            Planet(
                name = "Uranus",
                nickname = "The Lazy Iceberg",
                weightChange = "70kg → 62kg",
                dayLength = "17 Hours",
                temperature = "-224°C, Bring 3 jackets",
                additionalInfo = "Diamond Shower",
                drawableRes = R.drawable.uranus,
                shadowColor = 0x8031CFDB
            ),
            Planet(
                name = "Neptune",
                nickname = "The Windy World",
                weightChange = "70kg → 79kg",
                dayLength = "16 Hours",
                temperature = "-214°C, Bring 3 jackets",
                additionalInfo = "Wind faster than Sound",
                drawableRes = R.drawable.neptune,
                shadowColor = 0x802CA6DB
            )
        )
    }
}

@Composable
fun PlanetInfoCard(
    planet: Planet,
    modifier: Modifier = Modifier,
    imageAlpha: (() -> Float)? = null,
    backgroundAlpha: (() -> Float)? = null
) {
    PlanetInfoCardLayout(
        modifier = modifier
            .size(328.dp, 242.dp),
        background = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        backgroundAlpha?.let { alpha = it.invoke() }
                    }
                    .background(
                        color = AppTheme.Colors.CardBackground,
                        shape = RoundedCornerShape(20.dp)
                    )
            )
        },
        image = {
            Image(
                painter = painterResource(planet.drawableRes),
                contentDescription = planet.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .offset(y = (-16).dp)
                    .width(112.dp)
                    .heightIn(max = 112.dp)
                    .graphicsLayer {
                        imageAlpha?.let {
                            alpha = it.invoke()
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                        }
                    }
                    .glow(
                        color = Color(planet.shadowColor),
                        blurRadius = 100.dp,
                    )
            )
        },
        nameAndNickName = {
            PlanetNameAndNickName(
                planet = planet,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 137.dp, top = 14.dp, end = 16.dp)
            )
        },
        weightAndDayDurationSection = {
            WeightAndDayDurationSection(
                planet = planet,
                Modifier.padding(top = 54.dp)
            )
        },
        temperatureAndInfoSection = {
            TemperatureAndInfoSection(
                planet = planet,
                modifier = Modifier
            )
        }
    )
}

@Composable
fun PlanetInfoCardLayout(
    image: @Composable () -> Unit,
    background: @Composable () -> Unit,
    nameAndNickName: @Composable () -> Unit,
    weightAndDayDurationSection: @Composable () -> Unit,
    temperatureAndInfoSection: @Composable () -> Unit,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
    ) {
        background()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    color = AppTheme.Colors.Border,
                    width = 0.5.dp,
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            nameAndNickName()
            weightAndDayDurationSection()
            Box(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(AppTheme.Colors.Divider)
            )
            temperatureAndInfoSection()
        }
        image()
    }
}

@Composable
fun PlanetNameAndNickName(planet: Planet, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = planet.name,
            style = AppTheme.Typography.Title,
            color = AppTheme.Colors.TextPrimary
        )
        Text(
            text = planet.nickname,
            style = AppTheme.Typography.Subtitle,
            color = AppTheme.Colors.TextSecondary
        )
    }
}

@Composable
fun WeightAndDayDurationSection(planet: Planet, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        InfoItem(
            iconRes = R.drawable.weight_scale,
            label = "You Would Weigh",
            value = planet.weightChange,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .width(0.5.dp)
                .height(30f.dp)
                .background(AppTheme.Colors.Divider)
        )
        InfoItem(
            iconRes = R.drawable.sun,
            label = "One Day",
            value = planet.dayLength,
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
        )
    }
}
@Composable
fun TemperatureAndInfoSection(planet: Planet, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        InfoItem(
            iconRes = R.drawable.temperature,
            label = "Temperature",
            value = planet.temperature,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .width(0.5.dp)
                .height(30f.dp)
                .background(AppTheme.Colors.Divider)
        )
        InfoItem(
            iconRes = R.drawable.alert_circle,
            label = "Additional info",
            value = planet.additionalInfo,
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
        )
    }
}


@Composable
fun InfoItem(
    iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = AppTheme.Colors.TextSecondary
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = AppTheme.Typography.Label,
                color = AppTheme.Colors.TextSecondary
            )
            Text(
                text = formatInfoItemValue(value),
                style = AppTheme.Typography.Body,
                color = AppTheme.Colors.TextPrimary
            )
        }
    }
}

fun Modifier.glow(
    color: Color,
    blurRadius: Dp = 8.dp,
    shapeRadius: Dp = 0.dp,
    spread: Float = 1f,
    inset: Dp = 0.dp
): Modifier = this.drawBehind {
    val blurRadiusPx = blurRadius.toPx() * spread
    val shapeRadiusPx = shapeRadius.toPx()
    val insetPx = inset.toPx()

    if (blurRadiusPx > 0f) {
        drawIntoCanvas { canvas ->
            val paint = Paint()
            val frameworkPaint = paint.asFrameworkPaint()

            frameworkPaint.color = color.toArgb()

            frameworkPaint.maskFilter = BlurMaskFilter(
                blurRadiusPx,
                BlurMaskFilter.Blur.NORMAL
            )

            canvas.drawRoundRect(
                left = insetPx,
                top = insetPx,
                right = size.width - insetPx,
                bottom = size.height - insetPx,
                radiusX = shapeRadiusPx,
                radiusY = shapeRadiusPx,
                paint = paint
            )
        }
    }
}

fun formatInfoItemValue(value: String): AnnotatedString {
    return if (value.contains(",")) {
        buildAnnotatedString {
            val parts = value.split(", ")
            if (parts.size == 2) {
                append(parts[0])
                append(", ")
                withStyle(
                    SpanStyle(
                        color = AppTheme.Colors.TextSecondary,
                        fontSize = 10.sp
                    )
                ) {
                    append(parts[1])
                }
            } else {
                append(value)
            }
        }
    } else {
        buildAnnotatedString { append(value) }
    }
}

@Preview(
    widthDp = 360,
    heightDp = 800,
    showBackground = true,
    backgroundColor = 0x0B1223CC
)
@Composable
fun PlanetInfoCardPreview() {
    val planets: List<Planet> = remember { Planet.planets }
    LazyColumn(
        modifier = Modifier.background(AppTheme.Colors.Background),
        verticalArrangement = Arrangement.spacedBy(32.dp),
        contentPadding = PaddingValues(
            top = 32.dp,
            bottom = 32.dp,
            start = 20.dp,
            end = 12.dp
        )
    ) {
        planets.forEach {
            item {
                PlanetInfoCard(
                    planet = it
                )
            }
        }
    }
}

@Preview(
    name = "State 1 · Earth",
    showSystemUi = true,
    device = "spec:width=360dp,height=800dp,dpi=360",
)
@Composable
private fun Preview() {
    SolarSystemScreen()
}


object AppTheme {
    object Colors {
        val CardBackground = Color(0xFF0B1223)
        val TextPrimary = Color.White.copy(alpha = 0.88f)
        val TextSecondary = Color.White.copy(alpha = 0.66f)
        val Border = Color(0xFF2F2E2E)
        val Divider = Color.White.copy(alpha = 0.16f)
        val Background = Color(0xFF0D0608)
    }

    object Brushes {
        val BackgroundGradientOne = Brush.verticalGradient(
            0.00f to Color(0x00000000),
            0.25f to Color(0xFF060816),
            0.43f to Color(0xFF0F172A),
            1.00f to Color(0xFF020D3C),
        )

        val BackgroundGradientTwo = Brush.verticalGradient(
            0.00f to Color(0xFF1E1B4B),
            0.50f to Color(0xFF0F172A),
            1.00f to Color(0xFF030712),
        )
    }

    object Typography {
        private val RubikFont = FontFamily(
            Font(R.font.rubik_regular, FontWeight.Normal),
            Font(R.font.rubik_medium, FontWeight.Medium),
            Font(R.font.rubik_bold, FontWeight.Bold)
        )

        private val LilyFont = FontFamily(
            Font(R.font.lily_script_one_regular, FontWeight.Normal)
        )

        val Title = TextStyle(
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = RubikFont,
            letterSpacing = 0.25.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val Subtitle = TextStyle(
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = RubikFont,
            letterSpacing = 0.25.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val Label = TextStyle(
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = RubikFont,
            letterSpacing = 0.25.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val Body = TextStyle(
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = RubikFont,
            letterSpacing = 0.25.sp,
            lineHeight = 14.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val Headline = TextStyle(
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = RubikFont,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val Tagline = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = LilyFont,
            lineHeight = 22.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val BodyLarge = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = RubikFont,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val SectionTitle = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = RubikFont,
            letterSpacing = 0.25.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Bottom,
                trim = LineHeightStyle.Trim.None
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )

        val SectionDescription = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = LilyFont,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            ),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )
    }
}
