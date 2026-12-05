package com.example.musicplayer.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Единые физические кривые и хелперы анимаций Sonora в стиле Comp_1.mp4:
 * чистая GPU-физика без лишних ре-лэйаутов (Emphasized Deceleration + чёткая упругая отдача).
 */
object SonoraMotion {
    val EmphasizedEasing = CubicBezierEasing(0.16f, 1.0f, 0.30f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.30f, 0.0f, 0.80f, 0.15f)

    /**
     * Быстрая и плавная кривая контейнерного морфа (мини-плеер ↔ Now Playing):
     * мгновенный отклик с первого кадра, ровный разгон без «мёртвого» старта
     * и мягкий чистый доезд без затянутого хвоста.
     */
    val ContainerEasing = CubicBezierEasing(0.20f, 0.92f, 0.24f, 1.0f)

    /** Длительность контейнерного морфа: быстрые и плавные 360 мс. */
    const val ContainerDurationMs = 360

    fun <T> emphasizedTween(
        durationMs: Int = 240,
        delayMs: Int = 0
    ): TweenSpec<T> = tween(
        durationMillis = durationMs,
        delayMillis = delayMs,
        easing = EmphasizedEasing
    )

    /** Единый твин для всех слоёв контейнерного морфа (лист + обложка + скрим). */
    fun <T> containerTween(
        durationMs: Int = ContainerDurationMs,
        delayMs: Int = 0
    ): TweenSpec<T> = tween(
        durationMillis = durationMs,
        delayMillis = delayMs,
        easing = ContainerEasing
    )

    fun <T> tactileSpring(
        dampingRatio: Float = 0.85f,
        stiffness: Float = 540f
    ) = spring<T>(dampingRatio = dampingRatio, stiffness = stiffness)

    fun <T> softSpring(
        dampingRatio: Float = 0.90f,
        stiffness: Float = 420f
    ) = spring<T>(dampingRatio = dampingRatio, stiffness = stiffness)

    /** Живая выразительная пружина для обложек, активных пилюль и всплывающих бейджей. */
    fun <T> expressiveSpring(
        dampingRatio: Float = 0.68f,
        stiffness: Float = 340f
    ) = spring<T>(dampingRatio = dampingRatio, stiffness = stiffness)

    /** Плавный морфинг иконок (Play/Pause, Repeat, Shuffle). */
    fun iconMorphTransform(): ContentTransform =
        (scaleIn(initialScale = 0.74f, animationSpec = tactileSpring()) + fadeIn(emphasizedTween(150)))
            .togetherWith(
                scaleOut(targetScale = 0.74f, animationSpec = emphasizedTween(95)) + fadeOut(emphasizedTween(85))
            )

    /** Пространственный сдвиг с масштабом для переключения вкладок, треков и разделов. */
    fun spatialSlideFade(dir: Int = 1): ContentTransform =
        (slideInHorizontally(emphasizedTween(220)) { (it * 0.14f * dir).toInt() } +
            scaleIn(initialScale = 0.982f, animationSpec = emphasizedTween(220)) +
            fadeIn(emphasizedTween(180)))
            .togetherWith(
                slideOutHorizontally(emphasizedTween(160)) { (-it * 0.10f * dir).toInt() } +
                    scaleOut(targetScale = 0.988f, animationSpec = emphasizedTween(140)) +
                    fadeOut(emphasizedTween(100))
            )
}

/**
 * Чёткая пружинная отдача при нажатии без дрожания и перелётов.
 */
fun Modifier.sonoraPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = SonoraMotion.tactileSpring(),
        label = "sonoraPressScale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Пружинный морфинг масштаба и скругления (Material Expressive 3) для интерактивных кнопок.
 */
fun Modifier.sonoraMorphPress(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.93f,
    restingCornerDp: Float = 24f,
    pressedCornerDp: Float = 12f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = SonoraMotion.tactileSpring(dampingRatio = 0.68f, stiffness = 460f),
        label = "sonoraMorphScale"
    )
    val corner by animateFloatAsState(
        targetValue = if (pressed) pressedCornerDp else restingCornerDp,
        animationSpec = SonoraMotion.tactileSpring(dampingRatio = 0.72f, stiffness = 480f),
        label = "sonoraMorphCorner"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(RoundedCornerShape(corner.dp))
}
