package com.example.deviceinsightpro.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deviceinsightpro.data.BatteryInfoProvider
import com.example.deviceinsightpro.data.DeviceInfoProvider
import com.example.deviceinsightpro.data.DisplayInfoProvider
import com.example.deviceinsightpro.data.SensorInfoProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 硬件详情页 UI 状态：CPU、内存、存储、显示、电池、传感器等。 */
data class HardwareDetailState(
    val isLoading: Boolean = true,
    val processorName: String = "",
    val cpuCoresCount: Int = 0,
    val cpuInfoMap: Map<String, String> = emptyMap(),
    val coreFreqGovernors: List<Pair<String, String>> = emptyList(),
    val supportedAbis: List<String> = emptyList(),
    val ramTotalMb: Long = 0,
    val ramUsedMb: Long = 0,
    val ramCachedMb: Long = 0,
    val ramBuffersMb: Long = 0,
    val swapTotalMb: Long = 0,
    val swapFreeMb: Long = 0,
    val activityManagerTotalMb: Long = 0,
    val activityManagerAvailMb: Long = 0,
    val storageTotalGb: Double = 0.0,
    val storageAvailGb: Double = 0.0,
    val displayWidth: Int = 0,
    val displayHeight: Int = 0,
    val densityDpi: Int = 0,
    val density: Float = 0f,
    val xdpi: Float = 0f,
    val ydpi: Float = 0f,
    val refreshRateHz: Int = 0,
    val screenSizeInches: Double = 0.0,
    val batteryLevel: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryVoltageV: Float = 0f,
    val batteryHealth: String = "",
    val batteryTech: String = "",
    val batteryCharging: Boolean = false,
    val batteryChargingSource: String = "",
    val batteryCapacityLevel: String = "",
    val batteryChargeMah: Long = -1L,
    val sensorCount: Int = 0,
    val sensorList: List<Pair<String, String>> = emptyList(),
    val manufacturer: String = "",
    val brand: String = "",
    val deviceModel: String = "",
    val device: String = "",
    val board: String = "",
    val hardware: String = "",
)

/** 硬件详情数据：init 时在 IO 线程加载一次并缓存，复用 mem 与 display 减少重复 I/O。 */
class HardwareDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceInfo = DeviceInfoProvider(application)
    private val batteryInfo = BatteryInfoProvider(application)
    private val displayInfo = DisplayInfoProvider(application)
    private val sensorInfo = SensorInfoProvider(application)

    private val _state = MutableStateFlow(HardwareDetailState())
    val state: StateFlow<HardwareDetailState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = withContext(Dispatchers.IO) { loadHardwareDetail() }
                .copy(isLoading = false)
        }
    }

    private fun loadHardwareDetail(): HardwareDetailState {
        val mem = deviceInfo.getMemInfoMap()
        val totalKb = mem["MemTotal"] ?: 0L
        val availKb = mem["MemAvailable"] ?: mem["MemFree"] ?: 0L
        val usedKb = (totalKb - availKb).coerceAtLeast(0)
        val (storageTotal, storageAvail) = deviceInfo.getInternalStorageSnapshot()
        val (displayW, displayH) = displayInfo.getRealDisplayBounds()
        val dm = displayInfo.getDisplayMetrics()
        val amMem = deviceInfo.getActivityManagerMemoryBytes()
        val sensors = sensorInfo.getSensorList()
        val chargeMicroAh = batteryInfo.getChargeCounterMicroAh()
        val cachedKb = mem["Cached"] ?: 0L
        val buffersKb = mem["Buffers"] ?: 0L
        val swapTotalKb = mem["SwapTotal"] ?: 0L
        val swapFreeKb = mem["SwapFree"] ?: 0L
        val screenSizeInches = kotlin.math.sqrt(
            (displayW.toDouble() / dm.xdpi).let { it * it } +
                (displayH.toDouble() / dm.ydpi).let { it * it }
        )
        return HardwareDetailState(
            processorName = deviceInfo.getProcessorName(),
            cpuCoresCount = deviceInfo.getCpuCoresCount(),
            cpuInfoMap = deviceInfo.getCpuInfoMap(),
            coreFreqGovernors = (0 until deviceInfo.getCpuCoresCount()).map { i ->
                val max = deviceInfo.getCpuMaxFreqKhz(i)
                val min = deviceInfo.getCpuMinFreqKhz(i)
                val freq = if (max > 0) "${min / 1000}–${max / 1000} MHz" else "—"
                val gov = deviceInfo.getGovernor(i)
                Pair(freq, gov)
            },
            supportedAbis = deviceInfo.getSupportedAbis(),
            ramTotalMb = totalKb / 1024,
            ramUsedMb = usedKb / 1024,
            ramCachedMb = cachedKb / 1024,
            ramBuffersMb = buffersKb / 1024,
            swapTotalMb = swapTotalKb / 1024,
            swapFreeMb = swapFreeKb / 1024,
            activityManagerTotalMb = (amMem?.first ?: 0L) / (1024 * 1024),
            activityManagerAvailMb = (amMem?.second ?: 0L) / (1024 * 1024),
            storageTotalGb = storageTotal / (1024.0 * 1024 * 1024),
            storageAvailGb = storageAvail / (1024.0 * 1024 * 1024),
            displayWidth = displayW,
            displayHeight = displayH,
            densityDpi = dm.densityDpi,
            density = dm.density,
            xdpi = dm.xdpi,
            ydpi = dm.ydpi,
            refreshRateHz = displayInfo.getRefreshRate().toInt(),
            screenSizeInches = screenSizeInches,
            batteryLevel = batteryInfo.getLevelPercent(),
            batteryTempC = batteryInfo.getTemperatureCelsius(),
            batteryVoltageV = batteryInfo.getVoltageVolts(),
            batteryHealth = batteryInfo.getHealthString(),
            batteryTech = batteryInfo.getTechnology(),
            batteryCharging = batteryInfo.isCharging(),
            batteryChargingSource = batteryInfo.getChargingSourceString(),
            batteryCapacityLevel = batteryInfo.getCapacityLevelString(),
            batteryChargeMah = if (chargeMicroAh > 0) chargeMicroAh / 1000 else -1L,
            sensorCount = sensors.size,
            sensorList = sensors.take(20).map { s ->
                Pair(sensorInfo.getTypeName(s.type), s.vendor.ifEmpty { "—" })
            },
            manufacturer = deviceInfo.getManufacturer(),
            brand = deviceInfo.getBrand(),
            deviceModel = deviceInfo.getDeviceModel(),
            device = deviceInfo.getDevice(),
            board = deviceInfo.getBoard(),
            hardware = deviceInfo.getHardware(),
        )
    }
}
