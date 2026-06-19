package com.robotopia.solarsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun PlanetsList(
    planets: List<Planet>,
    modifier: Modifier = Modifier
) {
    val currentItem = 3f

    Box(
        modifier = modifier
    ) {
        planets.forEachIndexed { index, planet ->
            PlanetInfoCard(
                planet,
                modifier = Modifier
                    .graphicsLayer {
                        translationY =
                            if (index > currentItem) {
                                (size.height + 32.dp.toPx()) * (index - currentItem) +
                                        16.dp.toPx() * (index - 1)
                            }
                            else {
                                16.dp.toPx() * index
                            }
                    }
            )
        }
    }
}

@Preview(
    name = "Planets List Stack",
    showSystemUi = true,
    device = "spec:width=360dp,height=800dp,dpi=360",
)
@Composable
private fun PlanetsListPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.Colors.Background)
    ){
        PlanetsList(
            planets = remember { Planet.planets },
            modifier = Modifier.padding(top = 290.dp, start = 20.dp)
        )
    }
}
