package com.dirzaaulia.countries.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.core.dynamicapi.FeatureInstallManager
import com.dirzaaulia.countries.ui.theme.Spacing
import com.dirzaaulia.countries.ui.theme.extendedColors

private const val PRIVACY_SUMMARY_TEXT =
    "1. Zero Personal Data Collection\n" +
        "TERRA does NOT collect, store, or share any personally identifiable information (PII). No user accounts or advertising identifiers are used.\n\n" +
        "2. Network Scientific APIs\n" +
        "Direct requests are made to open scientific APIs (NASA, NOAA, USGS, Open-Meteo, World Bank, REST Countries) to fulfill telemetry data. No personal data is transmitted.\n\n" +
        "3. Local In-Memory Cache\n" +
        "Session data is stored temporarily in local memory to reduce bandwidth and is cleared when the app closes."

private const val TERMS_SUMMARY_TEXT =
    "1. Acceptance of Terms\n" +
        "By accessing TERRA, you agree to these terms. The app is designed for educational and informational visualization.\n\n" +
        "2. Scientific Telemetry Disclaimer\n" +
        "Data is provided 'AS IS' from open scientific sources. Telemetry should not be used for emergency navigation or life-safety decisions.\n\n" +
        "3. Developer Support\n" +
        "Voluntary donations via Ko-fi or Saweria support ongoing independent development."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppInfoSheet(
    onClose: () -> Unit,
    installManager: FeatureInstallManager = remember { FeatureInstallManager() },
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uriHandler = LocalUriHandler.current
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    AdaptiveInfoSheet(
        onDismissRequest = onClose,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.extendedColors.overlayBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = Color(0x99000000),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = Color(0xFF64748B), width = 36.dp, height = 4.dp)
        },
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = Spacing.lg)
                    .padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item { AppInfoHeader(onClose = onClose) }

            item { SectionLabel(text = "SUPPORT THE DEVELOPER") }

            item { SupportDeveloperCard(onOpenUri = uriHandler::openUri) }

            item { SectionLabel(text = "SETTINGS & LEGAL") }

            item {
                LegalActionRow(
                    showPrivacyPolicy = showPrivacyPolicy,
                    showTerms = showTerms,
                    onManageModules = { showSettings = true },
                    onTogglePrivacy = {
                        showPrivacyPolicy = !showPrivacyPolicy
                        if (showPrivacyPolicy) showTerms = false
                    },
                    onToggleTerms = {
                        showTerms = !showTerms
                        if (showTerms) showPrivacyPolicy = false
                    },
                )
            }

            if (showPrivacyPolicy) {
                item {
                    LegalSummaryCard(
                        title = "PRIVACY POLICY",
                        body = PRIVACY_SUMMARY_TEXT,
                        ctaLabel = "OPEN WEB PRIVACY POLICY",
                        ctaUrl = "https://countries-compose-app.web.app/privacy",
                        onOpenUri = uriHandler::openUri,
                    )
                }
            }

            if (showTerms) {
                item {
                    LegalSummaryCard(
                        title = "TERMS & CONDITIONS",
                        body = TERMS_SUMMARY_TEXT,
                        ctaLabel = "OPEN WEB TERMS & CONDITIONS",
                        ctaUrl = "https://countries-compose-app.web.app/tnc",
                        onOpenUri = uriHandler::openUri,
                    )
                }
            }

            item { SectionLabel(text = "DATA SOURCES & ATTRIBUTION") }

            items(APP_DATA_SOURCES) { source ->
                DataSourceAttributionCard(source = source, onOpenUri = uriHandler::openUri)
            }
        }
    }

    if (showSettings) {
        AppSettingsSheet(installManager = installManager, onClose = { showSettings = false })
    }
}

@Composable
private fun AppInfoHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    text = "TERRA",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "v1.0.0",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Text(
                text = "App & Developer Info",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        MinimalistCloseButton(onClick = onClose)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
    )
}

@Composable
private fun LegalActionRow(
    showPrivacyPolicy: Boolean,
    showTerms: Boolean,
    onManageModules: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onToggleTerms: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Button(
            onClick = onManageModules,
            shape = RoundedCornerShape(Spacing.sm),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1.2f),
        ) {
            Text("MANAGE MODULES", fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onTogglePrivacy,
            shape = RoundedCornerShape(Spacing.sm),
            border =
                BorderStroke(
                    1.dp,
                    if (showPrivacyPolicy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                ),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = "PRIVACY",
                color = if (showPrivacyPolicy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        OutlinedButton(
            onClick = onToggleTerms,
            shape = RoundedCornerShape(Spacing.sm),
            border =
                BorderStroke(
                    1.dp,
                    if (showTerms) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                ),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = "TERMS",
                color = if (showTerms) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
