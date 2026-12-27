package com.example.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.PlayerSession
import com.example.R
import com.example.data.EmulatorSettingsEntity
import com.example.engine.GyroTracker
import com.example.model.ControlLayoutMode
import com.example.model.FormatUtils
import com.example.model.Vec3
import com.example.model.VrControllerState
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LeftCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RightCoral
import com.example.ui.theme.SignalMint
import com.example.ui.theme.SoftIndigo
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun PlayerScreen(
    session: PlayerSession,
    initialMode: ControlLayoutMode,
    settings: EmulatorSettingsEntity,
    udpPacketsCount: Long,
    onModeChanged: (ControlLayoutMode) -> Unit,
    onUpdateSettings: ((EmulatorSettingsEntity) -> EmulatorSettingsEntity) -> Unit,
    onSendUdp: (VrControllerState, ControlLayoutMode, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var activeMode by remember { mutableStateOf(initialMode) }
    var gyroEnabled by remember { mutableStateOf(settings.gyroEnabled) }
    var showHudDrawer by remember { mutableStateOf(false) }
    var showTelemetry by remember { mutableStateOf(true) }

    var controllerState by remember { mutableStateOf(VrControllerState()) }
    var verticalVelocity by remember { mutableFloatStateOf(0f) }
    var isGrounded by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }

    var cubes by remember {
        mutableStateOf(
            listOf(
                InteractiveCube(1, Vec3(-0.75f, 1.35f, 1.85f), 0.34f, LeftCyan),
                InteractiveCube(2, Vec3(0.75f, 1.35f, 1.85f), 0.34f, RightCoral),
                InteractiveCube(3, Vec3(-0.28f, 1.05f, 2.35f), 0.30f, SignalMint),
                InteractiveCube(4, Vec3(0.32f, 1.72f, 2.45f), 0.28f, SoftIndigo)
            )
        )
    }

    var targets by remember {
        mutableStateOf(
            listOf(
                TargetRing(1, Vec3(-1.8f, 1.95f, 4.4f), 0.48f, LeftCyan),
                TargetRing(2, Vec3(0f, 2.95f, 4.9f), 0.56f, SignalMint),
                TargetRing(3, Vec3(1.8f, 1.95f, 4.4f), 0.48f, RightCoral)
            )
        )
    }

    var pulses by remember { mutableStateOf<List<LaserPulse>>(emptyList()) }
    var lastGyroYaw by remember { mutableFloatStateOf(0f) }
    var lastGyroPitch by remember { mutableFloatStateOf(0f) }
    var lastGyroRoll by remember { mutableFloatStateOf(0f) }
    var baseYawOffset by remember { mutableFloatStateOf(0f) }
    var basePitchOffset by remember { mutableFloatStateOf(0f) }

    val gyroTracker = remember {
        GyroTracker(context) { delta ->
            lastGyroYaw = delta.yawDeg
            lastGyroPitch = delta.pitchDeg
            lastGyroRoll = delta.rollDeg
        }
    }

    DisposableEffect(gyroEnabled) {
        if (gyroEnabled && gyroTracker.isAvailable) {
            gyroTracker.start()
        } else {
            gyroTracker.stop()
        }
        onDispose { gyroTracker.stop() }
    }

    fun recenterPose() {
        gyroTracker.recenter()
        baseYawOffset = 0f
        basePitchOffset = 0f
        lastGyroYaw = 0f
        lastGyroPitch = 0f
        lastGyroRoll = 0f
        controllerState = controllerState.copy(
            playerPos = Vec3(0f, if (controllerState.isCrouching) 1.05f else 1.55f, 0f),
            headYawDeg = 0f,
            headPitchDeg = 0f,
            headRollDeg = 0f,
            leftHandPos = Vec3(-0.32f, -0.15f, 0.55f),
            rightHandPos = Vec3(0.32f, -0.15f, 0.55f),
            leftArmDepth = 0.45f,
            rightArmDepth = 0.45f
        )
        verticalVelocity = 0f
        isGrounded = true
    }

    fun localToWorld(state: VrControllerState, local: Vec3): Vec3 {
        val yawRad = Math.toRadians(state.headYawDeg.toDouble()).toFloat()
        val cy = cos(yawRad)
        val sy = sin(yawRad)
        return Vec3(
            x = state.playerPos.x + local.x * cy + local.z * sy,
            y = state.playerPos.y + local.y,
            z = state.playerPos.z - local.x * sy + local.z * cy
        )
    }

    fun fireTriggerPulse(isLeft: Boolean) {
        val st = controllerState
        val localHand = if (isLeft) st.leftHandPos else st.rightHandPos
        val origin = localToWorld(st, localHand)
        val yawRad = Math.toRadians(st.headYawDeg.toDouble()).toFloat()
        val pitchRad = Math.toRadians(st.headPitchDeg.toDouble()).toFloat()
        val dir = Vec3(sin(yawRad) * cos(pitchRad), -sin(pitchRad), cos(yawRad) * cos(pitchRad))
        val end = Vec3(origin.x + dir.x * 6.5f, origin.y + dir.y * 6.5f, origin.z + dir.z * 6.5f)
        val color = if (isLeft) LeftCyan else RightCoral

        pulses = (pulses + LaserPulse(origin, end, color, 1f)).takeLast(12)

        // Ray-sphere proximity hit detection against floating target rings
        targets = targets.map { ring ->
            val ox = ring.position.x - origin.x
            val oy = ring.position.y - origin.y
            val oz = ring.position.z - origin.z
            val proj = ox * dir.x + oy * dir.y + oz * dir.z
            if (proj > 0f) {
                val cx = origin.x + dir.x * proj - ring.position.x
                val cy = origin.y + dir.y * proj - ring.position.y
                val cz = origin.z + dir.z * proj - ring.position.z
                val dist = sqrt(cx * cx + cy * cy + cz * cz)
                if (dist <= ring.radius * 1.15f) {
                    score += 10
                    ring.copy(flash = 1f)
                } else ring
            } else ring
        }
    }

    fun handleButton(event: VrButtonEvent, pressed: Boolean) {
        val prev = controllerState
        controllerState = when (event) {
            VrButtonEvent.TRIGGER_L -> {
                if (pressed && prev.leftTrigger < 0.2f) fireTriggerPulse(isLeft = true)
                prev.copy(leftTrigger = if (pressed) 1f else 0f)
            }
            VrButtonEvent.TRIGGER_R -> {
                if (pressed && prev.rightTrigger < 0.2f) fireTriggerPulse(isLeft = false)
                prev.copy(rightTrigger = if (pressed) 1f else 0f)
            }
            VrButtonEvent.GRIP_L -> prev.copy(leftGrip = if (pressed) 1f else 0f)
            VrButtonEvent.GRIP_R -> prev.copy(rightGrip = if (pressed) 1f else 0f)
            VrButtonEvent.BTN_X -> prev.copy(btnX = pressed)
            VrButtonEvent.BTN_Y -> prev.copy(btnY = pressed)
            VrButtonEvent.BTN_A -> prev.copy(btnA = pressed)
            VrButtonEvent.BTN_B -> prev.copy(btnB = pressed)
            VrButtonEvent.BTN_L3 -> prev.copy(btnL3 = pressed)
            VrButtonEvent.BTN_R3 -> prev.copy(btnR3 = pressed)
            VrButtonEvent.BTN_MENU -> {
                if (pressed) prev.copy(btnMenu = true, menuPanelOpen = !prev.menuPanelOpen)
                else prev.copy(btnMenu = false)
            }
            VrButtonEvent.BTN_SYSTEM -> {
                if (pressed) recenterPose()
                prev.copy(btnSystem = pressed)
            }
        }
    }

    // 60fps real-time simulation loop (arm kinematics, locomotion physics, grab cubes, pulses)
    LaunchedEffect(activeMode, gyroEnabled, settings.armReachMeters, settings.joystickSensitivity) {
        var lastFrameNs = 0L
        var udpTimer = 0f

        while (true) {
            withFrameNanos { frameNs ->
                if (lastFrameNs == 0L) {
                    lastFrameNs = frameNs
                    return@withFrameNanos
                }
                val dt = ((frameNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastFrameNs = frameNs

                val s = controllerState
                val targetHeight = if (s.isCrouching) 1.05f else 1.55f

                // Jump / gravity physics
                var newY = s.playerPos.y
                if (!isGrounded || newY > targetHeight) {
                    verticalVelocity -= 9.2f * dt
                    newY += verticalVelocity * dt
                    if (newY <= targetHeight) {
                        newY = targetHeight
                        verticalVelocity = 0f
                        isGrounded = true
                    }
                } else {
                    newY += (targetHeight - newY) * (dt * 10f).coerceAtMost(1f)
                }

                // Head rotation (Gyro + manual look offset)
                val yaw: Float
                val pitch: Float
                var nextPosX = s.playerPos.x
                var nextPosZ = s.playerPos.z

                if (activeMode == ControlLayoutMode.LOCOMOTION) {
                    baseYawOffset += s.rightStickX * 105f * dt
                    basePitchOffset = (basePitchOffset + s.rightStickY * 72f * dt).coerceIn(-68f, 68f)
                    yaw = baseYawOffset + (if (gyroEnabled) lastGyroYaw else 0f)
                    pitch = (basePitchOffset + (if (gyroEnabled) lastGyroPitch else 0f)).coerceIn(-75f, 75f)

                    // Smooth 360° walking locomotion
                    val speed = if (s.btnL3) 4.4f else 2.5f
                    val yawRad = Math.toRadians(yaw.toDouble()).toFloat()
                    val forwardX = sin(yawRad)
                    val forwardZ = cos(yawRad)
                    val rightX = cos(yawRad)
                    val rightZ = -sin(yawRad)
                    nextPosX = (nextPosX + (forwardX * s.leftStickY + rightX * s.leftStickX) * speed * dt)
                        .coerceIn(-8.5f, 8.5f)
                    nextPosZ = (nextPosZ + (forwardZ * s.leftStickY + rightZ * s.leftStickX) * speed * dt)
                        .coerceIn(-8.5f, 8.5f)
                } else {
                    yaw = baseYawOffset + (if (gyroEnabled) lastGyroYaw else 0f)
                    pitch = (basePitchOffset + (if (gyroEnabled) lastGyroPitch else 0f)).coerceIn(-75f, 75f)
                }

                // Dual Arms 6DoF pose mapping
                val reach = settings.armReachMeters.coerceIn(0.45f, 1.35f)
                val targetLeftLocal = if (activeMode == ControlLayoutMode.DUAL_ARMS) {
                    Vec3(
                        x = (-0.28f + s.leftStickX * reach * 0.78f).coerceIn(-1.15f, 0.4f),
                        y = (-0.12f + s.leftStickY * reach * 0.72f).coerceIn(-0.85f, 0.85f),
                        z = 0.35f + s.leftArmDepth * (reach + 0.55f)
                    )
                } else {
                    // Subtle walking bob on resting hands in locomotion mode
                    val bob = sin(frameNs / 140_000_000.0).toFloat() * 0.025f *
                        (kotlin.math.abs(s.leftStickX) + kotlin.math.abs(s.leftStickY))
                    Vec3(-0.30f, -0.22f + bob, 0.56f)
                }

                val targetRightLocal = if (activeMode == ControlLayoutMode.DUAL_ARMS) {
                    Vec3(
                        x = (0.28f + s.rightStickX * reach * 0.78f).coerceIn(-0.4f, 1.15f),
                        y = (-0.12f + s.rightStickY * reach * 0.72f).coerceIn(-0.85f, 0.85f),
                        z = 0.35f + s.rightArmDepth * (reach + 0.55f)
                    )
                } else {
                    val bob = sin(frameNs / 140_000_000.0).toFloat() * 0.025f *
                        (kotlin.math.abs(s.leftStickX) + kotlin.math.abs(s.leftStickY))
                    Vec3(0.30f, -0.22f - bob, 0.56f)
                }

                val lerp = (dt * 12f).coerceAtMost(1f)
                val newLeftHand = Vec3(
                    s.leftHandPos.x + (targetLeftLocal.x - s.leftHandPos.x) * lerp,
                    s.leftHandPos.y + (targetLeftLocal.y - s.leftHandPos.y) * lerp,
                    s.leftHandPos.z + (targetLeftLocal.z - s.leftHandPos.z) * lerp
                )
                val newRightHand = Vec3(
                    s.rightHandPos.x + (targetRightLocal.x - s.rightHandPos.x) * lerp,
                    s.rightHandPos.y + (targetRightLocal.y - s.rightHandPos.y) * lerp,
                    s.rightHandPos.z + (targetRightLocal.z - s.rightHandPos.z) * lerp
                )

                val nextState = s.copy(
                    playerPos = Vec3(nextPosX, newY, nextPosZ),
                    headYawDeg = yaw,
                    headPitchDeg = pitch,
                    headRollDeg = if (gyroEnabled) lastGyroRoll else 0f,
                    leftHandPos = newLeftHand,
                    rightHandPos = newRightHand
                )
                controllerState = nextState

                // Update grabbable cubes with Grip buttons
                val leftWorld = localToWorld(nextState, newLeftHand)
                val rightWorld = localToWorld(nextState, newRightHand)
                cubes = cubes.map { cube ->
                    val holdLeft = nextState.leftGrip > 0.2f &&
                        (cube.grabbedByLeft || distanceVec3(leftWorld, cube.position) < 0.72f)
                    val holdRight = nextState.rightGrip > 0.2f &&
                        (cube.grabbedByRight || distanceVec3(rightWorld, cube.position) < 0.72f)
                    when {
                        holdLeft -> cube.copy(position = leftWorld, grabbedByLeft = true, grabbedByRight = false)
                        holdRight -> cube.copy(position = rightWorld, grabbedByLeft = false, grabbedByRight = true)
                        else -> cube.copy(grabbedByLeft = false, grabbedByRight = false)
                    }
                }

                // Fade laser pulses & target flashes
                if (pulses.isNotEmpty()) {
                    pulses = pulses.mapNotNull { p ->
                        val nl = p.life - dt * 3.8f
                        if (nl > 0f) p.copy(life = nl) else null
                    }
                }
                targets = targets.map { t ->
                    if (t.flash > 0f) t.copy(flash = (t.flash - dt * 2.5f).coerceAtLeast(0f)) else t
                }

                // Broadcast UDP packet at ~20Hz when bridge is enabled
                udpTimer += dt
                if (settings.udpEnabled && udpTimer >= 0.05f) {
                    udpTimer = 0f
                    onSendUdp(nextState, activeMode, session.packageName)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Full-bleed 3D flat-screen viewport
        VrViewportCanvas(
            controllerState = controllerState,
            gameTitle = session.title,
            engineBadge = session.engineBadge,
            cubes = cubes,
            targets = targets,
            pulses = pulses,
            score = score
        )

        // Safe-area HUD + Dual-mode Controller Overlays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top Translucent Control Deck Bar
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Surface(
                    color = Color(0xFF0E1522).copy(alpha = 0.80f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, HairlineBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("player_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.player_back),
                                tint = Color(0xFFF1F5F9)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFF1F5F9),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (session.isSandbox) "Sandbox 6DoF" else session.engineBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LeftCyan,
                                    maxLines = 1
                                )
                                if (settings.udpEnabled) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WifiTethering,
                                            contentDescription = null,
                                            tint = SignalMint,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "UDP $udpPacketsCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SignalMint
                                        )
                                    }
                                }
                            }
                        }

                        // Instant Layout Mode Switcher Pill (Braços <-> Andar)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF172133))
                                .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
                        ) {
                            val isArms = activeMode == ControlLayoutMode.DUAL_ARMS
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isArms) LeftCyan else Color.Transparent)
                                    .clickable {
                                        activeMode = ControlLayoutMode.DUAL_ARMS
                                        onModeChanged(ControlLayoutMode.DUAL_ARMS)
                                    }
                                    .testTag("switch_mode_arms")
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PanTool,
                                        contentDescription = null,
                                        tint = if (isArms) ObsidianBg else Color(0xFF94A3B8),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.player_mode_arms_short),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isArms) ObsidianBg else Color(0xFF94A3B8)
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (!isArms) RightCoral else Color.Transparent)
                                    .clickable {
                                        activeMode = ControlLayoutMode.LOCOMOTION
                                        onModeChanged(ControlLayoutMode.LOCOMOTION)
                                    }
                                    .testTag("switch_mode_walk")
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsWalk,
                                        contentDescription = null,
                                        tint = if (!isArms) ObsidianBg else Color(0xFF94A3B8),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.player_mode_walk_short),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (!isArms) ObsidianBg else Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }

                        // Gyro toggle button
                        IconButton(
                            onClick = { gyroEnabled = !gyroEnabled },
                            modifier = Modifier.testTag("player_gyro_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ScreenRotation,
                                contentDescription = stringResource(R.string.player_gyro),
                                tint = if (gyroEnabled) SignalMint else Color(0xFF64748B)
                            )
                        }

                        // Recenter button
                        IconButton(
                            onClick = { recenterPose() },
                            modifier = Modifier.testTag("player_recenter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusStrong,
                                contentDescription = stringResource(R.string.cd_recenter),
                                tint = LeftCyan
                            )
                        }

                        // HUD quick settings button
                        IconButton(
                            onClick = { showHudDrawer = !showHudDrawer },
                            modifier = Modifier.testTag("player_hud_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.player_hud_toggle),
                                tint = if (showHudDrawer) RightCoral else Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                // Compact Live Telemetry Strip
                if (showTelemetry) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Surface(
                            color = Color(0xFF0A101B).copy(alpha = 0.66f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "L(${FormatUtils.formatFloat(controllerState.leftHandPos.x)}, " +
                                    "${FormatUtils.formatFloat(controllerState.leftHandPos.y)}, " +
                                    "${FormatUtils.formatFloat(controllerState.leftHandPos.z)})  •  " +
                                    "R(${FormatUtils.formatFloat(controllerState.rightHandPos.x)}, " +
                                    "${FormatUtils.formatFloat(controllerState.rightHandPos.y)}, " +
                                    "${FormatUtils.formatFloat(controllerState.rightHandPos.z)})  •  " +
                                    "ALVOS: $score",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 9.sp
                                ),
                                color = Color(0xFFCBD5E1),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Quick HUD tuning drawer (opacity & scale right in gameplay)
                AnimatedVisibility(
                    visible = showHudDrawer,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = Color(0xFF0F1724).copy(alpha = 0.92f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            if (!session.isSandbox) {
                                Text(
                                    text = stringResource(R.string.player_apk_notice),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SignalMint,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Opacidade: ${(settings.controlOpacity * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LeftCyan
                                    )
                                    Slider(
                                        value = settings.controlOpacity,
                                        onValueChange = { v -> onUpdateSettings { it.copy(controlOpacity = v) } },
                                        valueRange = 0.35f..1.0f,
                                        colors = SliderDefaults.colors(thumbColor = LeftCyan, activeTrackColor = LeftCyan)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Escala: ${(settings.buttonScale * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RightCoral
                                    )
                                    Slider(
                                        value = settings.buttonScale,
                                        onValueChange = { v -> onUpdateSettings { it.copy(buttonScale = v) } },
                                        valueRange = 0.85f..1.25f,
                                        colors = SliderDefaults.colors(thumbColor = RightCoral, activeTrackColor = RightCoral)
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (showTelemetry) LeftCyan.copy(alpha = 0.22f) else Color(0xFF1A2436))
                                        .clickable { showTelemetry = !showTelemetry }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = if (showTelemetry) "Telemetria: ON" else "Telemetria: OFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (showTelemetry) LeftCyan else Color(0xFF94A3B8)
                                    )
                                }
                                if (gyroEnabled && !gyroTracker.isAvailable) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Giroscópio indisponível neste dispositivo",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RightCoral,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dual-Mode VR Controller Overlay at the bottom
            if (activeMode == ControlLayoutMode.DUAL_ARMS) {
                DualArmsControllerOverlay(
                    state = controllerState,
                    settings = settings,
                    onLeftStick = { x, y ->
                        controllerState = controllerState.copy(leftStickX = x, leftStickY = y)
                    },
                    onRightStick = { x, y ->
                        controllerState = controllerState.copy(rightStickX = x, rightStickY = y)
                    },
                    onLeftDepth = { d ->
                        controllerState = controllerState.copy(leftArmDepth = d)
                    },
                    onRightDepth = { d ->
                        controllerState = controllerState.copy(rightArmDepth = d)
                    },
                    onButton = ::handleButton
                )
            } else {
                LocomotionControllerOverlay(
                    state = controllerState,
                    settings = settings,
                    onWalkStick = { x, y ->
                        controllerState = controllerState.copy(leftStickX = x, leftStickY = y)
                    },
                    onLookStick = { x, y ->
                        controllerState = controllerState.copy(rightStickX = x, rightStickY = y)
                    },
                    onSnapTurn = { deltaDeg ->
                        baseYawOffset += deltaDeg.toFloat()
                    },
                    onJump = {
                        if (isGrounded) {
                            verticalVelocity = 4.6f
                            isGrounded = false
                        }
                    },
                    onToggleCrouch = {
                        controllerState = controllerState.copy(isCrouching = !controllerState.isCrouching)
                    },
                    onButton = ::handleButton
                )
            }
        }
    }
}
