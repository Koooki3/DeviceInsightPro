**[English](README.md)** | 中文

# Device Insight Pro

一款类 CPU-Z 的 Android 设备与系统信息应用，使用 Kotlin + Jetpack Compose 构建，界面简洁、数据本地读取、支持中英切换。

## 功能概览

- **概览**：设备型号、品牌、SoC、内存/存储/电池使用情况、屏幕分辨率与刷新率；支持定时刷新。
- **硬件详情**：CPU 核心与频率、内存明细（含 Cached/Buffers/Swap）、存储、显示（密度/DPI/物理尺寸）、电池（健康/充电来源/容量等级/电压/mAh）、传感器列表、设备/主板/硬件标识。
- **系统信息**：Android 版本、API 级别、安全补丁、内核版本、Build ID、Bootloader、指纹等。
- **设置**：语言切换（中文 / English / 跟随系统），切换后立即生效。
- **隐私**：应用说明与隐私策略展示。

数据均从系统 API、`/proc`、`/sys` 等本地读取，不收集、不上传用户数据。

## 技术栈

- **语言**：Kotlin 2.0
- **UI**：Jetpack Compose + Material 3
- **架构**：单 Activity + 底部导航，ViewModel + StateFlow，数据层 Provider（DeviceInfo / Battery / Display / Sensor）
- **最低/目标 SDK**：minSdk 36 / targetSdk 36（可在 `build.gradle.kts` 中修改）

## 环境要求

- Android Studio 或兼容 IDE
- JDK 11+
- Android SDK（含 API 36）

## 构建与运行

```bash
# 克隆仓库
git clone https://github.com/Koooki3/DeviceInsightPro.git
cd DeviceInsightPro

# 调试构建并安装到设备
./gradlew installDebug
```

或在 Android Studio 中打开项目，连接设备后点击 Run。

- **Debug 包**：`./gradlew assembleDebug`，输出在 `app/build/outputs/apk/debug/`
- **Release 包**：`./gradlew assembleRelease`（需配置签名）

## 项目结构（简要）

```
app/src/main/
├── java/.../deviceinsightpro/
│   ├── App.kt                    # Application，应用级语言
│   ├── MainActivity.kt           # 单 Activity
│   ├── data/                    # 数据提供者
│   │   ├── DeviceInfoProvider.kt
│   │   ├── BatteryInfoProvider.kt
│   │   ├── DisplayInfoProvider.kt
│   │   └── SensorInfoProvider.kt
│   ├── ui/                      # 界面与 ViewModel
│   │   ├── MainNav.kt
│   │   ├── DashboardScreen.kt / DashboardViewModel.kt
│   │   ├── HardwareDetailScreen.kt / HardwareDetailViewModel.kt
│   │   ├── SystemInfoScreen.kt / SystemInfoViewModel.kt
│   │   ├── SettingsScreen.kt / PrivacyScreen.kt
│   │   └── theme/
│   └── util/
│       └── LocaleHelper.kt       # 语言偏好与 Context 包装
└── res/
    ├── values/strings.xml        # 英文
    └── values-zh/strings.xml     # 中文
```

## 许可证

本项目采用 [MIT License](LICENSE) 开源。  
Copyright (c) 2026 Koooki3
