package com.example.deviceinsightpro.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import java.io.File
import java.io.FileInputStream
import java.io.RandomAccessFile
import java.util.Scanner

/**
 * 提供设备硬件与系统基础信息。
 * 数据来源：Build、/proc/cpuinfo、/proc/meminfo、/sys、ActivityManager、StatFs 等。
 */
class DeviceInfoProvider(private val context: Context) {

    // ---------- 系统 / 设备概览 ----------
    fun getDeviceModel(): String = Build.MODEL ?: "—"
    fun getManufacturer(): String = Build.MANUFACTURER ?: "—"
    fun getBrand(): String = Build.BRAND ?: "—"
    fun getDevice(): String = Build.DEVICE ?: "—"
    fun getProduct(): String = Build.PRODUCT ?: "—"
    fun getBoard(): String = Build.BOARD ?: "—"
    fun getHardware(): String = Build.HARDWARE ?: "—"

    fun getAndroidVersion(): String = Build.VERSION.RELEASE ?: "—"
    fun getApiLevel(): Int = Build.VERSION.SDK_INT
    fun getSecurityPatch(): String = Build.VERSION.SECURITY_PATCH ?: "—"
    fun getBuildId(): String = Build.ID ?: "—"
    fun getBuildDisplay(): String = Build.DISPLAY ?: "—"
    fun getBootloader(): String = Build.BOOTLOADER ?: "—"
    fun getKernelVersion(): String = System.getProperty("os.version") ?: "—"

    fun getFingerprint(): String = Build.FINGERPRINT ?: "—"

    // ---------- CPU 信息（/proc/cpuinfo）----------
    fun getCpuInfoMap(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        try {
            val file = File("/proc/cpuinfo")
            if (!file.canRead()) return map
            Scanner(file).use { scanner ->
                while (scanner.hasNextLine()) {
                    val line = scanner.nextLine()
                    if (line.contains(":")) {
                        val idx = line.indexOf(':')
                        val key = line.substring(0, idx).trim()
                        val value = line.substring(idx + 1).trim()
                        if (key.isNotEmpty() && value.isNotEmpty()) map[key] = value
                    }
                }
            }
        } catch (_: Exception) { }
        return map
    }

    /** SoC/处理器型号：优先 /proc/cpuinfo，多键 fallback 以兼容不同厂商 */
    fun getProcessorName(): String {
        val map = getCpuInfoMap()
        return map["Hardware"]
            ?: map["model name"]
            ?: map["Model"]
            ?: map["Processor"]
            ?: (map["CPU implementer"]?.takeIf { it.isNotBlank() }?.let { impl ->
                map["CPU part"]?.takeIf { it.isNotBlank() }?.let { part -> "ARM $impl/$part" } ?: impl
            })
            ?: Build.HARDWARE
            ?: "—"
    }

    fun getCpuCoresCount(): Int = Runtime.getRuntime().availableProcessors()

    // ---------- CPU 频率（/sys/.../cpufreq）----------
    fun getCpuCurrentFreqKhz(coreIndex: Int): Long {
        val path = "/sys/devices/system/cpu/cpu$coreIndex/cpufreq/scaling_cur_freq"
        return try {
            RandomAccessFile(path, "r").use { it.readLine()?.toLongOrNull() ?: -1L }
        } catch (_: Exception) { -1L }
    }

    fun getCpuMaxFreqKhz(coreIndex: Int): Long {
        val path = "/sys/devices/system/cpu/cpu$coreIndex/cpufreq/cpuinfo_max_freq"
        return try {
            RandomAccessFile(path, "r").use { it.readLine()?.toLongOrNull() ?: -1L }
        } catch (_: Exception) { -1L }
    }

    fun getCpuMinFreqKhz(coreIndex: Int): Long {
        val path = "/sys/devices/system/cpu/cpu$coreIndex/cpufreq/cpuinfo_min_freq"
        return try {
            RandomAccessFile(path, "r").use { it.readLine()?.toLongOrNull() ?: -1L }
        } catch (_: Exception) { -1L }
    }

    fun getGovernor(coreIndex: Int): String {
        val path = "/sys/devices/system/cpu/cpu$coreIndex/cpufreq/scaling_governor"
        return try {
            RandomAccessFile(path, "r").use { it.readLine()?.trim() ?: "—" }
        } catch (_: Exception) { "—" }
    }

    fun getAllCoresCurrentFreqKhz(): List<Long> {
        val list = mutableListOf<Long>()
        for (i in 0 until getCpuCoresCount()) {
            val f = getCpuCurrentFreqKhz(i)
            list.add(if (f > 0) f else 0L)
        }
        return list
    }

