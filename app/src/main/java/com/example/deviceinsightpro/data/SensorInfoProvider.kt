package com.example.deviceinsightpro.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.core.content.getSystemService
import com.example.deviceinsightpro.R

/**
 * 传感器信息提供者：传感器列表及类型名称（多语言）。
 * 数据来源：SensorManager，类型名通过 context.getString 本地化。
 */
class SensorInfoProvider(private val context: Context) {

    private val sensorManager: SensorManager?
        get() = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    fun getSensorList(): List<Sensor> =
        sensorManager?.getSensorList(Sensor.TYPE_ALL) ?: emptyList()

    fun getTypeName(type: Int): String = when (type) {
        Sensor.TYPE_ACCELEROMETER -> context.getString(R.string.sensor_accelerometer)
        Sensor.TYPE_GYROSCOPE -> context.getString(R.string.sensor_gyroscope)
        Sensor.TYPE_MAGNETIC_FIELD -> context.getString(R.string.sensor_magnetic)
        Sensor.TYPE_LIGHT -> context.getString(R.string.sensor_light)
        Sensor.TYPE_PRESSURE -> context.getString(R.string.sensor_pressure)
        Sensor.TYPE_PROXIMITY -> context.getString(R.string.sensor_proximity)
        Sensor.TYPE_AMBIENT_TEMPERATURE -> context.getString(R.string.sensor_ambient_temp)
        Sensor.TYPE_RELATIVE_HUMIDITY -> context.getString(R.string.sensor_humidity)
        Sensor.TYPE_STEP_COUNTER -> context.getString(R.string.sensor_step_counter)
        Sensor.TYPE_STEP_DETECTOR -> context.getString(R.string.sensor_step_detector)
        Sensor.TYPE_GRAVITY -> context.getString(R.string.sensor_gravity)
        Sensor.TYPE_LINEAR_ACCELERATION -> context.getString(R.string.sensor_linear_accel)
        Sensor.TYPE_ROTATION_VECTOR -> context.getString(R.string.sensor_rotation)
        Sensor.TYPE_SIGNIFICANT_MOTION -> context.getString(R.string.sensor_significant_motion)
        Sensor.TYPE_HEART_RATE -> context.getString(R.string.sensor_heart_rate)
        else -> context.getString(R.string.sensor_unknown, type)
    }
}
