package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AspectRatioPreset
import com.example.data.model.GridMode
import com.example.data.model.UserSettings
import com.example.ui.theme.BrassGold
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.Graphite
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.Obsidian
import com.example.ui.theme.WarmAsh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    settings: UserSettings,
    onDismiss: () -> Unit,
    onDefaultGridChange: (GridMode) -> Unit,
    onDefaultAspectChange: (AspectRatioPreset) -> Unit,
    onAutoOpenEditorChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onHistogramHintChange: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Graphite,
        contentColor = IvoryPaper,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "Studio Preferences",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IvoryPaper
                )
                Text(
                    text = "Tune your viewfinder defaults before the shutter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolSilver
                )
            }

            HorizontalDivider(color = WarmAsh)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DEFAULT COMPOSITION GRID",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolSilver
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GridMode.entries) { mode ->
                        val selected = mode == settings.defaultGrid
                        FilterChip(
                            selected = selected,
                            onClick = { onDefaultGridChange(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Charcoal,
                                labelColor = CoolSilver,
                                selectedContainerColor = BrassGold,
                                selectedLabelColor = Obsidian
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = WarmAsh,
                                selectedBorderColor = BrassGold
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DEFAULT FRAME ASPECT",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolSilver
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AspectRatioPreset.entries) { ratio ->
                        val selected = ratio == settings.defaultAspectRatio
                        FilterChip(
                            selected = selected,
                            onClick = { onDefaultAspectChange(ratio) },
                            label = { Text(ratio.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Charcoal,
                                labelColor = CoolSilver,
                                selectedContainerColor = BrassGold,
                                selectedLabelColor = Obsidian
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = WarmAsh,
                                selectedBorderColor = BrassGold
                            )
                        )
                    }
                }
            }

            HorizontalDivider(color = WarmAsh)

            SettingSwitchRow(
                title = "Auto-open Darkroom",
                subtitle = "Jump straight into film looks and frames after shooting",
                checked = settings.autoOpenEditor,
                onCheckedChange = onAutoOpenEditorChange,
                testTag = "switch_auto_open_editor"
            )
            SettingSwitchRow(
                title = "Optical Haptics",
                subtitle = "Tactile pulse when your frame locks into alignment",
                checked = settings.hapticsEnabled,
                onCheckedChange = onHapticsChange,
                testTag = "switch_haptics"
            )
            SettingSwitchRow(
                title = "Exposure Telemetry",
                subtitle = "Show focal length, aperture, and ISO readout bar",
                checked = settings.showHistogramHint,
                onCheckedChange = onHistogramHintChange,
                testTag = "switch_telemetry"
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "CADRE · AI COMPOSITION GUIDANCE POWERED BY GEMINI",
                style = MaterialTheme.typography.labelSmall,
                color = CoolSilver.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryPaper
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = CoolSilver
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Obsidian,
                checkedTrackColor = BrassGold,
                uncheckedThumbColor = CoolSilver,
                uncheckedTrackColor = Charcoal,
                uncheckedBorderColor = WarmAsh
            )
        )
    }
}
