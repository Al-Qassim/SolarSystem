package com.robotopia.solarsystem

import android.graphics.BlurMaskFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF0D0608.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF0D0608.toInt())
        )
        setContent {
            EarthIntroScreen()
        }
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
fun PlanetInfoCard(planet: Planet, modifier: Modifier = Modifier) {
    PlanetInfoCardLayout(
        modifier = modifier,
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
    nameAndNickName: @Composable () -> Unit,
    weightAndDayDurationSection: @Composable () -> Unit,
    temperatureAndInfoSection: @Composable () -> Unit,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = AppTheme.Colors.CardBackground,
                    shape = RoundedCornerShape(20.dp)
                )
                .border(
                    color = AppTheme.Colors.Border,
                    width = 0.5.dp,
                    shape = RoundedCornerShape(20.dp)
                )
                .size(328.dp, 242.dp)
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
        modifier = Modifier.background(AppTheme.Colors.AppBackground),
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

object AppTheme {
    object Colors {
        val CardBackground = Color(0xCC0B1223)
        val TextPrimary = Color.White.copy(alpha = 0.88f)
        val TextSecondary = Color.White.copy(alpha = 0.66f)
        val Border = Color(0xFF2F2E2E)
        val Divider = Color.White.copy(alpha = 0.16f)
        val AppBackground = Color(0xFF0D0608)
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
