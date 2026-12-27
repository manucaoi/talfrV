package com.example.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.hypot

/**
 * Multi-touch safe virtual joystick supporting both free-return (walking/look)
 * and spring-damped arm simulation.
 */
@Composable
fun VrAnalogJoystick(
    label: String,
    accentColor: Color,
    sizeDp: Dp,
    opacity: Float,
    sensitivity: Float,
    deadzone: Float,
    clickActive: Boolean = false,
    testTag: String,
    onMove: (x: Float, y: Float) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    var isPressed by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.alpha(opacity)
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .testTag(testTag)
                .semantics { contentDescription = "Joystick $label" }
                .pointerInput(sensitivity, deadzone) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        isPressed = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = (size.width / 2f) * 0.72f

                        fun emit(pos: Offset) {
                            val dx = pos.x - center.x
                            val dy = pos.y - center.y
                            val dist = hypot(dx, dy)
                            val clampedDist = dist.coerceAtMost(maxRadius)
                            val nx = if (dist > 0f) (dx / dist) * (clampedDist / maxRadius) else 0f
                            val ny = if (dist > 0f) (dy / dist) * (clampedDist / maxRadius) else 0f
                            knobX = nx
                            knobY = ny

                            val rawMag = hypot(nx, ny)
                            if (rawMag < deadzone) {
                                onMove(0f, 0f)
                            } else {
                                val scaledX = (nx * sensitivity).coerceIn(-1f, 1f)
                                val scaledY = (-ny * sensitivity).coerceIn(-1f, 1f) // Up = +1
                                onMove(scaledX, scaledY)
                            }
                        }

                        emit(down.position)

                        var tracking = true
                        while (tracking) {
                            val event = awaitPointerEvent()
                            val pointer = event.changes.firstOrNull { it.id == down.id }
                            if (pointer == null || !pointer.pressed) {
                                tracking = false
                            } else {
                                pointer.consume()
                                emit(pointer.position)
                            }
                        }

                        isPressed = false
                        knobX = 0f
                        knobY = 0f
                        onRelease()
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f - 4f
                val maxTravel = outerR * 0.62f

                // Outer translucent deck ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0E1624).copy(alpha = 0.76f),
                            Color(0xFF070B12).copy(alpha = 0.88f)
                        ),
                        center = center,
                        radius = outerR
                    ),
                    radius = outerR,
                    center = center
                )

                // Ring border glows when touched or thumbstick clicked
                drawCircle(
                    color = if (isPressed || clickActive) accentColor else accentColor.copy(alpha = 0.42f),
                    radius = outerR,
                    center = center,
                    style = Stroke(width = if (isPressed || clickActive) 4f else 2.4f)
                )

                // Subtle crosshair calibration guides
                drawLine(
                    color = accentColor.copy(alpha = 0.2f),
                    start = Offset(center.x - outerR * 0.72f, center.y),
                    end = Offset(center.x + outerR * 0.72f, center.y),
                    strokeWidth = 1.5f
                )
                drawLine(
                    color = accentColor.copy(alpha = 0.2f),
                    start = Offset(center.x, center.y - outerR * 0.72f),
                    end = Offset(center.x, center.y + outerR * 0.72f),
                    strokeWidth = 1.5f
                )

                // Inner thumbstick cap
                val knobCenter = Offset(
                    x = center.x + knobX * maxTravel,
                    y = center.y + knobY * maxTravel
                )
                val knobR = outerR * 0.36f
                if (isPressed || clickActive) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.26f),
                        radius = knobR * 1.38f,
                        center = knobCenter
                    )
                }
                drawCircle(
                    color = if (clickActive) accentColor else Color(0xFF1A2436),
                    radius = knobR,
                    center = knobCenter
                )
                drawCircle(
                    color = if (isPressed || clickActive) Color.White else accentColor,
                    radius = knobR,
                    center = knobCenter,
                    style = Stroke(width = 3f)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = accentColor.copy(alpha = 0.92f),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/**
 * Tactile hold-aware VR controller button (multi-touch safe, minimum 48dp touch target).
 */
@Composable
fun VrTactileButton(
    label: String,
    accentColor: Color,
    isActive: Boolean,
    opacity: Float,
    hapticsEnabled: Boolean,
    testTag: String,
    minWidth: Dp = 50.dp,
    minHeight: Dp = 48.dp,
    isRound: Boolean = true,
    onPressChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val shape = if (isRound) CircleShape else RoundedCornerShape(14.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .alpha(opacity)
            .width(minWidth)
            .height(minHeight)
            .clip(shape)
            .background(
                color = if (isActive) accentColor else Color(0xFF111826).copy(alpha = 0.82f)
            )
            .border(
                width = if (isActive) 2.dp else 1.2.dp,
                color = if (isActive) Color.White else accentColor.copy(alpha = 0.55f),
                shape = shape
            )
            .testTag(testTag)
            .semantics { contentDescription = "Botão VR $label" }
            .pointerInput(hapticsEnabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onPressChanged(true)
                    var tracking = true
                    while (tracking) {
                        val event = awaitPointerEvent()
                        val pointer = event.changes.firstOrNull { it.id == down.id }
                        if (pointer == null || !pointer.pressed) {
                            tracking = false
                        } else {
                            pointer.consume()
                        }
                    }
                    onPressChanged(false)
                }
            }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (label.length > 3) 9.sp else 11.sp
            ),
            color = if (isActive) Color(0xFF070B12) else Color(0xFFF1F5F9),
            maxLines = 1
        )
    }
}

/**
 * Vertical touch slider controlling Z-axis arm reach (0f near body -> 1f extended forward).
 */
@Composable
fun VrArmDepthSlider(
    label: String,
    depth: Float,
    accentColor: Color,
    opacity: Float,
    testTag: String,
    onDepthChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.alpha(opacity)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = accentColor,
            modifier = Modifier.padding(bottom = 3.dp)
        )
        Box(
            modifier = Modifier
                .width(48.dp) // Meets 48dp touch width
                .height(108.dp)
                .testTag(testTag)
                .semantics { contentDescription = "Alcance $label" }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        fun update(y: Float) {
                            val clamped = (1f - (y / size.height.toFloat())).coerceIn(0f, 1f)
                            onDepthChange(clamped)
                        }
                        update(down.position.y)
                        var tracking = true
                        while (tracking) {
                            val event = awaitPointerEvent()
                            val p = event.changes.firstOrNull { it.id == down.id }
                            if (p == null || !p.pressed) {
                                tracking = false
                            } else {
                                p.consume()
                                update(p.position.y)
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .width(18.dp)
                    .fillMaxHeight()
            ) {
                val trackX = size.width / 2f
                val topY = 8f
                val bottomY = size.height - 8f
                val activeY = bottomY - (bottomY - topY) * depth

                drawLine(
                    color = Color(0xFF1A2436).copy(alpha = 0.9f),
                    start = Offset(trackX, topY),
                    end = Offset(trackX, bottomY),
                    strokeWidth = 10f
                )
                drawLine(
                    color = accentColor,
                    start = Offset(trackX, activeY),
                    end = Offset(trackX, bottomY),
                    strokeWidth = 10f
                )
                drawCircle(
                    color = Color.White,
                    radius = 9f,
                    center = Offset(trackX, activeY)
                )
                drawCircle(
                    color = accentColor,
                    radius = 9f,
                    center = Offset(trackX, activeY),
                    style = Stroke(width = 2.5f)
                )
            }
        }
    }
}
