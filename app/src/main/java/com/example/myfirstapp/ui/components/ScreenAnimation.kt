package com.example.myfirstapp.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
/**
 * A reusable composable that provides the same animation effect as the Dashboard screen
 * @param delayMillis Delay in milliseconds before showing content (default: 300ms)
 * @param content The content to animate
 */
@Composable
fun AnimatedScreenContent(
    delayMillis: Long = 300L,
    content: @Composable () -> Unit
) {
    var showContent by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(delayMillis)
        showContent = true
    }
    
    AnimatedVisibility(
        visible = showContent,
        enter = fadeIn(animationSpec = tween(500)) + 
                slideInVertically(animationSpec = tween(500)) { it / 2 },
        exit = fadeOut(animationSpec = tween(300))
    ) {
        content()
    }
}

/**
 * A composable that creates a staggered animation effect for lists or grids of items
 * Similar to the dashboard cards animation
 * @param index The index of this item in the list/grid
 * @param baseDelay The base delay before the first item appears
 * @param delayPerItem Additional delay for each subsequent item
 * @param content The content to animate
 */
@Composable
fun StaggeredAnimatedItem(
    index: Int,
    baseDelay: Long = 200L,
    delayPerItem: Long = 100L,
    content: @Composable () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    val scale = remember { androidx.compose.animation.core.Animatable(0.8f) }
    
    val delayMs = baseDelay + (index * delayPerItem)
    
    LaunchedEffect(Unit) {
        delay(delayMs)
        isVisible = true
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it }) + 
                expandVertically() + 
                fadeIn(initialAlpha = 0.3f),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                transformOrigin = TransformOrigin.Center
            }
        ) {
            content()
        }
    }
}

/**
 * A simple fade-in animation with delay
 * @param delayMillis Delay before animation starts
 * @param durationMillis Duration of the animation
 * @param content Content to animate
 */
@Composable
fun FadeInDelayed(
    delayMillis: Long = 300L,
    durationMillis: Int = 500,
    content: @Composable () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(delayMillis)
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(durationMillis)),
        exit = fadeOut(animationSpec = tween(300))
    ) {
        content()
    }
}
/**
 * An animated container that delays and animates its content
 * @param delayMillis Delay in milliseconds before showing content
 * @param content The content to display with animation
 */
@Composable
fun DelayedAnimatedContainer(
    delayMillis: Long = 300L,
    content: @Composable () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(delayMillis)
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(durationMillis = 500)) +
                slideInVertically(initialOffsetY = { it / 3 }),
        exit = fadeOut()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}