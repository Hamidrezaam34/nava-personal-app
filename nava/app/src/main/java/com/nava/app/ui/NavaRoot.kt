package com.nava.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nava.app.ui.screens.*

sealed class Dest(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Dest("home", "خانه", Icons.Filled.Home)
    data object Notes : Dest("notes", "یادداشت‌ها", Icons.Filled.Note)
    data object Tasks : Dest("tasks", "کارها", Icons.Filled.CheckCircle)
    data object Finance : Dest("finance", "مالی", Icons.Filled.AccountBalanceWallet)
    data object Settings : Dest("settings", "تنظیمات", Icons.Filled.Settings)
}

@Composable
fun NavaRoot(vm: NavaViewModel) {
    val settings by vm.settings.collectAsState()
    val unlocked by vm.unlocked.collectAsState()

    if (settings.pinEnabled && !unlocked) {
        PinLockScreen(
            onUnlock = { pin -> vm.tryUnlock(pin) }
        )
        return
    }

    val nav = rememberNavController()
    val items = listOf(Dest.Home, Dest.Notes, Dest.Tasks, Dest.Finance, Dest.Settings)
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by nav.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                items.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            nav.navigate(dest.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController = nav, startDestination = Dest.Home.route, modifier = Modifier.padding(padding)) {
            composable(Dest.Home.route) { HomeScreen(vm) }
            composable(Dest.Notes.route) { NotesScreen(vm) }
            composable(Dest.Tasks.route) { TasksScreen(vm) }
            composable(Dest.Finance.route) { FinanceScreen(vm) }
            composable(Dest.Settings.route) { SettingsScreen(vm) }
        }
    }
}