    // ---------- /proc/stat 用于 CPU 使用率 ----------
    /** 读取聚合 CPU 行（"cpu " 开头，非 cpu0/cpu1）。使用 BufferedReader 仅读首行，兼容各厂商 ROM。 */
    fun readProcStat(): CpuStat? {
        return try {
            FileInputStream(File("/proc/stat")).use { fis ->
                java.io.BufferedReader(java.io.InputStreamReader(fis)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        val trimmed = line!!.trimStart()
                        // 仅匹配聚合行：以 "cpu " 开头（空格或制表符），排除 cpu0、cpu1 等
                        if (trimmed.startsWith("cpu") && trimmed.length > 3) {
                            val c = trimmed[3]
                            if (c == ' ' || c == '\t') {
                                val parts = trimmed.substring(3).trim().split(Regex("\\s+"))
                                    .mapNotNull { it.toLongOrNull() }
                                if (parts.size >= 4) return CpuStat(
                                    user = parts[0],
                                    nice = parts[1],
                                    system = parts[2],
                                    idle = parts[3],
                                    iowait = parts.getOrNull(4) ?: 0L,
                                    irq = parts.getOrNull(5) ?: 0L,
                                    softirq = parts.getOrNull(6) ?: 0L,
                                    steal = parts.getOrNull(7) ?: 0L,
                                    guest = parts.getOrNull(8) ?: 0L,
                                    guestNice = parts.getOrNull(9) ?: 0L
                                )
                                return null
                            }
                        }
                    }
                }
            }
            null
        } catch (_: Exception) { null }
    }

    data class CpuStat(
        val user: Long, val nice: Long, val system: Long, val idle: Long,
        val iowait: Long, val irq: Long, val softirq: Long,
        val steal: Long = 0L, val guest: Long = 0L, val guestNice: Long = 0L
    ) {
        fun total() = user + nice + system + idle + iowait + irq + softirq + steal + guest + guestNice
        fun idleTotal() = idle + iowait
    }

    // ---------- 内存 /proc/meminfo ----------
    fun getMemInfoMap(): Map<String, Long> {
        val map = mutableMapOf<String, Long>()
        try {
            File("/proc/meminfo").forEachLine { line ->
                val parts = line.split(Regex(":\\s+"), 2)
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val valueStr = parts[1].replace(" kB", "").trim().toLongOrNull() ?: 0L
                    map[key] = valueStr
                }
            }
        } catch (_: Exception) { }
        return map
    }

    fun getTotalRamKb(): Long = getMemInfoMap()["MemTotal"] ?: 0L
    fun getAvailableRamKb(): Long = getMemInfoMap()["MemAvailable"] ?: getMemInfoMap()["MemFree"] ?: 0L
    fun getUsedRamKb(): Long = (getTotalRamKb() - getAvailableRamKb()).coerceAtLeast(0)

    /** Cached（页缓存，可回收）kB */
    fun getMemCachedKb(): Long = getMemInfoMap()["Cached"] ?: 0L
    /** Buffers kB */
    fun getMemBuffersKb(): Long = getMemInfoMap()["Buffers"] ?: 0L
    /** Swap 总 kB */
    fun getSwapTotalKb(): Long = getMemInfoMap()["SwapTotal"] ?: 0L
    /** Swap 可用 kB */
    fun getSwapFreeKb(): Long = getMemInfoMap()["SwapFree"] ?: 0L

    /**
     * 系统报告的内存（与「设置」中显示一致），单位字节。若不可用返回 null。
     */
    fun getActivityManagerMemoryBytes(): Pair<Long, Long>? {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return null
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            Pair(info.totalMem, info.availMem)
        } catch (_: Exception) { null }
    }

    /** 支持的 ABI 列表（如 arm64-v8a, armeabi-v7a） */
    fun getSupportedAbis(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Build.SUPPORTED_ABIS?.toList() ?: emptyList()
        } else emptyList()
    }

    // ---------- 内部存储（一次 StatFs 读出总/可用，减少重复 I/O）----------
    fun getInternalStorageTotalBytes(): Long {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            stat.blockCountLong * stat.blockSizeLong
        } catch (_: Exception) { 0L }
    }

    fun getInternalStorageAvailableBytes(): Long {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            stat.availableBlocksLong * stat.blockSizeLong
        } catch (_: Exception) { 0L }
    }

    /** 一次读取返回总/可用字节，避免同一刷新周期内重复 StatFs */
    fun getInternalStorageSnapshot(): Pair<Long, Long> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.blockCountLong * stat.blockSizeLong
            val avail = stat.availableBlocksLong * stat.blockSizeLong
            Pair(total, avail)
        } catch (_: Exception) { Pair(0L, 0L) }
    }

    fun getInternalStorageUsedBytes(): Long =
        (getInternalStorageTotalBytes() - getInternalStorageAvailableBytes()).coerceAtLeast(0)
}
