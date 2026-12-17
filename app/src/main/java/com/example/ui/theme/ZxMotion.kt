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
 * Mirrors M3 spatial & effects spring physics for cohesive, fluid transitions.
 */
object ZxMotion {

    // Spatial springs (movement, scale, shape morphing)
    fun <T> fastSpatialSpring() = spring<T>(
        dampingRatio = 0.65f,
        stiffness = 700f
    )

    fun <T> defaultSpatialSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 420f
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = 0.52f,
        stiffness = 560f
    )

    fun <T> keyPressSpring() = spring<T>(
        dampingRatio = 0.58f,
        stiffness = 950f
    )

    // Effects springs (color, alpha)
    val colorSpring = spring<Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f
    )

    // Emphasized easing specs
    val emphasizedEnter = tween<Float>(
        durationMillis = 280,
        easing = FastOutSlowInEasing
    )

    val emphasizedExit = tween<Float>(
        durationMillis = 190,
        easing = FastOutSlowInEasing
    )

    val offsetSpring = spring<IntOffset>(
        dampingRatio = 0.78f,
        stiffness = 480f
    )

    /** Shared-axis horizontal transition for top-level screens (MAIN <-> HISTORY / SETTINGS). */
    fun screenTransition(forward: Boolean): ContentTransform {
        val slideOffset = { fullWidth: Int -> if (forward) fullWidth / 5 else -fullWidth / 5 }
        val exitOffset = { fullWidth: Int -> if (forward) -fullWidth / 6 else fullWidth / 6 }
        return (slideInHorizontally(animationSpec = offsetSpring, initialOffsetX = slideOffset) +
            fadeIn(animationSpec = emphasizedEnter) +
            scaleIn(initialScale = 0.96f, animationSpec = defaultSpatialSpring())) togetherWith
            (slideOutHorizontally(animationSpec = offsetSpring, targetOffsetX = exitOffset) +
                fadeOut(animationSpec = emphasizedExit) +
                scaleOut(targetScale = 0.97f, animationSpec = defaultSpatialSpring()))
    }

    /** Directional slide + scale transition between Calculator / Scientific / Converter / Programmer / Everyday modes. */
    fun modeTransition(direction: Int): ContentTransform {
        return (slideInHorizontally(
            animationSpec = offsetSpring,
            initialOffsetX = { fullWidth -> direction * (fullWidth / 4) }
        ) + fadeIn(animationSpec = tween(220)) +
            scaleIn(initialScale = 0.97f, animationSpec = defaultSpatialSpring())) togetherWith
            (slideOutHorizontally(
                animationSpec = offsetSpring,
                targetOffsetX = { fullWidth -> -direction * (fullWidth / 5) }
            ) + fadeOut(animationSpec = tween(160)) +
                scaleOut(targetScale = 0.97f, animationSpec = defaultSpatialSpring()))
    }

    /** Vertical rolling ticker transition for numeric outputs & previews. */
    fun numberTickerTransition(up: Boolean = true): ContentTransform {
        val dir = if (up) 1 else -1
        return (slideInVertically(
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 620f),
            initialOffsetY = { h -> dir * h / 2 }
        ) + fadeIn(animationSpec = tween(160)) +
            scaleIn(initialScale = 0.94f, animationSpec = fastSpatialSpring())) togetherWith
            (slideOutVertically(
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 680f),
                targetOffsetY = { h -> -dir * h / 2 }
            ) + fadeOut(animationSpec = tween(110)))
    }
}
