package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EmulatorSettingsEntity
import com.example.model.ControlLayoutMode
import com.example.model.FormatUtils
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LeftCyan
import com.example.ui.theme.LeftCyanContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RightCoral
import com.example.ui.theme.RightCoralContainer
import com.example.ui.theme.SignalMint

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlsStudioScreen(
    settings: EmulatorSettingsEntity,
    onUpdateSettings: ((EmulatorSettingsEntity) -> EmulatorSettingsEntity) -> Unit,
    onTestInViewport: (ControlLayoutMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedMode = ControlLayoutMode.fromStorageKey(settings.defaultMode)
    val showcasePlaceholder = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_controller_showcase)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.controls_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = stringResource(R.string.controls_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Studio Render Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_controller_showcase,
                        contentDescription = stringResource(R.string.cd_controller_showcase),
                        placeholder = showcasePlaceholder,
                        error = showcasePlaceholder,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        ObsidianBg.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Text(
                        text = "MAPEAMENTO COMPLETO 6DoF + BOTÕES VR",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = SignalMint,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    )
                }
            }

            // Layout 1: Dual Arms 6DoF
            item {
                ControllerLayoutCard(
                    title = stringResource(R.string.controls_mode_arms_title),
                    description = stringResource(R.string.controls_mode_arms_desc),
                    icon = Icons.Rounded.PanTool,
                    accentColor = LeftCyan,
                    containerTint = LeftCyanContainer,
                    isSelected = selectedMode == ControlLayoutMode.DUAL_ARMS,
                    mappedControls = listOf(
                        "Joystick Braço Esq (X/Y)",
                        "Joystick Braço Dir (X/Y)",
                        "Sliders Z Esq / Z Dir",
                        "Trigger L / R",
                        "Grip L / R",
                        "X / Y / A / B",
                        "L3 / R3",
                        "Menu / Meta"
                    ),
                    testTag = "select_mode_arms_card",
                    buttonTestTag = "test_mode_arms_button",
                    onSelect = { onUpdateSettings { it.copy(defaultMode = ControlLayoutMode.DUAL_ARMS.storageKey) } },
                    onTest = { onTestInViewport(ControlLayoutMode.DUAL_ARMS) }
                )
            }

            // Layout 2: Locomotion Walk + Look
            item {
                ControllerLayoutCard(
                    title = stringResource(R.string.controls_mode_walk_title),
                    description = stringResource(R.string.controls_mode_walk_desc),
                    icon = Icons.Rounded.DirectionsWalk,
                    accentColor = RightCoral,
                    containerTint = RightCoralContainer,
                    isSelected = selectedMode == ControlLayoutMode.LOCOMOTION,
                    mappedControls = listOf(
                        "Joystick Andar 360°",
                        "Joystick Olhar / Mira",
                        "Snap Turn ↺ / ↻",
                        "Pular / Abaixar",
                        "Trigger L / R",
                        "Grip L / R",
                        "X / Y / A / B",
                        "L3 (Sprint) / R3",
                        "Menu / Meta"
                    ),
                    testTag = "select_mode_walk_card",
                    buttonTestTag = "test_mode_walk_button",
                    onSelect = { onUpdateSettings { it.copy(defaultMode = ControlLayoutMode.LOCOMOTION.storageKey) } },
                    onTest = { onTestInViewport(ControlLayoutMode.LOCOMOTION) }
                )
            }

            // Tuning & Ergonomics Card
            item {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, HairlineBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.controls_tuning_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )

                        TuningSliderRow(
                            label = stringResource(R.string.controls_sensitivity),
                            valueText = "${FormatUtils.formatFloat(settings.joystickSensitivity)}x",
                            value = settings.joystickSensitivity,
                            valueRange = 0.5f..1.8f,
                            accent = LeftCyan,
                            onValueChange = { v -> onUpdateSettings { it.copy(joystickSensitivity = v) } }
                        )

                        TuningSliderRow(
                            label = stringResource(R.string.controls_deadzone),
                            valueText = "${(settings.deadzone * 100).toInt()}%",
                            value = settings.deadzone,
                            valueRange = 0.0f..0.25f,
                            accent = LeftCyan,
                            onValueChange = { v -> onUpdateSettings { it.copy(deadzone = v) } }
                        )

                        TuningSliderRow(
                            label = stringResource(R.string.controls_arm_reach),
                            valueText = "${FormatUtils.formatFloat(settings.armReachMeters)} m",
                            value = settings.armReachMeters,
                            valueRange = 0.45f..1.35f,
                            accent = SignalMint,
                            onValueChange = { v -> onUpdateSettings { it.copy(armReachMeters = v) } }
                        )

                        TuningSliderRow(
                            label = stringResource(R.string.controls_opacity),
                            valueText = "${(settings.controlOpacity * 100).toInt()}%",
                            value = settings.controlOpacity,
                            valueRange = 0.35f..1.0f,
                            accent = RightCoral,
                            onValueChange = { v -> onUpdateSettings { it.copy(controlOpacity = v) } }
                        )

                        TuningSliderRow(
                            label = stringResource(R.string.controls_button_scale),
                            valueText = "${(settings.buttonScale * 100).toInt()}%",
                            value = settings.buttonScale,
                            valueRange = 0.85f..1.25f,
                            accent = RightCoral,
                            onValueChange = { v -> onUpdateSettings { it.copy(buttonScale = v) } }
                        )

                        // Snap turn angle chips
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.controls_snap_turn),
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(30, 45, 60, 90).forEach { angle ->
                                    val selected = settings.snapTurnDegrees == angle
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onUpdateSettings { it.copy(snapTurnDegrees = angle) } },
                                        label = {
                                            Text(
                                                text = "${angle}°",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RightCoralContainer,
                                            selectedLabelColor = RightCoral
                                        )
                                    )
                                }
                            }
                        }

                        // Haptics & Gyro switches
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.controls_haptics),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = settings.hapticsEnabled,
                                onCheckedChange = { checked -> onUpdateSettings { it.copy(hapticsEnabled = checked) } },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = LeftCyan
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.controls_gyro),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = settings.gyroEnabled,
                                onCheckedChange = { checked -> onUpdateSettings { it.copy(gyroEnabled = checked) } },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = SignalMint
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ControllerLayoutCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    containerTint: Color,
    isSelected: Boolean,
    mappedControls: List<String>,
    testTag: String,
    buttonTestTag: String,
    onSelect: () -> Unit,
    onTest: () -> Unit
) {
    Surface(
        color = ElevatedSlate,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.6.dp else 1.dp,
                color = if (isSelected) accentColor else HairlineBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onSelect)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(containerTint)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = if (isSelected) "Layout padrão ativo" else "Toque para definir como padrão",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) accentColor else InkSecondary
                    )
                }
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) accentColor else InkSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mappedControls.forEach { label ->
                    Surface(
                        color = containerTint.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onTest,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(buttonTestTag)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.controls_preview_button))
            }
        }
    }
}

@Composable
private fun TuningSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = label, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(text = valueText, style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = HairlineBorder
            )
        )
    }
}
