package com.example.deviceinsightpro.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/** 语言偏好键：system=跟随系统，zh=中文，en=英文。 */
const val PREF_LANGUAGE = "app_language"
const val LANGUAGE_SYSTEM = "system"
const val LANGUAGE_ZH = "zh"
const val LANGUAGE_EN = "en"

fun Context.getSavedLanguage(): String =
    getSharedPreferences("app_settings", Context.MODE_PRIVATE).getString(PREF_LANGUAGE, LANGUAGE_SYSTEM) ?: LANGUAGE_SYSTEM

fun Context.setSavedLanguage(value: String) {
    getSharedPreferences("app_settings", Context.MODE_PRIVATE).edit().putString(PREF_LANGUAGE, value).apply()
}

/** 根据保存的选项返回要应用的 Locale；system 时返回 null 表示跟随系统。 */
fun Context.getAppLocale(): Locale? = when (getSavedLanguage()) {
    LANGUAGE_ZH -> Locale.SIMPLIFIED_CHINESE
    LANGUAGE_EN -> Locale.ENGLISH
    else -> null
}

/** 包装 Context，使 Resources 使用指定语言；用于 Application/Activity.attachBaseContext。 */
fun Context.wrapWithLocale(locale: Locale?): Context {
    if (locale == null) return this
    val config = Configuration()
    config.setLocale(locale)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        config.setLocales(LocaleList(locale))
    }
    // 复制其他必要的配置
    val baseConfig = resources.configuration
    config.screenLayout = baseConfig.screenLayout
    config.screenWidthDp = baseConfig.screenWidthDp
    config.screenHeightDp = baseConfig.screenHeightDp
    config.smallestScreenWidthDp = baseConfig.smallestScreenWidthDp
    config.densityDpi = baseConfig.densityDpi
    config.orientation = baseConfig.orientation
    config.uiMode = baseConfig.uiMode
    return createConfigurationContext(config)
}
