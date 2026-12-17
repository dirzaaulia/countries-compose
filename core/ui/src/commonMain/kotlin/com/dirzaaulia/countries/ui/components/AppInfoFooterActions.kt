package com.dirzaaulia.countries.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.countries.ui.theme.Spacing

@Composable
internal fun LegalActionRow(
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
                    if (showPrivacyPolicy) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    },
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
                    if (showTerms) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    },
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
