package com.example.deviceinsightpro.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deviceinsightpro.data.BatteryInfoProvider
import com.example.deviceinsightpro.data.DeviceInfoProvider
import com.example.deviceinsightpro.data.DisplayInfoProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 仪表盘 UI 状态：设备概览、内存、存储、电池、屏幕等。 */
data class DashboardState(
    val manufacturer: String = "",
    val brand: String = "",
    val deviceModel: String = "",
    val processor: String = "",
    val ramTotalMb: Long = 0,
    val ramUsedMb: Long = 0,
    val ramPercent: Float = 0f,
    val storageTotalGb: Float = 0f,
    val storageUsedGb: Float = 0f,
    val storagePercent: Float = 0f,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryCharging: Boolean = false,
    val screenResolution: String = "",
    val refreshRate: Float = 0f,
)

/** 仪表盘数据：IO 线程加载，支持一次刷新与定时刷新。 */
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceInfo = DeviceInfoProvider(application)
    private val batteryInfo = BatteryInfoProvider(application)
    private val displayInfo = DisplayInfoProvider(application)

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    private var monitorJob: Job? = null
    private val refreshIntervalMs = 2000L

    init {
        viewModelScope.launch { refreshOnce() }
    }

    /** 在 IO 线程加载一次仪表盘数据并更新状态；可在协程内直接调用。 */
    fun refreshOnce() {
        viewModelScope.launch {
            val newState = withContext(Dispatchers.IO) { loadDashboardState() }
            _state.value = newState
        }
    }

    private fun loadDashboardState(): DashboardState {
        val mem = deviceInfo.getMemInfoMap()
        val totalKb = mem["MemTotal"] ?: 0L
        val availableKb = mem["MemAvailable"] ?: mem["MemFree"] ?: 0L
        val usedKb = (totalKb - availableKb).coerceAtLeast(0)
        val (storageTotal, storageAvail) = deviceInfo.getInternalStorageSnapshot()
        val storageUsed = (storageTotal - storageAvail).coerceAtLeast(0)
        val (widthPx, heightPx) = displayInfo.getRealDisplayBounds()
        return _state.value.copy(
            manufacturer = deviceInfo.getManufacturer(),
            brand = deviceInfo.getBrand(),
            deviceModel = deviceInfo.getDeviceModel(),
            processor = deviceInfo.getProcessorName(),
            ramTotalMb = totalKb / 1024,
            ramUsedMb = usedKb / 1024,
            ramPercent = if (totalKb > 0) 100f * usedKb / totalKb else 0f,
            storageTotalGb = storageTotal / (1024f * 1024f * 1024f),
            storageUsedGb = storageUsed / (1024f * 1024f * 1024f),
            storagePercent = if (storageTotal > 0) 100f * storageUsed / storageTotal else 0f,
            batteryPercent = batteryInfo.getLevelPercent(),
            batteryTempC = batteryInfo.getTemperatureCelsius(),
            batteryCharging = batteryInfo.isCharging(),
            screenResolution = "$widthPx × $heightPx",
            refreshRate = displayInfo.getRefreshRate(),
        )
    }

    /** 启动定时刷新：循环内先 delay 再执行 IO 加载，避免与 init 的首次加载重叠。 */
    fun startRealtimeMonitor() {
        monitorJob?.cancel()
        monitorJob = viewModelScope.launch {
            while (isActive) {
                delay(refreshIntervalMs)
                val newState = withContext(Dispatchers.IO) { loadDashboardState() }
                _state.value = newState
            }
        }
    }

    fun stopRealtimeMonitor() {
        monitorJob?.cancel()
        monitorJob = null
    }

    override fun onCleared() {
        stopRealtimeMonitor()
        super.onCleared()
    }
}
