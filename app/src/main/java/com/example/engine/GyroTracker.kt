package com.example.engine

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Display
import android.view.Surface
import com.example.model.DeviceDiagnostics

data class HeadOrientationDelta(
    val yawDeg: Float,
    val pitchDeg: Float,
    val rollDeg: Float
)

class GyroTracker(
    private val context: Context,
    private val onOrientationChanged: (HeadOrientationDelta) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val displayManager = context.getSystemService(DisplayManager::class.java)
    private val rotationSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private var hasBaseline = false
    private var baselineYaw = 0f
    private var baselinePitch = 0f
    private var baselineRoll = 0f
    private var isListening = false

    val isAvailable: Boolean get() = rotationSensor != null

    fun start() {
        if (isListening || rotationSensor == null) return
        hasBaseline = false
        sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
        isListening = true
    }

    fun stop() {
        if (!isListening) return
        sensorManager.unregisterListener(this)
        isListening = false
        hasBaseline = false
    }

    fun recenter() {
        hasBaseline = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)

        val displayRotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
            ?: Surface.ROTATION_0

        when (displayRotation) {
            Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_Y,
                SensorManager.AXIS_MINUS_X,
                remappedMatrix
            )
            Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_MINUS_X,
                SensorManager.AXIS_MINUS_Y,
                remappedMatrix
            )
            Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_MINUS_Y,
                SensorManager.AXIS_X,
                remappedMatrix
            )
            else -> SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_X,
                SensorManager.AXIS_Y,
                remappedMatrix
            )
        }

        SensorManager.getOrientation(remappedMatrix, orientationAngles)

        val yaw = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
        val pitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat()
        val roll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat()

        if (!hasBaseline) {
            baselineYaw = yaw
            baselinePitch = pitch
            baselineRoll = roll
            hasBaseline = true
        }

        val deltaYaw = normalizeAngleDeg(yaw - baselineYaw)
        val deltaPitch = (pitch - baselinePitch).coerceIn(-85f, 85f)
        val deltaRoll = normalizeAngleDeg(roll - baselineRoll).coerceIn(-45f, 45f)

        onOrientationChanged(HeadOrientationDelta(-deltaYaw, -deltaPitch, deltaRoll))
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun normalizeAngleDeg(angle: Float): Float {
        var a = angle
        while (a > 180f) a -= 360f
        while (a < -180f) a += 360f
        return a
    }

    companion object {
        fun queryDeviceDiagnostics(context: Context): DeviceDiagnostics {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val hasGameRot = sm.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR) != null
            val hasRot = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null
            val hasVibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator?.hasVibrator() == true
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                v?.hasVibrator() == true
            }
            return DeviceDiagnostics(
                supportedAbis = Build.SUPPORTED_ABIS.toList(),
                hasGameRotationSensor = hasGameRot,
                hasRotationSensor = hasRot,
                hasVibrator = hasVibrator,
                androidVersionLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
            )
        }
    }
}
