package com.dirzaaulia.countries.ui.economy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.country.LiveCountryDetails
import com.dirzaaulia.countries.util.formatDecimal

@Composable
internal fun DemographicsHumanCapitalSection(details: LiveCountryDetails) {
    Text(
        text = "DEMOGRAPHICS & HUMAN CAPITAL",
        color = Color(0xFF94A3B8),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val life = details.lifeExpectancy ?: 74.5
        MetricProgressCard(
            title = "LIFE EXPECTANCY",
            valueText = "${formatDecimal(life)} Years",
            progress = ((life - 50.0) / 40.0).coerceIn(0.0, 1.0).toFloat(),
            barColor = Color(0xFF38BDF8),
            modifier = Modifier.weight(1f),
        )

        val unemp = details.unemploymentRate ?: 4.8
        MetricProgressCard(
            title = "UNEMPLOYMENT RATE",
            valueText = "${formatDecimal(unemp)}%",
            progress = (unemp / 20.0).coerceIn(0.0, 1.0).toFloat(),
            barColor = if (unemp <= 6.0) Color(0xFF10B981) else Color(0xFFF97316),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun EcologicalTransitionSection(details: LiveCountryDetails) {
    Text(
        text = "ECOLOGICAL FOOTPRINT & ENERGY TRANSITION",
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
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val renew = details.renewableEnergyShare ?: 22.4
            TransitionBarRow(
                label = "RENEWABLE ENERGY SHARE",
                valueLabel = "${formatDecimal(renew)}% of Total",
                progress = (renew / 100.0).coerceIn(0.0, 1.0).toFloat(),
                accentColor = Color(0xFF10B981),
            )

            val co2 = details.co2Emissions ?: 4.6
            TransitionBarRow(
                label = "CO2 EMISSIONS (PER CAPITA)",
                valueLabel = "${formatDecimal(co2)} Metric Tons",
                progress = (co2 / 20.0).coerceIn(0.0, 1.0).toFloat(),
                accentColor = Color(0xFFF59E0B),
            )
        }
    }
}

@Composable
private fun MetricProgressCard(
    title: String,
    valueText: String,
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0x350F172A),
        border = BorderStroke(1.dp, Color(0x22FFFFFF)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                text = valueText,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = barColor,
                trackColor = Color(0x22FFFFFF),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
            )
        }
    }
}

@Composable
private fun TransitionBarRow(
    label: String,
    valueLabel: String,
    progress: Float,
    accentColor: Color,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(valueLabel, color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = accentColor,
            trackColor = Color(0x22FFFFFF),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
        )
    }
}
