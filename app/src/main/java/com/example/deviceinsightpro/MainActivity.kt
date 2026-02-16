package com.example.deviceinsightpro

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.deviceinsightpro.ui.MainNav
import com.example.deviceinsightpro.ui.theme.DeviceInsightProTheme
import com.example.deviceinsightpro.util.getAppLocale
import com.example.deviceinsightpro.util.wrapWithLocale
import java.util.Locale

/** 主 Activity：Compose 单 Activity + 底部导航，主题与语言由 [App] 与主题封装。 */
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val locale = newBase.getAppLocale()
        if (locale != null) {
            Locale.setDefault(locale)
        }
        super.attachBaseContext(if (locale != null) newBase.wrapWithLocale(locale) else newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeviceInsightProTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainNav()
                }
            }
        }
    }
}
