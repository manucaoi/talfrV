package com.example.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.model.Vec3
import com.example.model.VrControllerState
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LeftCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RightCoral
import com.example.ui.theme.SignalMint
import com.example.ui.theme.SoftIndigo
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class InteractiveCube(
    val id: Int,
    val position: Vec3,
    val size: Float,
    val color: Color,
    val grabbedByLeft: Boolean = false,
    val grabbedByRight: Boolean = false
)

data class LaserPulse(
    val origin: Vec3,
    val end: Vec3,
    val color: Color,
    val life: Float // 1f -> 0f
)

data class TargetRing(
    val id: Int,
    val position: Vec3,
    val radius: Float,
    val color: Color,
    val flash: Float = 0f
)

private data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

@Composable
fun VrViewportCanvas(
    controllerState: VrControllerState,
    gameTitle: String,
    engineBadge: String,
    cubes: List<InteractiveCube>,
    targets: List<TargetRing>,
    pulses: List<LaserPulse>,
    score: Int,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val fovRad = Math.toRadians(74.0).toFloat()
        val focal = (h * 0.5f) / tan(fovRad * 0.5f)

        val yawRad = Math.toRadians(controllerState.headYawDeg.toDouble()).toFloat()
        val pitchRad = Math.toRadians(controllerState.headPitchDeg.toDouble()).toFloat()
        val cosY = cos(-yawRad)
        val sinY = sin(-yawRad)
        val cosP = cos(-pitchRad)
        val sinP = sin(-pitchRad)

        val cam = controllerState.playerPos

        fun project(world: Vec3): ProjectedPoint? {
            val dx = world.x - cam.x
            val dy = world.y - cam.y
            val dz = world.z - cam.z

            // Rotate around Y (yaw)
            val rx = dx * cosY - dz * sinY
            val rz1 = dx * sinY + dz * cosY

            // Rotate around X (pitch)
            val ry = dy * cosP - rz1 * sinP
            val rz = dy * sinP + rz1 * cosP

            if (rz <= 0.12f) return null
            val scale = focal / rz
            return ProjectedPoint(
                x = cx + rx * scale,
                y = cy - ry * scale,
                depth = rz,
                scale = scale
            )
        }

        // Convert local hand offset (relative to camera view) to world coordinates
        fun localToWorld(local: Vec3): Vec3 {
            val yawCos = cos(yawRad)
            val yawSin = sin(yawRad)
            val worldX = cam.x + local.x * yawCos + local.z * yawSin
            val worldZ = cam.z - local.x * yawSin + local.z * yawCos
            val worldY = cam.y + local.y
            return Vec3(worldX, worldY, worldZ)
        }

        // 1. Atmospheric sky & horizon backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF060910),
                    Color(0xFF0C1526),
                    Color(0xFF10192B),
                    ObsidianBg
                )
            )
        )

        // Subtle horizon ambient glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    LeftCyan.copy(alpha = 0.08f),
                    RightCoral.copy(alpha = 0.04f),
                    Color.Transparent
                ),
                center = Offset(cx, cy * 0.92f),
                radius = w * 0.65f
            )
        )

        // 2. Perspective floor grid (Y = 0)
        val gridExtent = 10
        val gridStep = 1f
        for (i in -gridExtent..gridExtent) {
            val pos = i * gridStep
            val p1 = project(Vec3(pos, 0f, -gridExtent * gridStep))
            val p2 = project(Vec3(pos, 0f, gridExtent * gridStep))
            if (p1 != null && p2 != null) {
                val isAxis = i == 0
                drawLine(
                    color = if (isAxis) LeftCyan.copy(alpha = 0.36f) else HairlineBorder.copy(alpha = 0.42f),
                    start = Offset(p1.x, p1.y),
                    end = Offset(p2.x, p2.y),
                    strokeWidth = if (isAxis) 2f else 1.2f
                )
            }
            val h1 = project(Vec3(-gridExtent * gridStep, 0f, pos))
            val h2 = project(Vec3(gridExtent * gridStep, 0f, pos))
            if (h1 != null && h2 != null) {
                val isAxis = i == 0
                drawLine(
                    color = if (isAxis) RightCoral.copy(alpha = 0.32f) else HairlineBorder.copy(alpha = 0.38f),
                    start = Offset(h1.x, h1.y),
                    end = Offset(h2.x, h2.y),
                    strokeWidth = if (isAxis) 2f else 1.2f
                )
            }
        }

        // 3. Boundary holographic pillars
        val pillarCoords = listOf(
            Vec3(-4.5f, 0f, 5.5f) to LeftCyan,
            Vec3(4.5f, 0f, 5.5f) to RightCoral,
            Vec3(-4.5f, 0f, -4.5f) to SoftIndigo,
            Vec3(4.5f, 0f, -4.5f) to SignalMint
        )
        pillarCoords.forEach { (base, tint) ->
            val bottom = project(base)
            val top = project(Vec3(base.x, 3.6f, base.z))
            if (bottom != null && top != null) {
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(tint.copy(alpha = 0.45f), Color.Transparent)
                    ),
                    start = Offset(top.x, top.y),
                    end = Offset(bottom.x, bottom.y),
                    strokeWidth = 3f
                )
            }
        }

        // 4. Floating VR Menu Panel (toggled with Menu button)
        if (controllerState.menuPanelOpen) {
            drawFloatingVrPanel(
                gameTitle = gameTitle,
                engineBadge = engineBadge,
                score = score,
                textMeasurer = textMeasurer,
                project = ::project
            )
        }

        // 5. Floating target rings
        targets.forEach { target ->
            val center = project(target.position) ?: return@forEach
            val pxRadius = (target.radius * center.scale).coerceIn(8f, w * 0.35f)
            val glowAlpha = 0.35f + target.flash * 0.65f
            drawCircle(
                color = target.color.copy(alpha = glowAlpha),
                radius = pxRadius,
                center = Offset(center.x, center.y),
                style = Stroke(width = (3f + target.flash * 5f).coerceAtMost(10f))
            )
            drawCircle(
                color = target.color.copy(alpha = 0.14f + target.flash * 0.3f),
                radius = pxRadius * 0.62f,
                center = Offset(center.x, center.y)
            )
            drawCircle(
                color = if (target.flash > 0.2f) Color.White else target.color,
                radius = pxRadius * 0.14f,
                center = Offset(center.x, center.y)
            )
        }

        // 6. Interactive 3D wireframe cubes (sorted back to front)
        cubes.sortedByDescending {
            val d = Vec3(it.position.x - cam.x, it.position.y - cam.y, it.position.z - cam.z)
            d.x * d.x + d.y * d.y + d.z * d.z
        }.forEach { cube ->
            drawWireCube(
                center = cube.position,
                half = cube.size / 2f,
                color = cube.color,
                isGrabbed = cube.grabbedByLeft || cube.grabbedByRight,
                project = ::project
            )
        }

        // 7. Laser pulse beams fired by Trigger
        pulses.forEach { pulse ->
            val pStart = project(pulse.origin)
            val pEnd = project(pulse.end)
            if (pStart != null && pEnd != null) {
                drawLine(
                    color = pulse.color.copy(alpha = pulse.life * 0.9f),
                    start = Offset(pStart.x, pStart.y),
                    end = Offset(pEnd.x, pEnd.y),
                    strokeWidth = 6f * pulse.life + 1.5f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White.copy(alpha = pulse.life * 0.85f),
                    radius = 10f * pulse.life + 3f,
                    center = Offset(pEnd.x, pEnd.y)
                )
            }
        }

        // 8. Articulated Left & Right Virtual VR Arms + Touch Controllers + Laser Rays
        val leftWorld = localToWorld(controllerState.leftHandPos)
        val rightWorld = localToWorld(controllerState.rightHandPos)
        val leftShoulder = localToWorld(Vec3(-0.38f, -0.58f, 0.08f))
        val rightShoulder = localToWorld(Vec3(0.38f, -0.58f, 0.08f))

        val aimDir = Vec3(sin(yawRad) * cos(pitchRad), -sin(pitchRad), cos(yawRad) * cos(pitchRad))
        val leftAimEnd = Vec3(
            leftWorld.x + aimDir.x * 5.2f,
            leftWorld.y + aimDir.y * 5.2f,
            leftWorld.z + aimDir.z * 5.2f
        )
        val rightAimEnd = Vec3(
            rightWorld.x + aimDir.x * 5.2f,
            rightWorld.y + aimDir.y * 5.2f,
            rightWorld.z + aimDir.z * 5.2f
        )

        drawVirtualArmAndController(
            label = "L",
            shoulderWorld = leftShoulder,
            handWorld = leftWorld,
            rayEndWorld = leftAimEnd,
            color = LeftCyan,
            trigger = controllerState.leftTrigger,
            grip = controllerState.leftGrip,
            faceActive = controllerState.btnX || controllerState.btnY || controllerState.btnL3,
            textMeasurer = textMeasurer,
            project = ::project
        )

        drawVirtualArmAndController(
            label = "R",
            shoulderWorld = rightShoulder,
            handWorld = rightWorld,
            rayEndWorld = rightAimEnd,
            color = RightCoral,
            trigger = controllerState.rightTrigger,
            grip = controllerState.rightGrip,
            faceActive = controllerState.btnA || controllerState.btnB || controllerState.btnR3,
            textMeasurer = textMeasurer,
            project = ::project
        )

        // 9. Subtle flat-screen center crosshair reticle
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = 3.5f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = LeftCyan.copy(alpha = 0.16f),
            radius = 12f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2f)
        )
    }
}

