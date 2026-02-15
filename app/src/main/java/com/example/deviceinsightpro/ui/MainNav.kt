package com.example.deviceinsightpro.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import com.example.deviceinsightpro.R

/** 底部导航项：route、标题资源、未选/选中图标。 */
sealed class NavRoute(val route: String, val titleResId: Int, val icon: ImageVector, val iconSelected: ImageVector) {
    data object Dashboard : NavRoute("dashboard", R.string.nav_overview, Icons.Outlined.Home, Icons.Filled.Home)
    data object Hardware : NavRoute("hardware", R.string.nav_hardware, Icons.Outlined.Build, Icons.Filled.Build)
    data object System : NavRoute("system", R.string.nav_system, Icons.Outlined.Info, Icons.Filled.Info)
    data object Settings : NavRoute("settings", R.string.nav_settings, Icons.Outlined.Settings, Icons.Filled.Settings)
    data object Privacy : NavRoute("privacy", R.string.nav_privacy, Icons.Outlined.Lock, Icons.Filled.Lock)
}

/** 主导航：Scaffold + 底部栏 + NavHost，保存/恢复页面状态。 */
@Composable
fun MainNav(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val items = listOf(
        NavRoute.Dashboard,
        NavRoute.Hardware,
        NavRoute.System,
        NavRoute.Settings,
        NavRoute.Privacy
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                items.forEach { route ->
                    val selected = currentDestination?.hierarchy?.any { it.route == route.route } == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (selected) route.iconSelected else route.icon,
                                contentDescription = stringResource(route.titleResId)
                            )
                        },
                        label = { Text(stringResource(route.titleResId)) },
                        selected = selected,
                        onClick = {
                            navController.navigate(route.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoute.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoute.Dashboard.route) { DashboardScreen() }
            composable(NavRoute.Hardware.route) { HardwareDetailScreen() }
            composable(NavRoute.System.route) { SystemInfoScreen() }
            composable(NavRoute.Settings.route) { SettingsScreen() }
            composable(NavRoute.Privacy.route) { PrivacyScreen() }
        }
    }
}
