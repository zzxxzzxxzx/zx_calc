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
import androidx.compose.ui.unit.IntSize

/**
 * Centralized Material 3 Expressive Motion Tokens for ZX Calc.
 * Tuned for expressive, playful, and crisp 60/90/120Hz frame pacing.
 */
object ZxMotion {

    // Snappy spatial springs (movement, scale, shape morphing)
    fun <T> fastSpatialSpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = 900f
    )

    fun <T> defaultSpatialSpring() = spring<T>(
        dampingRatio = 0.80f,
        stiffness = 540f
    )

    fun <T> slowSpatialSpring() = spring<T>(
        dampingRatio = 0.84f,
        stiffness = 380f
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = 0.62f,
        stiffness = 650f
    )

    fun <T> playfulSpring() = spring<T>(
        dampingRatio = 0.56f,
        stiffness = 520f
    )

    fun <T> keyPressSpring() = spring<T>(
        dampingRatio = 0.66f,
        stiffness = 1100f
    )

    fun <T> morphSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 720f
    )

    fun intSizeSpring() = spring<IntSize>(
        dampingRatio = 0.80f,
        stiffness = 500f
    )

    // Effects springs (color, alpha)
    val colorSpring = spring<Color>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 420f
    )

    val emphasizedEnter = tween<Float>(
        durationMillis = 240,
        easing = FastOutSlowInEasing
    )

    val emphasizedExit = tween<Float>(
        durationMillis = 160,
        easing = FastOutSlowInEasing
    )

    val offsetSpring = spring<IntOffset>(
        dampingRatio = 0.82f,
        stiffness = 560f
    )

    /** Shared-axis horizontal transition for top-level screens (MAIN <-> HISTORY / SETTINGS). */
    fun screenTransition(forward: Boolean): ContentTransform {
        val enterOffset = { fullWidth: Int -> if (forward) fullWidth / 5 else -fullWidth / 5 }
        val exitOffset = { fullWidth: Int -> if (forward) -fullWidth / 6 else fullWidth / 6 }
        return (slideInHorizontally(animationSpec = offsetSpring, initialOffsetX = enterOffset) +
            fadeIn(animationSpec = emphasizedEnter) +
            scaleIn(initialScale = 0.96f, animationSpec = defaultSpatialSpring())) togetherWith
            (slideOutHorizontally(animationSpec = offsetSpring, targetOffsetX = exitOffset) +
                fadeOut(animationSpec = emphasizedExit) +
                scaleOut(targetScale = 0.97f, animationSpec = defaultSpatialSpring()))
    }

    /** Directional slide + parallax + scale transition between modes. */
    fun modeTransition(direction: Int): ContentTransform {
        return (slideInHorizontally(
            animationSpec = offsetSpring,
            initialOffsetX = { fullWidth -> direction * (fullWidth / 4) }
        ) + fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
            scaleIn(initialScale = 0.96f, animationSpec = defaultSpatialSpring())) togetherWith
            (slideOutHorizontally(
                animationSpec = offsetSpring,
                targetOffsetX = { fullWidth -> -direction * (fullWidth / 5) }
            ) + fadeOut(animationSpec = tween(140, easing = FastOutSlowInEasing)) +
                scaleOut(targetScale = 0.97f, animationSpec = defaultSpatialSpring()))
    }

    /** Expressive vertical rolling ticker transition for numeric outputs & previews. */
    fun numberTickerTransition(up: Boolean = true): ContentTransform {
        val dir = if (up) 1 else -1
        return (slideInVertically(
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 760f),
            initialOffsetY = { h -> dir * h / 2 }
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 760f)
        ) + fadeIn(animationSpec = tween(130))) togetherWith
            (slideOutVertically(
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 900f),
                targetOffsetY = { h -> -dir * h / 2 }
            ) + scaleOut(
                targetScale = 0.94f,
                animationSpec = tween(100)
            ) + fadeOut(animationSpec = tween(90)))
    }

    /** Snappy vertical flip-like cross-fade for labels like sin <-> sin⁻¹, DEG <-> RAD. */
    fun flipTransition(): ContentTransform {
        return (slideInVertically(
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 820f),
            initialOffsetY = { h -> -h / 2 }
        ) + scaleIn(
            initialScale = 0.80f,
            animationSpec = bouncySpring()
        ) + fadeIn(animationSpec = tween(140))) togetherWith
            (slideOutVertically(
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 900f),
                targetOffsetY = { h -> h / 2 }
            ) + scaleOut(
                targetScale = 0.82f,
                animationSpec = tween(100)
            ) + fadeOut(animationSpec = tween(100)))
    }

    /** Springy icon morph transition for Copy <-> Checkmark, DarkMode toggle, etc. */
    fun iconMorphTransition(): ContentTransform {
        return (scaleIn(
            initialScale = 0.4f,
            animationSpec = playfulSpring()
        ) + fadeIn(animationSpec = tween(150))) togetherWith
            (scaleOut(
                targetScale = 0.4f,
                animationSpec = tween(110)
            ) + fadeOut(animationSpec = tween(100)))
    }
}
