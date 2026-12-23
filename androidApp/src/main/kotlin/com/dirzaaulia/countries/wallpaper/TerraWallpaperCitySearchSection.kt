package com.dirzaaulia.countries.wallpaper

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WallpaperCitySearchSection(
    activeCity: WallpaperCity,
    recentCities: List<WallpaperCity>,
    onCitySelected: (WallpaperCity) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<WallpaperCity>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(350)
        results = TerraWallpaperGeocodingClient.searchCities(trimmed)
        isSearching = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ActiveCityBadge(activeCity)
        CitySearchInput(
            query = query,
            isSearching = isSearching,
            onQueryChange = { query = it },
            onClear = {
                query = ""
                results = emptyList()
            },
        )
        if (results.isNotEmpty()) {
            CitySearchResultsList(
                results = results,
                onPick = { city ->
                    onCitySelected(city)
                    query = ""
                    results = emptyList()
                },
            )
        } else if (query.trim().length >= 2 && !isSearching) {
            Text(
                text = "No matching cities found. Try another spelling.",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
            )
        }
        if (recentCities.isNotEmpty()) {
            WallpaperSectionLabel("RECENT CITIES")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                recentCities.forEach { city ->
                    WallpaperSelectionChip(city.label, activeCity.id == city.id) {
                        onCitySelected(city)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveCityBadge(city: WallpaperCity) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0x220EA5E9),
        border = BorderStroke(1.dp, Color(0x5538BDF8)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = "Selected city",
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(city.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                val meta = listOf(city.region, city.timezoneId).filter { it.isNotBlank() }.joinToString("  ·  ")
                if (meta.isNotBlank()) {
                    Text(meta, color = Color(0xFF93C5FD), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun CitySearchInput(
    query: String,
    isSearching: Boolean,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text("Search any city worldwide...", color = Color(0xFF64748B), fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search", tint = Color(0xFF94A3B8)) },
        trailingIcon = {
            when {
                isSearching -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color(0xFF38BDF8))
                query.isNotEmpty() ->
                    IconButton(onClick = onClear) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = Color(0xFF94A3B8))
                    }
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF38BDF8),
                unfocusedBorderColor = Color(0xFF1E293B),
                focusedContainerColor = Color(0xFF0F172A),
                unfocusedContainerColor = Color(0xFF0F172A),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CitySearchResultsList(
    results: List<WallpaperCity>,
    onPick: (WallpaperCity) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            results.forEachIndexed { idx, city ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(city) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(city.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    val subtitle = listOf(city.region, city.timezoneId).filter { it.isNotBlank() }.joinToString("  ·  ")
                    if (subtitle.isNotBlank()) {
                        Text(subtitle, color = Color(0xFF94A3B8), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (idx < results.lastIndex) {
                    HorizontalDivider(color = Color(0xFF1E293B))
                }
            }
        }
    }
}
