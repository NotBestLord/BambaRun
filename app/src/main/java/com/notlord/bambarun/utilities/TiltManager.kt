package com.notlord.bambarun.utilities

import android.content.Context
import android.content.Context.SENSOR_SERVICE
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.roundToInt
import com.notlord.bambarun.utilities.Constants.GameLogic.MIN_TILT_DEG

class TiltManager private constructor(context: Context) : SensorEventListener {
    private val context: Context = context.applicationContext

    private lateinit var sensorManager: SensorManager
    private var rotationSensor: Sensor? = null

    private val rotationMatrix = FloatArray(9)
    private val orientation = FloatArray(3)
    private var basePitch = 0
    private var baseRoll = 0

    companion object {
        @Volatile
        private var instance: TiltManager? = null

        fun init(context: Context): TiltManager {
            return instance ?: synchronized(this) {
                instance ?: TiltManager(context).also {
                    instance = it
                    instance?.sensorManager = context.getSystemService(SENSOR_SERVICE) as SensorManager
                    instance?.rotationSensor = instance!!.sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
                    instance?.rotationSensor?.also {
                        instance?.sensorManager?.registerListener(instance, it, SensorManager.SENSOR_DELAY_GAME)
                    }
                }
            }
        }

        fun getInstance(): TiltManager {
            return instance ?: throw IllegalStateException(
                "TiltManager must be initialized by calling init(context) before use."
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ROTATION_VECTOR) return
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
        SensorManager.getOrientation(rotationMatrix, orientation)
    }
    fun getPitch(): Int = Math.toDegrees(orientation[1].toDouble()).roundToInt() - basePitch
    fun getRoll(): Int = Math.toDegrees(orientation[2].toDouble()).roundToInt() - baseRoll


    fun calibrate() {
        basePitch = getPitch()
        baseRoll = getRoll()
    }

    fun isTiltedLeft(): Boolean = getRoll() < -MIN_TILT_DEG
    fun isTiltedRight(): Boolean = getRoll() > MIN_TILT_DEG
    fun isTiltedForward(): Boolean = getPitch() > MIN_TILT_DEG
    fun isTiltedBackward(): Boolean = getPitch() < -MIN_TILT_DEG

}