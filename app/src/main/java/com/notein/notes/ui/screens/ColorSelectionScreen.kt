package com.notein.notes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notein.notes.data.preferences.AppSettings
import com.notein.notes.data.preferences.BorderColorPreset
import com.notein.notes.ui.components.GlowingCard
import com.notein.notes.ui.components.GlowingDivider
import com.notein.notes.ui.components.GlowingPrimaryButton
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings

@Composable
fun ColorSelectionScreen(
    settings: AppSettings,
    onApplyColor: (BorderColorPreset, Long) -> Unit,
    onBack: () -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current

    var selectedPreset by remember(settings.borderColorPreset) { mutableStateOf(settings.borderColorPreset) }
    val initColor = Color(settings.customBorderColorArgb.toInt())
    var red by remember { mutableFloatStateOf(initColor.red) }
    var green by remember { mutableFloatStateOf(initColor.green) }
    var blue by remember { mutableFloatStateOf(initColor.blue) }
    var showCustomPicker by remember { mutableStateOf(settings.borderColorPreset == BorderColorPreset.CUSTOM) }

    val customColor = Color(red, green, blue, 1f)
    val previewColor = if (selectedPreset == BorderColorPreset.CUSTOM) {
        customColor
    } else {
        Color(selectedPreset.defaultArgb.toInt())
    }

    val presets = listOf(
        BorderColorPreset.GOLD to strings.colorGold,
        BorderColorPreset.BLUE to strings.colorBlue,
        BorderColorPreset.PURPLE to strings.colorPurple,
        BorderColorPreset.GREEN to strings.colorGreen,
        BorderColorPreset.RED to strings.colorRed,
        BorderColorPreset.PINK to strings.colorPink,
        BorderColorPreset.CYAN to strings.colorCyan,
        BorderColorPreset.ORANGE to strings.colorOrange,
        BorderColorPreset.WHITE to strings.colorWhite
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = theme.accent)
            }
            Column {
                Text(
                    text = strings.colorScreenTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.colorScreenSubtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 3x3 Color Grid
            presets.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (preset, label) ->
                        val color = Color(preset.defaultArgb.toInt())
                        val isSelected = selectedPreset == preset
                        GlowingCard(
                            modifier = Modifier.weight(1f),
                            borderColor = if (isSelected) color else color.copy(alpha = 0.5f),
                            onClick = {
                                selectedPreset = preset
                                showCustomPicker = false
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .drawBehind {
                                            drawCircle(color = color.copy(alpha = 0.45f), radius = size.minDimension * 0.65f)
                                        }
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(Icons.Rounded.Check, null, tint = Color(0xFF05070B), modifier = Modifier.size(22.dp))
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(label, color = theme.textPrimary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Custom Color Picker toggle & sliders
            GlowingCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (selectedPreset == BorderColorPreset.CUSTOM) customColor else theme.accent,
                onClick = {
                    selectedPreset = BorderColorPreset.CUSTOM
                    showCustomPicker = !showCustomPicker
                },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.ColorLens, null, tint = customColor)
                        Text(strings.customColor, color = theme.textPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(customColor)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }

                if (showCustomPicker) {
                    Spacer(Modifier.height(10.dp))
                    Text("R: ${(red * 255).toInt()}", color = Color(0xFFEF4444), style = MaterialTheme.typography.labelMedium)
                    Slider(value = red, onValueChange = { red = it; selectedPreset = BorderColorPreset.CUSTOM }, colors = SliderDefaults.colors(thumbColor = Color(0xFFEF4444), activeTrackColor = Color(0xFFEF4444)))
                    Text("G: ${(green * 255).toInt()}", color = Color(0xFF22C55E), style = MaterialTheme.typography.labelMedium)
                    Slider(value = green, onValueChange = { green = it; selectedPreset = BorderColorPreset.CUSTOM }, colors = SliderDefaults.colors(thumbColor = Color(0xFF22C55E), activeTrackColor = Color(0xFF22C55E)))
                    Text("B: ${(blue * 255).toInt()}", color = Color(0xFF3B82F6), style = MaterialTheme.typography.labelMedium)
                    Slider(value = blue, onValueChange = { blue = it; selectedPreset = BorderColorPreset.CUSTOM }, colors = SliderDefaults.colors(thumbColor = Color(0xFF3B82F6), activeTrackColor = Color(0xFF3B82F6)))
                }
            }

            // Live Note Preview Card
            GlowingCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = previewColor,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = strings.previewTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = previewColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                GlowingDivider(color = previewColor, thickness = 3.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.previewBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            GlowingPrimaryButton(
                text = strings.applyTheme,
                icon = Icons.Rounded.Check,
                containerColor = previewColor,
                onClick = {
                    val argb = if (selectedPreset == BorderColorPreset.CUSTOM) {
                        customColor.toArgb().toLong() and 0xFFFFFFFFL
                    } else {
                        selectedPreset.defaultArgb
                    }
                    onApplyColor(selectedPreset, argb)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
