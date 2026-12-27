package com.example.model

import androidx.compose.runtime.Immutable
import java.util.Locale

enum class ControlLayoutMode(val storageKey: String) {
    DUAL_ARMS("dual_arms"),
    LOCOMOTION("locomotion");

    companion object {
        fun fromStorageKey(key: String?): ControlLayoutMode {
            return entries.firstOrNull { it.storageKey == key } ?: DUAL_ARMS
        }
    }
}

@Immutable
data class Vec3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)

@Immutable
data class VrControllerState(
    // Dual sticks (-1f..1f)
    val leftStickX: Float = 0f,
    val leftStickY: Float = 0f,
    val rightStickX: Float = 0f,
    val rightStickY: Float = 0f,
    // Arm 6DoF reach depth (0f = near chest, 1f = fully extended)
    val leftArmDepth: Float = 0.45f,
    val rightArmDepth: Float = 0.45f,
    val lockArmDepth: Boolean = true,
    // World-space pose of left and right virtual controllers (meters)
    val leftHandPos: Vec3 = Vec3(-0.32f, -0.15f, 0.55f),
    val rightHandPos: Vec3 = Vec3(0.32f, -0.15f, 0.55f),
    // Analog triggers / grips (0f..1f)
    val leftTrigger: Float = 0f,
    val rightTrigger: Float = 0f,
    val leftGrip: Float = 0f,
    val rightGrip: Float = 0f,
    // Face & utility buttons
    val btnX: Boolean = false,
    val btnY: Boolean = false,
    val btnA: Boolean = false,
    val btnB: Boolean = false,
    val btnL3: Boolean = false,
    val btnR3: Boolean = false,
    val btnMenu: Boolean = false,
    val btnSystem: Boolean = false,
    // Player locomotion & head pose
    val playerPos: Vec3 = Vec3(0f, 1.55f, 0f),
    val headYawDeg: Float = 0f,
    val headPitchDeg: Float = 0f,
    val headRollDeg: Float = 0f,
    val isCrouching: Boolean = false,
    val menuPanelOpen: Boolean = true
)

@Immutable
data class DeviceDiagnostics(
    val supportedAbis: List<String>,
    val hasGameRotationSensor: Boolean,
    val hasRotationSensor: Boolean,
    val hasVibrator: Boolean,
    val androidVersionLabel: String
)

object FormatUtils {
    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun formatFloat(value: Float, decimals: Int = 2): String {
        return String.format(Locale.US, "%.${decimals}f", value)
    }
}
