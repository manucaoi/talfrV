package com.example.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EmulatorSettingsEntity
import com.example.model.VrControllerState
import com.example.ui.theme.LeftCyan
import com.example.ui.theme.RightCoral
import com.example.ui.theme.SignalMint
import com.example.ui.theme.SoftIndigo

/**
 * Layout 1: MODO BRAÇOS (Dual 6DoF Arm Simulation)
 * Two virtual joysticks simulate real-life left & right arm movement in X/Y space,
 * paired with vertical Z-depth sliders and every standard VR controller button.
 * Adapts cleanly between narrow portrait (2x2 button grids) and wide landscape decks.
 */
@Composable
fun DualArmsControllerOverlay(
    state: VrControllerState,
    settings: EmulatorSettingsEntity,
    onLeftStick: (Float, Float) -> Unit,
    onRightStick: (Float, Float) -> Unit,
    onLeftDepth: (Float) -> Unit,
    onRightDepth: (Float) -> Unit,
    onButton: (VrButtonEvent, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        val isWide = maxWidth >= 560.dp
        val scale = settings.buttonScale.coerceIn(0.85f, if (isWide) 1.25f else 1.05f)
        val stickSize = ((if (isWide) 118f else 98f) * scale).dp
        val btnSize = 48.dp
        val wideBtn = (if (isWide) 64f else 58f).dp
        val opacity = settings.controlOpacity.coerceIn(0.35f, 1.0f)
        val haptics = settings.hapticsEnabled

        // LEFT ARM CLUSTER
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VrTactileButton(
                    label = stringResource(R.string.player_btn_trigger) + " L",
                    accentColor = LeftCyan,
                    isActive = state.leftTrigger > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "btn_trigger_left",
                    onPressChanged = { onButton(VrButtonEvent.TRIGGER_L, it) }
                )
                VrTactileButton(
                    label = stringResource(R.string.player_btn_grip) + " L",
                    accentColor = LeftCyan,
                    isActive = state.leftGrip > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "btn_grip_left",
                    onPressChanged = { onButton(VrButtonEvent.GRIP_L, it) }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (isWide) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LeftFaceButtons(state, opacity, haptics, btnSize, onButton)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton("X", LeftCyan, state.btnX, opacity, haptics, "btn_x", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_X, it) })
                        VrTactileButton("Y", LeftCyan, state.btnY, opacity, haptics, "btn_y", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_Y, it) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton("L3", SoftIndigo, state.btnL3, opacity, haptics, "btn_l3", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_L3, it) })
                        VrTactileButton(stringResource(R.string.player_btn_menu), SignalMint, state.btnMenu, opacity, haptics, "btn_menu", 52.dp, 48.dp, false, { onButton(VrButtonEvent.BTN_MENU, it) })
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                VrAnalogJoystick(
                    label = stringResource(R.string.player_stick_arm_l),
                    accentColor = LeftCyan,
                    sizeDp = stickSize,
                    opacity = opacity,
                    sensitivity = settings.joystickSensitivity,
                    deadzone = settings.deadzone,
                    clickActive = state.btnL3,
                    testTag = "joystick_arm_left",
                    onMove = onLeftStick,
                    onRelease = { onLeftStick(0f, 0f) }
                )
                VrArmDepthSlider(
                    label = stringResource(R.string.player_btn_depth_l),
                    depth = state.leftArmDepth,
                    accentColor = LeftCyan,
                    opacity = opacity,
                    testTag = "slider_depth_left",
                    onDepthChange = onLeftDepth
                )
            }
        }

        // RIGHT ARM CLUSTER
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VrTactileButton(
                    label = stringResource(R.string.player_btn_grip) + " R",
                    accentColor = RightCoral,
                    isActive = state.rightGrip > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "btn_grip_right",
                    onPressChanged = { onButton(VrButtonEvent.GRIP_R, it) }
                )
                VrTactileButton(
                    label = stringResource(R.string.player_btn_trigger) + " R",
                    accentColor = RightCoral,
                    isActive = state.rightTrigger > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "btn_trigger_right",
                    onPressChanged = { onButton(VrButtonEvent.TRIGGER_R, it) }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (isWide) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RightFaceButtons(state, opacity, haptics, btnSize, onButton)
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton("A", RightCoral, state.btnA, opacity, haptics, "btn_a", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_A, it) })
                        VrTactileButton("B", RightCoral, state.btnB, opacity, haptics, "btn_b", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_B, it) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton(stringResource(R.string.player_btn_system), SignalMint, state.btnSystem, opacity, haptics, "btn_system", 52.dp, 48.dp, false, { onButton(VrButtonEvent.BTN_SYSTEM, it) })
                        VrTactileButton("R3", SoftIndigo, state.btnR3, opacity, haptics, "btn_r3", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_R3, it) })
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                VrArmDepthSlider(
                    label = stringResource(R.string.player_btn_depth_r),
                    depth = state.rightArmDepth,
                    accentColor = RightCoral,
                    opacity = opacity,
                    testTag = "slider_depth_right",
                    onDepthChange = onRightDepth
                )
                VrAnalogJoystick(
                    label = stringResource(R.string.player_stick_arm_r),
                    accentColor = RightCoral,
                    sizeDp = stickSize,
                    opacity = opacity,
                    sensitivity = settings.joystickSensitivity,
                    deadzone = settings.deadzone,
                    clickActive = state.btnR3,
                    testTag = "joystick_arm_right",
                    onMove = onRightStick,
                    onRelease = { onRightStick(0f, 0f) }
                )
            }
        }
    }
}

