package com.example.deviceinsightpro.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.deviceinsightpro.R

/** 硬件详情：设备/SoC、CPU、内存、存储、显示、电池、传感器等分区展示。 */
@Composable
fun HardwareDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: HardwareDetailViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    if (state.isLoading) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Text(stringResource(R.string.loading), modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.hardware_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        DetailSection(stringResource(R.string.section_device_soc)) {
            InfoRow(stringResource(R.string.label_manufacturer), state.manufacturer.ifEmpty { "—" })
            InfoRow(stringResource(R.string.label_brand), state.brand.ifEmpty { "—" })
            InfoRow(stringResource(R.string.label_device_model), state.deviceModel.ifEmpty { "—" })
            InfoRow(stringResource(R.string.label_soc_processor), state.processorName.ifEmpty { "—" })
        }

        DetailSection(stringResource(R.string.section_soc)) {
            InfoRow(stringResource(R.string.label_model), state.processorName.ifEmpty { "—" })
            InfoRow(stringResource(R.string.label_cores), "${state.cpuCoresCount}")
            if (state.supportedAbis.isNotEmpty()) InfoRow("ABI", state.supportedAbis.joinToString(", "))
            state.cpuInfoMap["Hardware"]?.let { InfoRow("Hardware", it) }
            state.cpuInfoMap["Processor"]?.let { InfoRow("Processor", it) }
            state.coreFreqGovernors.forEachIndexed { i, (freq, gov) ->
                if (freq != "—") InfoRow(stringResource(R.string.label_core_freq, i), freq)
                InfoRow(stringResource(R.string.label_core_governor, i), gov)
            }
        }

        DetailSection(stringResource(R.string.section_memory)) {
            InfoRow(stringResource(R.string.label_total_mem), "${state.ramTotalMb} MB")
            InfoRow(stringResource(R.string.label_used), "${state.ramUsedMb} MB")
            if (state.activityManagerTotalMb > 0) {
                InfoRow(stringResource(R.string.label_system_total_mem), "${state.activityManagerTotalMb} MB")
                InfoRow(stringResource(R.string.label_system_avail_mem), "${state.activityManagerAvailMb} MB")
            }
            if (state.ramCachedMb > 0) InfoRow(stringResource(R.string.label_cached), "${state.ramCachedMb} MB")
            if (state.ramBuffersMb > 0) InfoRow("Buffers", "${state.ramBuffersMb} MB")
            if (state.swapTotalMb > 0) {
                InfoRow(stringResource(R.string.label_swap_total), "${state.swapTotalMb} MB")
                InfoRow(stringResource(R.string.label_swap_free), "${state.swapFreeMb} MB")
            }
        }

        DetailSection(stringResource(R.string.section_storage)) {
            InfoRow(stringResource(R.string.label_total), "%.2f GB".format(state.storageTotalGb))
            InfoRow(stringResource(R.string.label_available), "%.2f GB".format(state.storageAvailGb))
        }

        DetailSection(stringResource(R.string.section_display)) {
            InfoRow(stringResource(R.string.label_resolution_physical), "${state.displayWidth} × ${state.displayHeight}")
            InfoRow(stringResource(R.string.label_density_dpi), "${state.densityDpi}")
            InfoRow(stringResource(R.string.label_density), "%.2f".format(state.density))
            InfoRow("xdpi / ydpi", "%.1f / %.1f".format(state.xdpi, state.ydpi))
            InfoRow(stringResource(R.string.label_refresh_rate), "${state.refreshRateHz} Hz")
            InfoRow(stringResource(R.string.label_size_inch), "%.1f ".format(state.screenSizeInches) + stringResource(R.string.label_inch))
        }

        DetailSection(stringResource(R.string.section_battery)) {
            InfoRow(stringResource(R.string.label_level), "${state.batteryLevel}%")
            if (state.batteryCapacityLevel.isNotEmpty() && state.batteryCapacityLevel != "—") InfoRow(stringResource(R.string.label_capacity_level), state.batteryCapacityLevel)
            InfoRow(stringResource(R.string.label_temp), "%.1f °C".format(state.batteryTempC))
            InfoRow(stringResource(R.string.label_voltage), "%.2f V".format(state.batteryVoltageV))
            if (state.batteryChargeMah >= 0) InfoRow(stringResource(R.string.label_remaining_mah), "${state.batteryChargeMah} mAh")
            InfoRow(stringResource(R.string.label_health), state.batteryHealth)
            InfoRow(stringResource(R.string.label_tech), state.batteryTech)
            InfoRow(stringResource(R.string.label_charging_status), if (state.batteryCharging) stringResource(R.string.value_yes) else stringResource(R.string.value_no))
            if (state.batteryChargingSource.isNotEmpty() && state.batteryChargingSource != "—") InfoRow(stringResource(R.string.label_charging_source), state.batteryChargingSource)
        }

        DetailSection(stringResource(R.string.section_sensors)) {
            InfoRow(stringResource(R.string.label_sensor_count), "${state.sensorCount}")
            state.sensorList.forEach { (name, vendor) -> InfoRow(name, vendor) }
            if (state.sensorCount > 20) InfoRow("…", stringResource(R.string.label_sensors_more, state.sensorCount))
        }

        DetailSection(stringResource(R.string.section_device_id)) {
            InfoRow(stringResource(R.string.label_manufacturer), state.manufacturer)
            InfoRow(stringResource(R.string.label_brand), state.brand)
            InfoRow(stringResource(R.string.label_device), state.device)
            InfoRow(stringResource(R.string.label_board), state.board)
            InfoRow(stringResource(R.string.label_hardware), state.hardware)
        }
    }
}

/** 详情区块：标题 + 卡片内容。 */
@Composable
private fun DetailSection(
    title: String,
    content: @Composable () -> Unit
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardDefaults.shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) { content() }
    }
}

/** 单行键值展示。 */
@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
