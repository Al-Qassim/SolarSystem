package com.robotopia.solarsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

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
    val drawableRes: Int
)

class PlanetsRepository {
    private val plants: List<Planet> = listOf(
        Planet(
            name = "Saturn",
            nickname = "The Ring Master",
            weightChange = "70kg → 74kg",
            dayLength = "10.7 Hours",
            temperature = "-178°C, Bring a jacket",
            additionalInfo = "Lighter than water",
            drawableRes = R.drawable.saturn
        ),
        Planet(
            name = "Mars",
            nickname = "The next colony",
            weightChange = "70kg → 27kg",
            dayLength = "24.6 Hours",
            temperature = "-65°C, Bring a jacket",
            additionalInfo = "Red Dust Storms",
            drawableRes = R.drawable.mars
        ),
        Planet(
            name = "Mercury",
            nickname = "The Fastest Planet",
            weightChange = "70kg → 26kg",
            dayLength = "1,408 Hours",
            temperature = "167°C",
            additionalInfo = "Birthday every 88 days",
            drawableRes = R.drawable.mercury
        ),
        Planet(
            name = "Venus",
            nickname = "The Toxic Beauty",
            weightChange = "70kg → 63kg",
            dayLength = "243 Days",
            temperature = "465°C",
            additionalInfo = "Sun rises from West",
            drawableRes = R.drawable.venus
        ),
        Planet(
            name = "Jupiter",
            nickname = "The Heavy Giant",
            weightChange = "70kg → 177kg",
            dayLength = "9.9 Hours",
            temperature = "-110°C, Bring a jacket",
            additionalInfo = "Has 95 Moons",
            drawableRes = R.drawable.jupiter
        ),
        Planet(
            name = "Uranus",
            nickname = "The Lazy Iceberg",
            weightChange = "70kg → 62kg",
            dayLength = "17 Hours",
            temperature = "-224°C, Bring 3 jackets",
            additionalInfo = "Diamond Shower",
            drawableRes = R.drawable.uranus
        ),
        Planet(
            name = "Neptune",
            nickname = "The Windy World",
            weightChange = "70kg → 79kg",
            dayLength = "16 Hours",
            temperature = "-214°C, Bring 3 jackets",
            additionalInfo = "Wind faster than Sound",
            drawableRes = R.drawable.neptune
        )
    )

    fun getPlanets(): List<Planet> = plants

}