/**
 * Layout 2: MODO LOCOMOÇÃO (Walk Joystick + Look/Snap Turn)
 * Main left joystick walks smoothly 360°, right joystick looks/aims, paired with
 * Snap Turn (< / >), Jump, Crouch, and EVERY standard VR controller button.
 */
@Composable
fun LocomotionControllerOverlay(
    state: VrControllerState,
    settings: EmulatorSettingsEntity,
    onWalkStick: (Float, Float) -> Unit,
    onLookStick: (Float, Float) -> Unit,
    onSnapTurn: (Int) -> Unit,
    onJump: () -> Unit,
    onToggleCrouch: () -> Unit,
    onButton: (VrButtonEvent, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        val isWide = maxWidth >= 560.dp
        val scale = settings.buttonScale.coerceIn(0.85f, if (isWide) 1.25f else 1.05f)
        val stickSize = ((if (isWide) 116f else 98f) * scale).dp
        val btnSize = 48.dp
        val wideBtn = (if (isWide) 64f else 58f).dp
        val opacity = settings.controlOpacity.coerceIn(0.35f, 1.0f)
        val haptics = settings.hapticsEnabled

        // LEFT WALK CLUSTER
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VrTactileButton(
                    label = stringResource(R.string.player_btn_trigger) + " L",
                    accentColor = LeftCyan,
                    isActive = state.leftTrigger > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "walk_btn_trigger_left",
                    onPressChanged = { onButton(VrButtonEvent.TRIGGER_L, it) }
                )
                VrTactileButton(
                    label = stringResource(R.string.player_btn_grip) + " L",
                    accentColor = LeftCyan,
                    isActive = state.leftGrip > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "walk_btn_grip_left",
                    onPressChanged = { onButton(VrButtonEvent.GRIP_L, it) }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (isWide) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LeftFaceButtons(state, opacity, haptics, btnSize, onButton, prefix = "walk_")
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton("X", LeftCyan, state.btnX, opacity, haptics, "walk_btn_x", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_X, it) })
                        VrTactileButton("Y", LeftCyan, state.btnY, opacity, haptics, "walk_btn_y", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_Y, it) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton("L3", SoftIndigo, state.btnL3, opacity, haptics, "walk_btn_l3", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_L3, it) })
                        VrTactileButton(stringResource(R.string.player_btn_menu), SignalMint, state.btnMenu, opacity, haptics, "walk_btn_menu", 52.dp, 48.dp, false, { onButton(VrButtonEvent.BTN_MENU, it) })
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VrAnalogJoystick(
                    label = stringResource(R.string.player_stick_walk),
                    accentColor = LeftCyan,
                    sizeDp = stickSize,
                    opacity = opacity,
                    sensitivity = settings.joystickSensitivity,
                    deadzone = settings.deadzone,
                    clickActive = state.btnL3,
                    testTag = "joystick_walk",
                    onMove = onWalkStick,
                    onRelease = { onWalkStick(0f, 0f) }
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VrTactileButton(
                        label = stringResource(R.string.player_btn_jump),
                        accentColor = SignalMint,
                        isActive = false,
                        opacity = opacity,
                        hapticsEnabled = haptics,
                        minWidth = 54.dp,
                        minHeight = 48.dp,
                        isRound = false,
                        testTag = "walk_btn_jump",
                        onPressChanged = { if (it) onJump() }
                    )
                    VrTactileButton(
                        label = stringResource(R.string.player_btn_crouch),
                        accentColor = SoftIndigo,
                        isActive = state.isCrouching,
                        opacity = opacity,
                        hapticsEnabled = haptics,
                        minWidth = 54.dp,
                        minHeight = 48.dp,
                        isRound = false,
                        testTag = "walk_btn_crouch",
                        onPressChanged = { if (it) onToggleCrouch() }
                    )
                }
            }
        }

        // RIGHT LOOK + ACTION CLUSTER
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VrTactileButton(
                    label = stringResource(R.string.player_btn_grip) + " R",
                    accentColor = RightCoral,
                    isActive = state.rightGrip > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "walk_btn_grip_right",
                    onPressChanged = { onButton(VrButtonEvent.GRIP_R, it) }
                )
                VrTactileButton(
                    label = stringResource(R.string.player_btn_trigger) + " R",
                    accentColor = RightCoral,
                    isActive = state.rightTrigger > 0.2f,
                    opacity = opacity,
                    hapticsEnabled = haptics,
                    minWidth = wideBtn,
                    minHeight = 48.dp,
                    isRound = false,
                    testTag = "walk_btn_trigger_right",
                    onPressChanged = { onButton(VrButtonEvent.TRIGGER_R, it) }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (isWide) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RightFaceButtons(state, opacity, haptics, btnSize, onButton, prefix = "walk_")
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton("A", RightCoral, state.btnA, opacity, haptics, "walk_btn_a", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_A, it) })
                        VrTactileButton("B", RightCoral, state.btnB, opacity, haptics, "walk_btn_b", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_B, it) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VrTactileButton(stringResource(R.string.player_btn_system), SignalMint, state.btnSystem, opacity, haptics, "walk_btn_system", 52.dp, 48.dp, false, { onButton(VrButtonEvent.BTN_SYSTEM, it) })
                        VrTactileButton("R3", SoftIndigo, state.btnR3, opacity, haptics, "walk_btn_r3", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_R3, it) })
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VrTactileButton(
                        label = "↺${settings.snapTurnDegrees}°",
                        accentColor = RightCoral,
                        isActive = false,
                        opacity = opacity,
                        hapticsEnabled = haptics,
                        minWidth = 52.dp,
                        minHeight = 48.dp,
                        isRound = false,
                        testTag = "btn_snap_left",
                        onPressChanged = { if (it) onSnapTurn(-settings.snapTurnDegrees) }
                    )
                    VrTactileButton(
                        label = "↻${settings.snapTurnDegrees}°",
                        accentColor = RightCoral,
                        isActive = false,
                        opacity = opacity,
                        hapticsEnabled = haptics,
                        minWidth = 52.dp,
                        minHeight = 48.dp,
                        isRound = false,
                        testTag = "btn_snap_right",
                        onPressChanged = { if (it) onSnapTurn(settings.snapTurnDegrees) }
                    )
                }
                VrAnalogJoystick(
                    label = stringResource(R.string.player_stick_look),
                    accentColor = RightCoral,
                    sizeDp = stickSize,
                    opacity = opacity,
                    sensitivity = settings.joystickSensitivity,
                    deadzone = settings.deadzone,
                    clickActive = state.btnR3,
                    testTag = "joystick_look",
                    onMove = onLookStick,
                    onRelease = { onLookStick(0f, 0f) }
                )
            }
        }
    }
}

