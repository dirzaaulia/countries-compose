package com.dirzaaulia.countries.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.ui.theme.Spacing
import com.dirzaaulia.countries.ui.theme.extendedColors

data class DataSourceAttribution(
    val name: String,
    val domain: String,
    val description: String,
    val url: String,
)

val APP_DATA_SOURCES =
    listOf(
        DataSourceAttribution("REST Countries v5", "restcountries.com", "Country demographics, flags, currencies, languages, & borders.", "https://restcountries.com"),
        DataSourceAttribution("Open-Meteo Meteorology", "open-meteo.com", "7-day weather forecasts, wind compass, and UV index.", "https://open-meteo.com"),
        DataSourceAttribution("NOAA Space Weather", "swpc.noaa.gov", "Kp-index, solar wind speed, & 1:1 OVATION auroral model.", "https://www.swpc.noaa.gov"),
        DataSourceAttribution("USGS Earthquake Hazards", "earthquake.usgs.gov", "Real-time seismic activity, epicenter coordinates, & fault lines.", "https://earthquake.usgs.gov"),
        DataSourceAttribution("NASA EONET Crisis Tracker", "eonet.gsfc.nasa.gov", "Global natural hazards (wildfires, storms, volcanoes).", "https://eonet.gsfc.nasa.gov"),
        DataSourceAttribution("World Bank Open Data", "data.worldbank.org", "Macroeconomic GDP, CPI inflation %, & unemployment gauges.", "https://data.worldbank.org"),
        DataSourceAttribution("CelesTrak / N2YO", "celestrak.org", "ISS, Hubble, & CSS 3D hovering orbit telemetry.", "https://celestrak.org"),
        DataSourceAttribution("NASA Solar System", "solarsystem.nasa.gov", "Planetary dimensions, atmospheres, and historic probes.", "https://solarsystem.nasa.gov"),
        DataSourceAttribution("FlagCDN", "flagcdn.com", "High-resolution SVG vector flag graphics.", "https://flagcdn.com"),
    )

@Composable
internal fun SupportDeveloperCard(
    onOpenUri: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(Spacing.md),
        color = MaterialTheme.extendedColors.telemetryBackground,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = "TERRA is an open-source multiplatform application built by Dirza Aulia. If you enjoy the app, consider supporting development!",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Button(
                    onClick = { onOpenUri("https://dirzaaulia.com") },
                    shape = RoundedCornerShape(Spacing.sm),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("WEBSITE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onOpenUri("https://ko-fi.com/dirzaaulia") },
                    shape = RoundedCornerShape(Spacing.sm),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF29ABE2)),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("KO-FI", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onOpenUri("https://saweria.co/dirzaaulia") },
                    shape = RoundedCornerShape(Spacing.sm),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5890A)),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("SAWERIA", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun LegalSummaryCard(
    title: String,
    body: String,
    ctaLabel: String,
    ctaUrl: String,
    onOpenUri: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(Spacing.md),
        color = MaterialTheme.extendedColors.telemetryBackground,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
            Text(
                text = body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
            Button(
                onClick = { onOpenUri(ctaUrl) },
                shape = RoundedCornerShape(Spacing.sm),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(ctaLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun DataSourceAttributionCard(
    source: DataSourceAttribution,
    onOpenUri: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(Spacing.sm),
        color = MaterialTheme.extendedColors.telemetryBackground,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
        modifier =
            modifier
                .fillMaxWidth()
                .clickable { onOpenUri(source.url) },
    ) {
        Row(
            modifier = Modifier.padding(Spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    Text(
                        text = source.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = source.domain,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp,
                    )
                }
                Text(
                    text = source.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                )
            }
        }
    }
}
