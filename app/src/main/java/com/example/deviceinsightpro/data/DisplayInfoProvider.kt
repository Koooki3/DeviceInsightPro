package com.example.deviceinsightpro.data

import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.content.getSystemService

/**
 * 屏幕信息提供者：分辨率、密度、刷新率、物理尺寸等。
 * 分辨率优先使用 WindowMetrics（API 30+），与系统设置一致。
 */
class DisplayInfoProvider(private val context: Context) {

    private val wm: WindowManager? get() = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager

    fun getDisplayMetrics(): DisplayMetrics {
        val dm = DisplayMetrics()
        wm?.defaultDisplay?.getMetrics(dm)
        return dm
    }

    /**
     * 真实显示区域分辨率（物理像素）。API 30+ 使用 WindowMetrics，与系统设置一致。
     */
    fun getRealDisplayBounds(): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wm != null) {
            try {
                val metrics = wm!!.maximumWindowMetrics
                val bounds = metrics.bounds
                return Pair(bounds.width(), bounds.height())
            } catch (_: Exception) { }
        }
        return try {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm?.defaultDisplay?.getRealMetrics(dm)
            Pair(dm.widthPixels, dm.heightPixels)
        } catch (_: Exception) {
            val dm = getDisplayMetrics()
            Pair(dm.widthPixels, dm.heightPixels)
        }
    }

    fun getWidthPixels(): Int = getRealDisplayBounds().first
    fun getHeightPixels(): Int = getRealDisplayBounds().second
    fun getDensityDpi(): Int = getDisplayMetrics().densityDpi
    fun getDensity(): Float = getDisplayMetrics().density
    fun getScaledDensity(): Float = getDisplayMetrics().scaledDensity

    fun getRefreshRate(): Float {
        return try {
            wm?.defaultDisplay?.refreshRate ?: 0f
        } catch (_: Exception) { 0f }
    }

    /** 物理尺寸（英寸），基于真实分辨率与 xdpi/ydpi */
    fun getScreenSizeInches(): Double {
        val (wpx, hpx) = getRealDisplayBounds()
        val dm = getDisplayMetrics()
        val w = wpx.toDouble() / dm.xdpi
        val h = hpx.toDouble() / dm.ydpi
        return kotlin.math.sqrt(w * w + h * h)
    }

    fun getXdpi(): Float = getDisplayMetrics().xdpi
    fun getYdpi(): Float = getDisplayMetrics().ydpi
}