@Composable
private fun LeftFaceButtons(
    state: VrControllerState,
    opacity: Float,
    haptics: Boolean,
    btnSize: androidx.compose.ui.unit.Dp,
    onButton: (VrButtonEvent, Boolean) -> Unit,
    prefix: String = ""
) {
    VrTactileButton("X", LeftCyan, state.btnX, opacity, haptics, "${prefix}btn_x", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_X, it) })
    VrTactileButton("Y", LeftCyan, state.btnY, opacity, haptics, "${prefix}btn_y", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_Y, it) })
    VrTactileButton("L3", SoftIndigo, state.btnL3, opacity, haptics, "${prefix}btn_l3", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_L3, it) })
    VrTactileButton(stringResource(R.string.player_btn_menu), SignalMint, state.btnMenu, opacity, haptics, "${prefix}btn_menu", 52.dp, 48.dp, false, { onButton(VrButtonEvent.BTN_MENU, it) })
}

@Composable
private fun RightFaceButtons(
    state: VrControllerState,
    opacity: Float,
    haptics: Boolean,
    btnSize: androidx.compose.ui.unit.Dp,
    onButton: (VrButtonEvent, Boolean) -> Unit,
    prefix: String = ""
) {
    VrTactileButton(stringResource(R.string.player_btn_system), SignalMint, state.btnSystem, opacity, haptics, "${prefix}btn_system", 52.dp, 48.dp, false, { onButton(VrButtonEvent.BTN_SYSTEM, it) })
    VrTactileButton("R3", SoftIndigo, state.btnR3, opacity, haptics, "${prefix}btn_r3", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_R3, it) })
    VrTactileButton("A", RightCoral, state.btnA, opacity, haptics, "${prefix}btn_a", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_A, it) })
    VrTactileButton("B", RightCoral, state.btnB, opacity, haptics, "${prefix}btn_b", btnSize, btnSize, true, { onButton(VrButtonEvent.BTN_B, it) })
}

enum class VrButtonEvent {
    TRIGGER_L, TRIGGER_R,
    GRIP_L, GRIP_R,
    BTN_X, BTN_Y, BTN_A, BTN_B,
    BTN_L3, BTN_R3,
    BTN_MENU, BTN_SYSTEM
}
