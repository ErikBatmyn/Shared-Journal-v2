package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.InnerRoomTab
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.WarmWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * True when the user has turned off / minimized animations in Android system settings
 * (analogous to CSS prefers-reduced-motion).
 */
val LocalReduceMotion = compositionLocalOf { false }

private val SlowEditorialEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val DoorPanelDark = Color(0xFF161514)
private val DoorPanelEdge = Color(0xFF282522)
private val WarmDoorLight = Color(0xFFFFE4BD)

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        } catch (_: Throwable) {
            false
        }
    }
}

/**
 * Two dark wooden panels sliding apart smoothly from the center like quiet library doors.
 * Renders a soft warm light seam spilling through the gap as the doors part.
 * Automatically disables panels and uses a simple calm fade when Reduce Motion is active.
 */
@Composable
fun DoorTransitionOverlay(
    triggerCount: Int,
    isSplashEnter: Boolean,
    onMidpointSwap: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val doorOpenProgress = remember { Animatable(1f) } // 0f = closed, 1f = fully parted
    val scrimAlpha = remember { Animatable(0f) }
    val lightGlowAlpha = remember { Animatable(0f) }

    LaunchedEffect(triggerCount) {
        if (triggerCount == 0) return@LaunchedEffect

        if (reduceMotion) {
            scrimAlpha.snapTo(0f)
            scrimAlpha.animateTo(0.45f, tween(120, easing = FastOutSlowInEasing))
            onMidpointSwap()
            scrimAlpha.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
            onFinished()
            return@LaunchedEffect
        }

        if (isSplashEnter) {
            // Splash doors start closed with warm light spilling from center, then part gently
            doorOpenProgress.snapTo(0f)
            scrimAlpha.snapTo(0.28f)
            lightGlowAlpha.snapTo(0.95f)
            onMidpointSwap()
            delay(80L)
            launch {
                doorOpenProgress.animateTo(1f, tween(durationMillis = 780, easing = SlowEditorialEasing))
            }
            launch {
                scrimAlpha.animateTo(0f, tween(durationMillis = 720, easing = SlowEditorialEasing))
            }
            launch {
                lightGlowAlpha.animateTo(0f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
            }
            delay(800L)
            onFinished()
        } else {
            // Room switch: briefly darken current screen & bring doors shut smoothly, swap, then part
            doorOpenProgress.snapTo(1f)
            scrimAlpha.snapTo(0f)
            lightGlowAlpha.snapTo(0f)

            launch {
                scrimAlpha.animateTo(0.42f, tween(durationMillis = 150, easing = FastOutSlowInEasing))
            }
            doorOpenProgress.animateTo(0f, tween(durationMillis = 190, easing = FastOutSlowInEasing))
            lightGlowAlpha.snapTo(0.42f)
            onMidpointSwap()
            delay(40L)

            launch {
                doorOpenProgress.animateTo(1f, tween(durationMillis = 560, easing = SlowEditorialEasing))
            }
            launch {
                scrimAlpha.animateTo(0f, tween(durationMillis = 520, easing = SlowEditorialEasing))
            }
            launch {
                lightGlowAlpha.animateTo(0f, tween(durationMillis = 500, easing = FastOutSlowInEasing))
            }
            delay(580L)
            onFinished()
        }
    }

    val active = scrimAlpha.value > 0.005f || doorOpenProgress.value < 0.995f
    if (!active) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        // Subtle darkening scrim behind doors
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EditorialBg.copy(alpha = scrimAlpha.value))
        )

        if (!reduceMotion && doorOpenProgress.value < 0.999f) {
            val openFraction = doorOpenProgress.value

            // Left & Right wooden door panels
            Row(modifier = Modifier.fillMaxSize()) {
                // Left wooden door panel
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = -size.width * openFraction
                        }
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF100F0E),
                                    DoorPanelDark,
                                    Color(0xFF1C1A18)
                                )
                            )
                        )
                ) {
                    // Subtle vertical wood grain shadow strips
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(DoorPanelEdge)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .graphicsLayer { translationX = -32f }
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(WarmWhite.copy(alpha = 0.03f))
                    )
                }

                // Right wooden door panel
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = size.width * openFraction
                        }
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF1C1A18),
                                    DoorPanelDark,
                                    Color(0xFF100F0E)
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(DoorPanelEdge)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .graphicsLayer { translationX = 32f }
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(WarmWhite.copy(alpha = 0.03f))
                    )
                }
            }

            // Soft warm light spilling out from the center seam as doors part
            if (lightGlowAlpha.value > 0.01f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(if (isSplashEnter) 220.dp else 110.dp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            alpha = lightGlowAlpha.value * (if (isSplashEnter) 0.55f else 0.35f)
                            scaleX = 0.25f + openFraction * 2.2f
                        }
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    WarmDoorLight.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }
    }
}

