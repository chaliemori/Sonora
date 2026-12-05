package com.example.musicplayer.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.musicplayer.audio.ParametricEqController
import com.example.musicplayer.audio.ParametricPreset
import java.util.Locale
import kotlin.math.roundToInt

/**
 * «Тонкая настройка» про-режима: автозапас громкости, лимиты полос и усиления,
 * сатурация, кроссфид для наушников и сравнение A/B.
 */
@Composable
fun EqTuningCard() {
    val context = LocalContext.current
    var abSnapshot by remember { mutableStateOf<ParametricPreset?>(null) }

    val autoGain = ParametricEqController.autoGain
    val maxGainDb = ParametricEqController.maxGainDb
    val maxBands = ParametricEqController.maxBands
    val bandCount = ParametricEqController.bands.size
    val saturation = ParametricEqController.saturation
    val crossfeed = ParametricEqController.crossfeed
    val loudnessContour = ParametricEqController.loudnessContour
    val limiterEnabled = ParametricEqController.limiterEnabled
    val deviceAutoEnabled = ParametricEqController.deviceAutoProfileEnabled
    val outputKind = ParametricEqController.currentOutputKind
    val boundPreset = ParametricEqController.deviceBindings[outputKind]
    val peakHz = ParametricEqController.peakBoostHz

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Тонкая настройка",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Лимиты, окрас и контроль перегруза",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Автозапас громкости
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { ParametricEqController.setAutoGain(context, !autoGain) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Авто-запас (anti-clip)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (peakHz > 0f) {
                            "Подрезаю преамп на пике " + formatFreqShortTuning(peakHz)
                        } else {
                            "Преамп подстраивается под кривую сам"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autoGain,
                    onCheckedChange = { ParametricEqController.setAutoGain(context, it) }
                )
            }

            // Лимит усиления полосы
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Предел усиления полосы", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "±" + String.format(Locale.US, "%.0f", maxGainDb) + " дБ",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = maxGainDb,
                onValueChange = { ParametricEqController.setMaxGainDb(context, it.roundToInt().toFloat()) },
                valueRange = ParametricEqController.MIN_GAIN_DB..ParametricEqController.HARD_MAX_GAIN_DB,
                steps = (ParametricEqController.HARD_MAX_GAIN_DB - ParametricEqController.MIN_GAIN_DB).toInt() - 1
            )

            // Число полос
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Максимум полос",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Сейчас в кривой: " + bandCount,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { ParametricEqController.setMaxBands(context, maxBands - 1) },
                            enabled = maxBands > ParametricEqController.MIN_BANDS
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Меньше полос", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = maxBands.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { ParametricEqController.setMaxBands(context, maxBands + 1) },
                            enabled = maxBands < ParametricEqController.HARD_MAX_BANDS
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Больше полос", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Сатурация
            TuningSliderRow(
                title = "Ламповая сатурация",
                valueLabel = saturation.toString() + "%",
                value = saturation.toFloat(),
                valueRange = 0f..100f,
                onValueChange = { ParametricEqController.setSaturation(context, it.roundToInt()) }
            )

            // Кроссфид
            TuningSliderRow(
                title = "Кроссфид для наушников",
                valueLabel = crossfeed.toString() + "%",
                value = crossfeed.toFloat(),
                valueRange = 0f..100f,
                onValueChange = { ParametricEqController.setCrossfeed(context, it.roundToInt()) }
            )

            // Тонкомпенсация ISO-226
            TuningSliderRow(
                title = "Тонкомпенсация (Loudness ISO)",
                valueLabel = loudnessContour.toString() + "%",
                value = loudnessContour.toFloat(),
                valueRange = 0f..100f,
                onValueChange = { ParametricEqController.setLoudnessContour(context, it.roundToInt()) }
            )

            // Лимитер
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { ParametricEqController.setLimiterEnabled(context, !limiterEnabled) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "True-Peak лимитер",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Мягкий ограничитель -0.4 dBFS против цифрового клиппинга",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = limiterEnabled,
                    onCheckedChange = { ParametricEqController.setLimiterEnabled(context, it) }
                )
            }

            // Привязка пресета к аудиовыходу
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Авто-профиль: ${outputKind.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (boundPreset != null) {
                                    "Привязан пресет: $boundPreset"
                                } else {
                                    "Пресет для этого выхода не привязан"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = deviceAutoEnabled,
                            onCheckedChange = { ParametricEqController.setDeviceAutoProfileEnabled(context, it) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = {
                                ParametricEqController.bindCurrentPresetToOutput(context, outputKind)
                                if (!deviceAutoEnabled) {
                                    ParametricEqController.setDeviceAutoProfileEnabled(context, true)
                                }
                                Toast.makeText(
                                    context,
                                    "«${ParametricEqController.selectedPresetName}» привязан к: ${outputKind.title}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape
                        ) {
                            Text("Привязать текущий к ${outputKind.shortLabel}", style = MaterialTheme.typography.labelMedium)
                        }
                        if (boundPreset != null) {
                            IconButton(
                                onClick = { ParametricEqController.clearOutputBinding(context, outputKind) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Отвязать пресет",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        abSnapshot = ParametricEqController.currentPreset("A")
                        Toast.makeText(context, "Кривая A запомнена", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = CircleShape
                ) {
                    Text("Запомнить A", style = MaterialTheme.typography.labelMedium)
                }
                FilledTonalButton(
                    onClick = {
                        val snap = abSnapshot
                        if (snap == null) {
                            Toast.makeText(context, "Сначала запомни кривую A", Toast.LENGTH_SHORT).show()
                        } else {
                            val current = ParametricEqController.currentPreset("B")
                            ParametricEqController.applyPreset(context, snap)
                            abSnapshot = current
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.CompareArrows,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("A / B", style = MaterialTheme.typography.labelMedium)
                }
            }

            TextButton(
                onClick = { ParametricEqController.resetAudioStage(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сбросить сатурацию, кроссфид и панораму", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun TuningSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}

private fun formatFreqShortTuning(freqHz: Float): String {
    return if (freqHz >= 1000f) {
        String.format(Locale.US, "%.1f кГц", freqHz / 1000f)
    } else {
        String.format(Locale.US, "%.0f Гц", freqHz)
    }
}
