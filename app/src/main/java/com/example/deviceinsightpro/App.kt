package com.example.deviceinsightpro

import android.app.Application
import android.content.Context
import com.example.deviceinsightpro.util.getAppLocale
import com.example.deviceinsightpro.util.wrapWithLocale

/** 在应用级别应用语言，使 ViewModel/Provider 中通过 application 调用的 getString() 使用正确语言 */
class App : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base.wrapWithLocale(base.getAppLocale()))
    }
}
