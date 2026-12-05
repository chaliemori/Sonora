package com.example.musicplayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

fun Modifier.sonoraFrostedGlass(
    hazeState: HazeState,
    shape: Shape = RoundedCornerShape(28.dp),
    shadowElevation: Dp = 12.dp
): Modifier = composed {
    val rim = remember {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.40f),
                Color.Transparent,
                Color.White.copy(alpha = 0.12f)
            )
        )
    }
    val glassStyle = remember {
        HazeStyle(
            backgroundColor = Color.Transparent,
            tints = listOf(
                HazeTint(color = Color.White.copy(alpha = 0.10f), blendMode = BlendMode.SrcOver),
                HazeTint(color = Color.White.copy(alpha = 0.16f), blendMode = BlendMode.Saturation)
            ),
            blurRadius = 24.dp,
            noiseFactor = 0.04f
        )
    }
    this
        .shadow(shadowElevation, shape, clip = false, Color.Black.copy(alpha = 0.28f), Color.Black.copy(alpha = 0.36f))
        .clip(shape)
        .hazeEffect(state = hazeState, style = glassStyle)
        .background(Color.White.copy(alpha = 0.06f), shape)
        .border(1.dp, rim, shape)
}
