package com.nava.app.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nava.app.ui.screens.*

sealed class Dest(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Dest("home", "خانه", Icons.Filled.Home)
    data object Notes : Dest("notes", "یادداشت", Icons.Filled.Note)
    data object Tasks : Dest("tasks", "کارها", Icons.Filled.CheckCircle)
    data object Finance : Dest("finance", "مالی", Icons.Filled.AccountBalanceWallet)
    data object Settings : Dest("settings", "تنظیمات", Icons.Filled.Settings)

    companion object {
        val all = listOf(Home, Notes, Tasks, Finance, Settings)
    }
}

@Composable
fun NavaRoot(vm: NavaViewModel) {
    val settings by vm.settings.collectAsState()
    val unlocked by vm.unlocked.collectAsState()

    if (settings.pinEnabled && !unlocked) {
        PinLockScreen(onUnlock = { pin -> vm.tryUnlock(pin) })
        return
    }

    val nav = rememberNavController()
    val navigate: (String) -> Unit = { route ->
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = { NavaBottomBar(nav, navigate) }
    ) { padding ->
        NavaBackground {
            NavHost(
                navController = nav,
                startDestination = Dest.Home.route,
                modifier = Modifier.padding(padding),
                enterTransition = {
                    fadeIn(animationSpec = tween(220)) + slideInHorizontally(
                        animationSpec = tween(220),
                        initialOffsetX = { it / 14 }
                    )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(180)) + slideOutHorizontally(
                        animationSpec = tween(180),
                        targetOffsetX = { -it / 14 }
                    )
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(220)) + slideInHorizontally(
                        animationSpec = tween(220),
                        initialOffsetX = { -it / 14 }
                    )
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(180)) + slideOutHorizontally(
                        animationSpec = tween(180),
                        targetOffsetX = { it / 14 }
                    )
                }
            ) {
                composable(Dest.Home.route) { HomeScreen(vm, onNavigate = navigate) }
                composable(Dest.Notes.route) { NotesScreen(vm) }
                composable(Dest.Tasks.route) { TasksScreen(vm) }
                composable(Dest.Finance.route) { FinanceScreen(vm) }
                composable(Dest.Settings.route) { SettingsScreen(vm) }
            }
        }
    }
}

@Composable
private fun NavaBottomBar(nav: NavHostController, navigate: (String) -> Unit) {
    val ui = navaUi()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = ui.surface2.copy(alpha = 0.97f),
        shadowElevation = 18.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Dest.all.forEach { dest ->
                val selected = current == dest.route
                val itemShape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(itemShape)
                        .then(
                            if (selected) {
                                Modifier.background(
                                    Brush.linearGradient(
                                        listOf(ui.accent.copy(alpha = 0.24f), ui.glow.copy(alpha = 0.08f))
                                    ),
                                    itemShape
                                )
                            } else {
                                Modifier.background(Color.Transparent, itemShape)
                            }
                        )
                        .clickable(onClickLabel = dest.label) { navigate(dest.route) }
                        .padding(horizontal = 4.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (selected) ui.accent.copy(alpha = 0.18f) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            dest.icon,
                            contentDescription = dest.label,
                            tint = if (selected) ui.accent else ui.muted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        dest.label,
                        color = if (selected) ui.accent else ui.muted,
                        fontSize = 10.sp,
                        fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
