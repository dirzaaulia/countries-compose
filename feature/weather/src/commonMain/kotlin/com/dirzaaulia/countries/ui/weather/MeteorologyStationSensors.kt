package com.dirzaaulia.countries.ui.weather

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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

@Composable
internal fun DailyForecastSection(
    details: LiveCountryDetails,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "7-DAY SYNOPTIC OUTLOOK",
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            details.dailyForecast.forEach { day ->
                DailyForecastRow(day = day)
            }
        }
    }
}

@Composable
internal fun WindAndSensorsSection(
    details: LiveCountryDetails,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "WIND VECTOR & ATMOSPHERIC SENSORS",
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0x350F172A),
                border = BorderStroke(1.dp, Color(0x22FFFFFF)),
                modifier = Modifier.weight(1f),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "WIND BEARING",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    WindCompassCanvas(
                        degrees = details.windDirectionDeg ?: 45.0,
                        modifier = Modifier.size(90.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val knots = ((details.weatherWindSpeed ?: 12.0) * 0.539957).toInt()
                    Text(
                        text = "${(details.windDirectionDeg ?: 45.0).toInt()}\u00b0 \u2022 $knots kts",
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0x350F172A),
                border = BorderStroke(1.dp, Color(0x22FFFFFF)),
                modifier = Modifier.weight(1f),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column {
                        Text(
                            text = "BAROMETRIC PRESSURE",
                            color = Color(0xFF94A3B8),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${details.surfacePressureHpa?.toInt() ?: 1013} hPa",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text =
                                if ((details.surfacePressureHpa ?: 1013.0) >= 1013.0) {
                                    "High Pressure (Stable)"
                                } else {
                                    "Low Pressure (Unstable)"
                                },
                            color = Color(0xFF10B981),
                            fontSize = 10.sp,
                        )
                    }

                    HorizontalDivider(color = Color(0x22FFFFFF))

                    Column {
                        Text(
                            text = "SOLAR UV INDEX",
                            color = Color(0xFF94A3B8),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        val uv = details.uvIndex ?: 3.0
                        val (uvText, uvCol) =
                            when {
                                uv <= 2.9 -> "Low" to Color(0xFF10B981)
                                uv <= 5.9 -> "Moderate" to Color(0xFFF59E0B)
                                uv <= 7.9 -> "Very High" to Color(0xFFEF4444)
                                else -> "Extreme" to Color(0xFF9333EA)
                            }
                        Text(
                            text = "$uv ($uvText)",
                            color = uvCol,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Protection: Sunglasses & SPF",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }
    }
}
