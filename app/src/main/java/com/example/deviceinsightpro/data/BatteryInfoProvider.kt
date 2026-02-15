package com.example.deviceinsightpro.data

import android.content.Context
import android.os.BatteryManager
import android.os.Build
import com.example.deviceinsightpro.R

/**
 * 电池信息提供者：电量、温度、电压、健康、充电来源、容量等级等。
 * 数据来源：BatteryManager、ACTION_BATTERY_CHANGED 的 sticky Intent。
 */
class BatteryInfoProvider(private val context: Context) {

    private val batteryManager: BatteryManager?
        get() = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

    fun getLevelPercent(): Int {
        return try {
            batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        } catch (_: Exception) { -1 }
    }

    fun getTemperatureTenthsCelsius(): Int {
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            (intent?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0)
        } catch (_: Exception) { 0 }
    }

    fun getTemperatureCelsius(): Float = getTemperatureTenthsCelsius() / 10f

    fun isCharging(): Boolean {
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            val status = intent?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) ?: -1
            status == android.os.BatteryManager.BATTERY_STATUS_CHARGING ||
                status == android.os.BatteryManager.BATTERY_STATUS_FULL
        } catch (_: Exception) { false }
    }

    fun getChargePlugged(): Int {
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            intent?.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        } catch (_: Exception) { 0 }
    }

    /** 电池电压，单位 mV（系统 EXTRA_VOLTAGE 为毫伏） */
    fun getVoltageMillivolts(): Int {
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            intent?.getIntExtra(android.os.BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        } catch (_: Exception) { 0 }
    }

    fun getVoltageVolts(): Float = getVoltageMillivolts() / 1000f

    fun getCapacityMicroAh(): Long {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                batteryManager?.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) ?: -1L
            } else -1L
        } catch (_: Exception) { -1L }
    }

    fun getEstimatedCapacityMicroAh(): Long {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                batteryManager?.getLongProperty(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER) ?: -1L
            } else -1L
        } catch (_: Exception) { -1L }
    }

    fun getHealth(): Int {
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            intent?.getIntExtra(android.os.BatteryManager.EXTRA_HEALTH, android.os.BatteryManager.BATTERY_HEALTH_UNKNOWN) ?: android.os.BatteryManager.BATTERY_HEALTH_UNKNOWN
        } catch (_: Exception) { android.os.BatteryManager.BATTERY_HEALTH_UNKNOWN }
    }

    fun getHealthString(): String = when (getHealth()) {
        android.os.BatteryManager.BATTERY_HEALTH_GOOD -> context.getString(R.string.battery_health_good)
        android.os.BatteryManager.BATTERY_HEALTH_OVERHEAT -> context.getString(R.string.battery_health_overheat)
        android.os.BatteryManager.BATTERY_HEALTH_DEAD -> context.getString(R.string.battery_health_dead)
        android.os.BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> context.getString(R.string.battery_health_over_voltage)
        android.os.BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> context.getString(R.string.battery_health_unspecified)
        android.os.BatteryManager.BATTERY_HEALTH_COLD -> context.getString(R.string.battery_health_cold)
        else -> context.getString(R.string.battery_health_unknown)
    }

    fun getTechnology(): String {
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            intent?.getStringExtra(android.os.BatteryManager.EXTRA_TECHNOLOGY) ?: "—"
        } catch (_: Exception) { "—" }
    }

    /** 充电来源描述（AC / USB / 无线 / 未充电），厂商可能报告不准 */
    fun getChargingSourceString(): String = when (getChargePlugged()) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> context.getString(R.string.charging_wireless)
        else -> context.getString(R.string.charging_none)
    }

    /** 当前剩余电荷量（µAh），部分机型支持；-1 表示不可用。显示时除以 1000 为 mAh */
    fun getChargeCounterMicroAh(): Long = getCapacityMicroAh()

    /** 容量等级（API 31+ 从 Intent.EXTRA_CAPACITY_LEVEL 读取）：满 / 高 / 正常 / 低 / 极低 / 未知 */
    fun getCapacityLevelString(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return "—"
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_CAPACITY_LEVEL, BatteryManager.BATTERY_CAPACITY_LEVEL_UNKNOWN)
                ?: BatteryManager.BATTERY_CAPACITY_LEVEL_UNKNOWN
            when (level) {
                BatteryManager.BATTERY_CAPACITY_LEVEL_FULL -> context.getString(R.string.capacity_full)
                BatteryManager.BATTERY_CAPACITY_LEVEL_HIGH -> context.getString(R.string.capacity_high)
                BatteryManager.BATTERY_CAPACITY_LEVEL_NORMAL -> context.getString(R.string.capacity_normal)
                BatteryManager.BATTERY_CAPACITY_LEVEL_LOW -> context.getString(R.string.capacity_low)
                BatteryManager.BATTERY_CAPACITY_LEVEL_CRITICAL -> context.getString(R.string.capacity_critical)
                else -> context.getString(R.string.charging_none)
            }
        } catch (_: Exception) { "—" }
    }
}