private fun DrawScope.drawFloatingVrPanel(
    gameTitle: String,
    engineBadge: String,
    score: Int,
    textMeasurer: TextMeasurer,
    project: (Vec3) -> ProjectedPoint?
) {
    val tl = project(Vec3(-1.35f, 2.55f, 3.6f))
    val tr = project(Vec3(1.35f, 2.55f, 3.6f))
    val br = project(Vec3(1.35f, 1.48f, 3.6f))
    val bl = project(Vec3(-1.35f, 1.48f, 3.6f))
    if (tl == null || tr == null || br == null || bl == null) return

    val path = Path().apply {
        moveTo(tl.x, tl.y)
        lineTo(tr.x, tr.y)
        lineTo(br.x, br.y)
        lineTo(bl.x, bl.y)
        close()
    }
    drawPath(
        path = path,
        color = Color(0xFF0E1624).copy(alpha = 0.72f)
    )
    drawPath(
        path = path,
        brush = Brush.horizontalGradient(listOf(LeftCyan.copy(alpha = 0.75f), RightCoral.copy(alpha = 0.75f))),
        style = Stroke(width = 2f)
    )

    val panelWidth = abs(tr.x - tl.x)
    val panelHeight = abs(bl.y - tl.y)
    if (panelWidth > 90f && panelHeight > 45f) {
        val titleSize = (panelHeight * 0.19f).coerceIn(10f, 18f).sp
        val metaSize = (panelHeight * 0.12f).coerceIn(8f, 12f).sp
        val titleLayout = textMeasurer.measure(
            text = gameTitle.take(24),
            style = TextStyle(
                color = Color(0xFFF1F5F9),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = titleSize
            )
        )
        val metaLayout = textMeasurer.measure(
            text = "$engineBadge  •  ALVOS: $score",
            style = TextStyle(
                color = SignalMint,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Medium,
                fontSize = metaSize
            )
        )
        val centerX = (tl.x + tr.x) / 2f
        val centerY = (tl.y + bl.y) / 2f
        drawText(
            textLayoutResult = titleLayout,
            topLeft = Offset(centerX - titleLayout.size.width / 2f, centerY - titleLayout.size.height * 0.9f)
        )
        drawText(
            textLayoutResult = metaLayout,
            topLeft = Offset(centerX - metaLayout.size.width / 2f, centerY + metaLayout.size.height * 0.35f)
        )
    }
}