/**
 * Gives each room its own subtle, unhurried entrance motion (700ms slow ease, scale 1.04 -> 1.0).
 * Falls back to a simple fade when Reduce Motion is active.
 */
@Composable
fun RoomEntranceContainer(
    tab: InnerRoomTab,
    enterKey: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val progress = remember(tab, enterKey) { Animatable(0f) }

    LaunchedEffect(tab, enterKey, reduceMotion) {
        progress.snapTo(0f)
        val duration = if (reduceMotion) 200 else 700
        progress.animateTo(1f, tween(durationMillis = duration, easing = SlowEditorialEasing))
    }

    val p = progress.value
    val inv = 1f - p

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .graphicsLayer {
                alpha = p
                if (!reduceMotion) {
                    when (tab) {
                        InnerRoomTab.TODAY -> {
                            // Slow cover scale 1.04 -> 1.0
                            val s = 1f + 0.04f * inv
                            scaleX = s
                            scaleY = s
                        }
                        InnerRoomTab.EXPLORE -> {
                            // Book covers tilt in slightly + subtle scale settle
                            val s = 1f + 0.04f * inv
                            scaleX = s
                            scaleY = s
                            rotationZ = -0.9f * inv
                        }
                        InnerRoomTab.JOURNAL -> {
                            // Paper page slide up smoothly
                            translationY = 26.dp.toPx() * inv
                        }
                        InnerRoomTab.SHARED -> {
                            // Slow zoom out for quiet circle of chairs photo
                            val s = 1f + 0.055f * inv
                            scaleX = s
                            scaleY = s
                        }
                        InnerRoomTab.MY_ROOM -> {
                            // Quiet calm settle for the study desk
                            val s = 1f + 0.03f * inv
                            scaleX = s
                            scaleY = s
                        }
                    }
                }
            }
    ) {
        content()

        // Today warm light fade in from top
        if (!reduceMotion && tab == InnerRoomTab.TODAY && inv > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = inv * 0.22f }
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                WarmDoorLight,
                                Color.Transparent,
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Staggered fade-up (60ms per index) for list rows, cards, serif titles, and final CTA pills.
 * Immediately renders static at full opacity when Reduce Motion is enabled.
 */
@Composable
fun StaggeredFadeUp(
    index: Int,
    modifier: Modifier = Modifier,
    baseDelayMs: Int = 40,
    stepDelayMs: Int = 60,
    offsetY: Dp = 12.dp,
    durationMs: Int = 520,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            progress.snapTo(1f)
        } else {
            val totalDelay = (baseDelayMs + index.coerceAtMost(8) * stepDelayMs).coerceAtLeast(0)
            if (totalDelay > 0) delay(totalDelay.toLong())
            progress.animateTo(1f, tween(durationMillis = durationMs, easing = SlowEditorialEasing))
        }
    }

    val p = progress.value
    Box(
        modifier = modifier.graphicsLayer {
            alpha = p
            if (!reduceMotion) {
                translationY = offsetY.toPx() * (1f - p)
            }
        }
    ) {
        content()
    }
}
