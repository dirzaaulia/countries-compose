package com.dirzaaulia.countries.ui.flight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.domain.country.Country
import com.dirzaaulia.countries.ui.components.AdaptiveInfoSheet
import com.dirzaaulia.countries.ui.components.MinimalistCloseButton
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightRouteHudCard(
    origin: Country,
    destination: Country,
    distanceKm: Double,
    onRandomRoute: () -> Unit,
    onClose: () -> Unit,
    allCountries: List<Country> = emptyList(),
    onSelectOrigin: ((Country) -> Unit)? = null,
    onSelectDestination: ((Country) -> Unit)? = null,
    isSupersonic: Boolean = false,
    onToggleSupersonic: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pickingFor by remember { mutableStateOf<String?>(null) }

    val speedKmh = if (isSupersonic) 2335.0 else 850.0
    val machNumber = if (isSupersonic) "Mach 2.2 (SST Concorde)" else "Mach 0.78 (Commercial Airliner)"
    val estHours = (distanceKm / speedKmh * 10).roundToInt() / 10.0
    val estMiles = (distanceKm * 0.621371).roundToInt()

    AdaptiveInfoSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color(0xF20B1220),
        contentColor = Color.White,
        scrimColor = Color.Transparent,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = if (isSupersonic) Color(0xFFEF4444) else Color(0xFFF59E0B),
                width = 36.dp,
                height = 4.dp,
            )
        },
        modifier = modifier,
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isSupersonic) "SUPERSONIC INTERCONTINENTAL CORRIDOR" else "GEODESIC FLIGHT ROUTE (GREAT CIRCLE)",
                            color = if (isSupersonic) Color(0xFFEF4444) else Color(0xFFF59E0B),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        )
                        MinimalistCloseButton(onClick = onClose)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    RouteEndpointsRow(
                        origin = origin,
                        destination = destination,
                        isSupersonic = isSupersonic,
                        canPickOrigin = onSelectOrigin != null,
                        canPickDestination = onSelectDestination != null,
                        onPickOrigin = { pickingFor = "origin" },
                        onPickDestination = { pickingFor = "destination" },
                    )

                    val activePicker = pickingFor
                    if (activePicker != null && allCountries.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        RouteCountryPickerCard(
                            pickingFor = activePicker,
                            candidates = allCountries.take(6),
                            onSelectCountry = { chosen ->
                                if (activePicker == "origin") {
                                    onSelectOrigin?.invoke(chosen)
                                } else {
                                    onSelectDestination?.invoke(chosen)
                                }
                                pickingFor = null
                            },
                            onCancel = { pickingFor = null },
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FlightMetricsRow(
                        distanceKm = distanceKm,
                        estMiles = estMiles,
                        estHours = estHours,
                        machNumber = machNumber,
                        isSupersonic = isSupersonic,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FlightRouteActionsRow(
                        isSupersonic = isSupersonic,
                        onToggleSupersonic = onToggleSupersonic,
                        onRandomRoute = onRandomRoute,
                    )
                }
            }
        }
    }
}
