package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.StepSensorStatus
import kotlin.math.roundToInt

/**
 * Optional, crash-safe hybrid Android step sensor wrapper.
 * Never starts automatically at init; only activates when explicitly toggled ON.
 * Gracefully falls back to manual mode if unsupported, denied, or throwing.
 */
class StepCounterManager(
    private val context: Context,
    private val settingsRepo: SettingsRepository,
    private val onStatusChanged: (StepSensorStatus) -> Unit
) : SensorEventListener {

    private var sensorManager: SensorManager? = null
    private var activeSensor: Sensor? = null
    private var isRegistered = false

    fun hasActivityPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun start(): StepSensorStatus {
        stop()
        return try {
            if (!hasActivityPermission()) {
                onStatusChanged(StepSensorStatus.PERMISSION_DENIED)
                return StepSensorStatus.PERMISSION_DENIED
            }
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            if (sm == null) {
                onStatusChanged(StepSensorStatus.UNAVAILABLE)
                return StepSensorStatus.UNAVAILABLE
            }
            val stepCounter = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            val stepDetector = sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            val chosen = stepCounter ?: stepDetector
            if (chosen == null) {
                onStatusChanged(StepSensorStatus.UNAVAILABLE)
                return StepSensorStatus.UNAVAILABLE
            }
            sensorManager = sm
            activeSensor = chosen
            val ok = sm.registerListener(this, chosen, SensorManager.SENSOR_DELAY_UI)
            if (ok) {
                isRegistered = true
                onStatusChanged(StepSensorStatus.ACTIVE)
                StepSensorStatus.ACTIVE
            } else {
                activeSensor = null
                onStatusChanged(StepSensorStatus.UNAVAILABLE)
                StepSensorStatus.UNAVAILABLE
            }
        } catch (_: Throwable) {
            activeSensor = null
            isRegistered = false
            onStatusChanged(StepSensorStatus.ERROR)
            StepSensorStatus.ERROR
        }
    }

    fun stop() {
        try {
            if (isRegistered) {
                sensorManager?.unregisterListener(this)
            }
        } catch (_: Throwable) {
            // Silently ignore unregister errors on quirky OEM devices
        } finally {
            isRegistered = false
            activeSensor = null
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.values.isEmpty()) return
        try {
            when (event.sensor.type) {
                Sensor.TYPE_STEP_COUNTER -> {
                    val totalSinceBoot = event.values[0]
                    val baseline = settingsRepo.getSensorBaselineForToday()
                    if (baseline == null || totalSinceBoot < baseline) {
                        // First reading today or device rebooted since last reading
                        settingsRepo.saveSensorBaselineForToday(totalSinceBoot)
                    } else {
                        val todaySensorSteps = (totalSinceBoot - baseline).roundToInt().coerceAtLeast(0)
                        settingsRepo.updateSensorStepsToday(todaySensorSteps)
                    }
                }
                Sensor.TYPE_STEP_DETECTOR -> {
                    val current = settingsRepo.todaySensorSteps.value
                    settingsRepo.updateSensorStepsToday(current + 1)
                }
            }
        } catch (_: Throwable) {
            onStatusChanged(StepSensorStatus.ERROR)
            stop()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for step counter
    }
}
