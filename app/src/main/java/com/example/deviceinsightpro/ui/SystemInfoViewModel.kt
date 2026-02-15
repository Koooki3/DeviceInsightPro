package com.example.deviceinsightpro.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deviceinsightpro.data.DeviceInfoProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 系统信息页 UI 状态：Android 版本、内核、Build 等。 */
data class SystemInfoState(
    val isLoading: Boolean = true,
    val androidVersion: String = "",
    val apiLevel: Int = 0,
    val securityPatch: String = "",
    val kernelVersion: String = "",
    val buildId: String = "",
    val buildDisplay: String = "",
    val bootloader: String = "",
    val fingerprint: String = "",
)

/** 系统信息数据：init 时在 IO 线程加载一次并缓存。 */
class SystemInfoViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceInfo = DeviceInfoProvider(application)

    private val _state = MutableStateFlow(SystemInfoState())
    val state: StateFlow<SystemInfoState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = withContext(Dispatchers.IO) {
                SystemInfoState(
                    androidVersion = deviceInfo.getAndroidVersion(),
                    apiLevel = deviceInfo.getApiLevel(),
                    securityPatch = deviceInfo.getSecurityPatch(),
                    kernelVersion = deviceInfo.getKernelVersion(),
                    buildId = deviceInfo.getBuildId(),
                    buildDisplay = deviceInfo.getBuildDisplay(),
                    bootloader = deviceInfo.getBootloader(),
                    fingerprint = deviceInfo.getFingerprint(),
                )
            }.copy(isLoading = false)
        }
    }
}
