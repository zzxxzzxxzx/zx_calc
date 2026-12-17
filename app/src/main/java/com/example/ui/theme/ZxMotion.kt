package com.example.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset

/**
 * Centralized Material 3 Expressive Motion Tokens for ZX Calc.
 * Tuned for crisp, zero-lag 60/90/120Hz frame pacing.
 */
object ZxMotion {

    // Snappy spatial springs (movement, scale, shape morphing)
    fun <T> fastSpatialSpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = 900f
    )

    fun <T> defaultSpatialSpring() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = 560f
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = 0.68f,
        stiffness = 680f
    )

    fun <T> keyPressSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 1200f
    )

    // Effects springs (color, alpha)
    val colorSpring = spring<Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 520f
    )

    val emphasizedEnter = tween<Float>(
        durationMillis = 220,
        easing = FastOutSlowInEasing
    )

    val emphasizedExit = tween<Float>(
        durationMillis = 150,
        easing = FastOutSlowInEasing
    )

    val offsetSpring = spring<IntOffset>(
        dampingRatio = 0.85f,
        stiffness = 640f
    )

    /** Shared-axis horizontal transition for top-level screens (MAIN <-> HISTORY / SETTINGS). */
    fun screenTransition(forward: Boolean): ContentTransform {
        val slideOffset = { fullWidth: Int -> if (forward) fullWidth / 6 else -fullWidth / 6 }
        val exitOffset = { fullWidth: Int -> if (forward) -fullWidth / 7 else fullWidth / 7 }
        return (slideInHorizontally(animationSpec = offsetSpring, initialOffsetX = slideOffset) +
            fadeIn(animationSpec = emphasizedEnter) +
            scaleIn(initialScale = 0.97f, animationSpec = defaultSpatialSpring())) togetherWith
            (slideOutHorizontally(animationSpec = offsetSpring, targetOffsetX = exitOffset) +
                fadeOut(animationSpec = emphasizedExit) +
                scaleOut(targetScale = 0.98f, animationSpec = defaultSpatialSpring()))
    }

    /** Directional slide + fade transition between modes. */
    fun modeTransition(direction: Int): ContentTransform {
        return (slideInHorizontally(
            animationSpec = offsetSpring,
            initialOffsetX = { fullWidth -> direction * (fullWidth / 5) }
        ) + fadeIn(animationSpec = tween(180)) +
            scaleIn(initialScale = 0.98f, animationSpec = defaultSpatialSpring())) togetherWith
            (slideOutHorizontally(
                animationSpec = offsetSpring,
                targetOffsetX = { fullWidth -> -direction * (fullWidth / 6) }
            ) + fadeOut(animationSpec = tween(130)) +
                scaleOut(targetScale = 0.98f, animationSpec = defaultSpatialSpring()))
    }

    /** Fast vertical rolling ticker transition for numeric outputs & previews. */
    fun numberTickerTransition(up: Boolean = true): ContentTransform {
        val dir = if (up) 1 else -1
        return (slideInVertically(
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 820f),
            initialOffsetY = { h -> dir * h / 3 }
        ) + fadeIn(animationSpec = tween(120))) togetherWith
            (slideOutVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 900f),
                targetOffsetY = { h -> -dir * h / 3 }
            ) + fadeOut(animationSpec = tween(90)))
    }
}
