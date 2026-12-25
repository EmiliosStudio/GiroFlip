package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import com.example.model.SensitivityLevel
import com.example.model.SkateTrick
import com.example.model.TrickCatalog
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

data class LiveTelemetry(
    val pitchDeg: Float = 0f,
    val rollDeg: Float = 0f,
    val yawDeg: Float = 0f,
    val boardTiltX: Float = 0f,
    val boardTiltY: Float = 0f,
    val isFaceUp: Boolean = true,
    val isSpinning: Boolean = false,
    val hasGyroscope: Boolean = true,
    val hasAccelerometer: Boolean = true
)

interface TrickSensorCallback {
    fun onTelemetry(telemetry: LiveTelemetry)
    fun onSpinStarted()
    fun onTrickLanded(
        trick: SkateTrick,
        pitchDeg: Float,
        rollDeg: Float,
        yawDeg: Float,
        isPerfect: Boolean
    )
    fun onBailFaceDown()
}

class MotionTrickEngine(
    context: Context,
    private val callback: TrickSensorCallback
) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val displayManager = appContext.getSystemService(DisplayManager::class.java)

    private val gyroSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val hasGyroscope: Boolean get() = gyroSensor != null
    val hasAccelerometer: Boolean get() = accelSensor != null

    var sensitivity: SensitivityLevel = SensitivityLevel.MEDIUM
    var isActiveListening: Boolean = true
    var canTriggerBailOnRestingFaceDown: Boolean = true

    private var isRegistered = false
    private var lastGyroTimestampNs = 0L

    // Filtered gravity (m/s^2) in display-remapped frame
    private var gravX = 0f
    private var gravY = 0f
    private var gravZ = SensorManager.GRAVITY_EARTH
    private var neutralTiltX = 0f
    private var neutralTiltY = 0f

    // Spin integration state
    private var isSpinning = false
    private var spinStartTimeNs = 0L
    private var lastActiveMotionNs = 0L
    private var accumPitchDeg = 0f
    private var accumRollDeg = 0f
    private var accumYawDeg = 0f
    private var peakAccelDeltaG = 0f
    private var faceDownSinceMs = 0L
    private var lastEmitMs = 0L
    private var cooldownUntilMs = 0L

    fun start() {
        if (isRegistered) return
        gyroSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        accelSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        isRegistered = true
        lastGyroTimestampNs = 0L
        emitTelemetry(force = true)
    }

    fun stop() {
        if (!isRegistered) return
        sensorManager.unregisterListener(this)
        isRegistered = false
        resetSpinBuffer()
    }

    fun calibrateNeutral() {
        neutralTiltX = rawBoardTiltX()
        neutralTiltY = rawBoardTiltY()
        resetSpinBuffer()
        emitTelemetry(force = true)
    }

    fun resetForNewRound() {
        resetSpinBuffer()
        faceDownSinceMs = 0L
        cooldownUntilMs = System.currentTimeMillis() + 350L
        emitTelemetry(force = true)
    }

    private fun resetSpinBuffer() {
        isSpinning = false
        accumPitchDeg = 0f
        accumRollDeg = 0f
        accumYawDeg = 0f
        peakAccelDeltaG = 0f
        spinStartTimeNs = 0L
        lastActiveMotionNs = 0L
    }

    private fun currentDisplayRotation(): Int {
        return displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    }

    private fun remapAxis(x: Float, y: Float, z: Float): Triple<Float, Float, Float> {
        return when (currentDisplayRotation()) {
            Surface.ROTATION_90 -> Triple(-y, x, z)
            Surface.ROTATION_180 -> Triple(-x, -y, z)
            Surface.ROTATION_270 -> Triple(y, -x, z)
            else -> Triple(x, y, z)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!isActiveListening) return
        val nowMs = System.currentTimeMillis()

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> handleAccelerometer(event, nowMs)
            Sensor.TYPE_GYROSCOPE -> handleGyroscope(event, nowMs)
        }
    }

    private fun handleAccelerometer(event: SensorEvent, nowMs: Long) {
        val (rx, ry, rz) = remapAxis(event.values[0], event.values[1], event.values[2])
        val alpha = 0.22f
        gravX = gravX * (1f - alpha) + rx * alpha
        gravY = gravY * (1f - alpha) + ry * alpha
        gravZ = gravZ * (1f - alpha) + rz * alpha

        val mag = sqrt(rx * rx + ry * ry + rz * rz)
        val deltaG = abs(mag - SensorManager.GRAVITY_EARTH) / SensorManager.GRAVITY_EARTH
        if (isSpinning && deltaG > peakAccelDeltaG) {
            peakAccelDeltaG = deltaG
        }

        // Detect steady face-down drop / flip loss (even outside gyro spin if player turns it upside down)
        val isRestingFaceDown = rz < -6.8f && gravZ < -6.6f && !isSpinning
        if (nowMs >= cooldownUntilMs && canTriggerBailOnRestingFaceDown && isRestingFaceDown) {
            if (faceDownSinceMs == 0L) {
                faceDownSinceMs = nowMs
            } else if (nowMs - faceDownSinceMs >= 420L) {
                faceDownSinceMs = 0L
                resetSpinBuffer()
                cooldownUntilMs = nowMs + 800L
                callback.onBailFaceDown()
                return
            }
        } else if (!isRestingFaceDown) {
            faceDownSinceMs = 0L
        }

        // Detect toss free-fall start
        val isFreeFall = mag < 4.3f
        if (nowMs >= cooldownUntilMs && isFreeFall && !isSpinning) {
            startSpin(event.timestamp)
        }

        emitTelemetry(force = false)
    }

    private fun handleGyroscope(event: SensorEvent, nowMs: Long) {
        val ts = event.timestamp
        if (lastGyroTimestampNs == 0L) {
            lastGyroTimestampNs = ts
            return
        }
        val dt = ((ts - lastGyroTimestampNs) * 1e-9f).coerceIn(0f, 0.1f)
        lastGyroTimestampNs = ts
        if (nowMs < cooldownUntilMs) return

        val (wx, wy, wz) = remapAxis(event.values[0], event.values[1], event.values[2])
        val omegaMag = sqrt(wx * wx + wy * wy + wz * wz)
        val radToDeg = (180.0 / PI).toFloat()

        if (!isSpinning && omegaMag >= sensitivity.startGyroRadPerSec) {
            startSpin(ts)
        }

        if (isSpinning) {
            accumPitchDeg += wx * radToDeg * dt
            accumRollDeg += wy * radToDeg * dt
            accumYawDeg += wz * radToDeg * dt

            if (omegaMag >= sensitivity.settleGyroRadPerSec) {
                lastActiveMotionNs = ts
            }

            val elapsedMs = (ts - spinStartTimeNs) / 1_000_000L
            val quietMs = (ts - lastActiveMotionNs) / 1_000_000L

            if ((elapsedMs >= 220L && quietMs >= 190L) || elapsedMs >= 2400L) {
                finishSpin(nowMs)
            }
        }

        emitTelemetry(force = false)
    }

    private fun startSpin(timestampNs: Long) {
        isSpinning = true
        spinStartTimeNs = timestampNs
        lastActiveMotionNs = timestampNs
        accumPitchDeg = 0f
        accumRollDeg = 0f
        accumYawDeg = 0f
        peakAccelDeltaG = 0f
        faceDownSinceMs = 0L
        callback.onSpinStarted()
    }

    private fun finishSpin(nowMs: Long) {
        val p = accumPitchDeg
        val r = accumRollDeg
        val y = accumYawDeg
        val peakG = peakAccelDeltaG
        val landedFaceZ = gravZ
        resetSpinBuffer()

        val totalRotation = abs(p) + abs(r) + abs(y)
        if (totalRotation < 45f && peakG < 0.55f) {
            emitTelemetry(force = true)
            return
        }

        cooldownUntilMs = nowMs + 420L

        // If the phone lands face down -> BAIL!
        if (landedFaceZ < -5.2f) {
            callback.onBailFaceDown()
            emitTelemetry(force = true)
            return
        }

        // Must be reasonably upright (face up) to land a trick
        if (landedFaceZ >= 2.8f) {
            val trick = TrickCatalog.classifyTrick(
                pitchDeg = p,
                rollDeg = r,
                yawDeg = y,
                peakAccelDeltaG = peakG,
                sensitivity = sensitivity
            )
            if (trick != null) {
                val isPerfect = landedFaceZ >= 8.3f
                callback.onTrickLanded(
                    trick = trick,
                    pitchDeg = p,
                    rollDeg = r,
                    yawDeg = y,
                    isPerfect = isPerfect
                )
            }
        }

        emitTelemetry(force = true)
    }

    private fun rawBoardTiltX(): Float =
        (atan2(gravY.toDouble(), sqrt((gravX * gravX + gravZ * gravZ).toDouble())) * 180.0 / PI).toFloat()

    private fun rawBoardTiltY(): Float =
        (atan2(-gravX.toDouble(), sqrt((gravY * gravY + gravZ * gravZ).toDouble())) * 180.0 / PI).toFloat()

    private fun emitTelemetry(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastEmitMs < 24L) return
        lastEmitMs = now

        val tiltX = (rawBoardTiltX() - neutralTiltX).coerceIn(-65f, 65f)
        val tiltY = (rawBoardTiltY() - neutralTiltY).coerceIn(-65f, 65f)

        callback.onTelemetry(
            LiveTelemetry(
                pitchDeg = accumPitchDeg,
                rollDeg = accumRollDeg,
                yawDeg = accumYawDeg,
                boardTiltX = tiltX,
                boardTiltY = tiltY,
                isFaceUp = gravZ >= 0f,
                isSpinning = isSpinning,
                hasGyroscope = hasGyroscope,
                hasAccelerometer = hasAccelerometer
            )
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