private fun DrawScope.drawWireCube(
    center: Vec3,
    half: Float,
    color: Color,
    isGrabbed: Boolean,
    project: (Vec3) -> ProjectedPoint?
) {
    val verts = listOf(
        Vec3(center.x - half, center.y - half, center.z - half),
        Vec3(center.x + half, center.y - half, center.z - half),
        Vec3(center.x + half, center.y + half, center.z - half),
        Vec3(center.x - half, center.y + half, center.z - half),
        Vec3(center.x - half, center.y - half, center.z + half),
        Vec3(center.x + half, center.y - half, center.z + half),
        Vec3(center.x + half, center.y + half, center.z + half),
        Vec3(center.x - half, center.y + half, center.z + half)
    )
    val projected = verts.map(project)
    if (projected.any { it == null }) return
    val p = projected.filterNotNull()

    // Soft translucent front/bounding fill
    val minX = p.minOf { it.x }
    val maxX = p.maxOf { it.x }
    val minY = p.minOf { it.y }
    val maxY = p.maxOf { it.y }
    drawRect(
        color = color.copy(alpha = if (isGrabbed) 0.34f else 0.14f),
        topLeft = Offset(minX, minY),
        size = Size(maxX - minX, maxY - minY)
    )

    val edges = listOf(
        0 to 1, 1 to 2, 2 to 3, 3 to 0,
        4 to 5, 5 to 6, 6 to 7, 7 to 4,
        0 to 4, 1 to 5, 2 to 6, 3 to 7
    )
    val edgeColor = if (isGrabbed) Color.White else color
    val strokeW = if (isGrabbed) 3.2f else 2.2f
    edges.forEach { (a, b) ->
        drawLine(
            color = edgeColor.copy(alpha = 0.88f),
            start = Offset(p[a].x, p[a].y),
            end = Offset(p[b].x, p[b].y),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawVirtualArmAndController(
    label: String,
    shoulderWorld: Vec3,
    handWorld: Vec3,
    rayEndWorld: Vec3,
    color: Color,
    trigger: Float,
    grip: Float,
    faceActive: Boolean,
    textMeasurer: TextMeasurer,
    project: (Vec3) -> ProjectedPoint?
) {
    val handPt = project(handWorld) ?: return
    val shoulderPt = project(Vec3(shoulderWorld.x, shoulderWorld.y, maxOf(shoulderWorld.z, 0.25f)))
    val rayEndPt = project(rayEndWorld)

    // Virtual laser pointer ray
    if (rayEndPt != null) {
        drawLine(
            brush = Brush.linearGradient(
                listOf(
                    color.copy(alpha = 0.55f + trigger * 0.45f),
                    color.copy(alpha = 0.04f)
                ),
                start = Offset(handPt.x, handPt.y),
                end = Offset(rayEndPt.x, rayEndPt.y)
            ),
            start = Offset(handPt.x, handPt.y),
            end = Offset(rayEndPt.x, rayEndPt.y),
            strokeWidth = 2f + trigger * 3f,
            cap = StrokeCap.Round
        )
    }

    // Virtual articulated forearm
    val armStart = if (shoulderPt != null) {
        Offset(shoulderPt.x, shoulderPt.y)
    } else {
        Offset(if (label == "L") size.width * 0.18f else size.width * 0.82f, size.height)
    }
    drawLine(
        color = color.copy(alpha = 0.28f),
        start = armStart,
        end = Offset(handPt.x, handPt.y),
        strokeWidth = 22f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color.copy(alpha = 0.65f),
        start = armStart,
        end = Offset(handPt.x, handPt.y),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )

    // Touch-style VR controller tracking ring
    val radius = (0.075f * handPt.scale).coerceIn(18f, 44f)
    if (grip > 0.1f || trigger > 0.1f || faceActive) {
        drawCircle(
            color = color.copy(alpha = 0.3f + maxOf(grip, trigger) * 0.35f),
            radius = radius * 1.48f,
            center = Offset(handPt.x, handPt.y)
        )
    }
    drawCircle(
        color = Color(0xFF0E1520).copy(alpha = 0.9f),
        radius = radius,
        center = Offset(handPt.x, handPt.y)
    )
    drawCircle(
        color = if (grip > 0.2f || trigger > 0.2f) Color.White else color,
        radius = radius,
        center = Offset(handPt.x, handPt.y),
        style = Stroke(width = if (grip > 0.2f) 4.5f else 3f)
    )

    val badge = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = color,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (radius * 0.6f).coerceIn(10f, 16f).sp
        )
    )
    drawText(
        textLayoutResult = badge,
        topLeft = Offset(handPt.x - badge.size.width / 2f, handPt.y - badge.size.height / 2f)
    )
}

fun distanceVec3(a: Vec3, b: Vec3): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    val dz = a.z - b.z
    return sqrt(dx * dx + dy * dy + dz * dz)
}
