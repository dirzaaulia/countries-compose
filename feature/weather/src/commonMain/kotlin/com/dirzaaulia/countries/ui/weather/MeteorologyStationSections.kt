package com.dirzaaulia.countries.ui.weather

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.country.LiveCountryDetails
import com.dirzaaulia.countries.ui.components.SemanticIcon
import com.dirzaaulia.countries.ui.components.UiSymbol
import com.dirzaaulia.countries.ui.components.uiSymbolFor

@Composable
internal fun MeteorologyHeroCard(
    details: LiveCountryDetails,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0x300F172A),
        border = BorderStroke(1.dp, Color(0x3338BDF8)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            WeatherAtmosphericOverlay(
                weatherCode = details.weatherCode,
                tempC = details.weatherTempC,
                modifier = Modifier.matchParentSize(),
            )

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${details.weatherTempC?.toInt() ?: 20}\u00b0",
                                color = Color.White,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Black,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "C",
                                color = Color(0xFF38BDF8),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = details.weatherDescription ?: "Fair Conditions",
                            color = Color(0xFFE2E8F0),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        val feelsLike =
                            (
                                (details.weatherTempC ?: 20.0) +
                                    ((details.weatherHumidity ?: 50) - 50) * 0.05
                            ).toInt()
                        Text(
                            text = "Feels like $feelsLike\u00b0C \u2022 Wind Chill index normal",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                        )
                    }

                    SemanticIcon(
                        symbol = uiSymbolFor(details.weatherIcon ?: "[CLEAR]"),
                        contentDescription = details.weatherDescription,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(36.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SensorBadge(label = "HUMIDITY", value = "${details.weatherHumidity ?: 50}%", symbol = UiSymbol.Rain)
                    SensorBadge(label = "WIND", value = "${details.weatherWindSpeed?.toInt() ?: 12} km/h", symbol = UiSymbol.Wind)
                    SensorBadge(label = "UV INDEX", value = "${details.uvIndex ?: 4.0}", symbol = UiSymbol.Clear)
                    SensorBadge(label = "PRESSURE", value = "${details.surfacePressureHpa?.toInt() ?: 1013} hPa", symbol = UiSymbol.Pressure)
                }
            }
        }
    }
}

@Composable
internal fun DiurnalSolarArcSection(
    details: LiveCountryDetails,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "DIURNAL SOLAR TRAJECTORY ARC",
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0x350F172A),
            border = BorderStroke(1.dp, Color(0x22FFFFFF)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                DiurnalSolarArcCanvas(
                    sunrise = details.sunrise ?: "06:00",
                    sunset = details.sunset ?: "18:00",
                    modifier = Modifier.fillMaxWidth().height(84.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Sunrise ${details.sunrise ?: "06:00"}",
                        color = Color(0xFFFDE68A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Solar Noon",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                    )
                    Text(
                        text = "Sunset ${details.sunset ?: "18:00"}",
                        color = Color(0xFFF97316),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
internal fun HourlyForecastSection(
    details: LiveCountryDetails,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "24-HOUR HOURLY TEMPERATURE & RAIN PROBABILITY",
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0x350F172A),
            border = BorderStroke(1.dp, Color(0x22FFFFFF)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                HourlySplineChart(
                    hourly = details.hourlyForecast,
                    modifier = Modifier.fillMaxWidth().height(130.dp),
                )
            }
        }
    }
}
