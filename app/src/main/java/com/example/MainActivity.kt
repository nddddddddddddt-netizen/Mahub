package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.database.AppDatabase
import com.example.data.repository.FirestoreRepository
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ModViewModel
import com.example.ui.viewmodel.ModViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = FirestoreRepository()

        setContent {
            MNHubTheme {
                val viewModel: ModViewModel = viewModel(
                    factory = ModViewModelFactory(repository)
                )

                MainScreen(viewModel = viewModel)
            }
        }
    }
}

enum class NavDestination(val label: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Default.Home),
    MODS("المودات", Icons.Default.Extension),
    REQUEST("مطالبة بمود", Icons.Default.PostAdd),
    ADMIN("لوحة التحكم", Icons.Default.AdminPanelSettings),
    NOTIFICATIONS("التنبيهات", Icons.Default.Notifications)
}

@Composable
fun MainScreen(viewModel: ModViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavDestination.HOME.name
    
    val showSecretKeyDialog by viewModel.showSecretKeyDialog.collectAsState()
    val allNotifications by viewModel.allNotifications.collectAsState()
    val userRoleState by viewModel.userRoleState.collectAsState()

    if (showSecretKeyDialog) {
        SecretKeyModalDialog(viewModel = viewModel)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                contentColor = TextPrimary,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavDestination.entries.forEach { destination ->
                    val isSelected = currentRoute == destination.name

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { 
                            navController.navigate(destination.name) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (destination == NavDestination.NOTIFICATIONS && allNotifications.any { !it.isRead }) {
                                        Badge(containerColor = NeonCyan)
                                    } else if (destination == NavDestination.ADMIN && (userRoleState?.role == "OWNER" || userRoleState?.role == "SUPERVISOR")) {
                                        Badge(containerColor = CyberGreen)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                    tint = if (isSelected) NeonCyan else TextSecondary
                                )
                            }
                        },
                        label = {
                            Text(
                                text = destination.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) NeonCyan else TextSecondary
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = ElectricBlueContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestination.HOME.name,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(NavDestination.HOME.name) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToMods = { category ->
                        viewModel.onCategorySelect(category)
                        navController.navigate(NavDestination.MODS.name)
                    },
                    onNavigateToAdmin = { navController.navigate(NavDestination.ADMIN.name) }
                )
            }
            composable(NavDestination.MODS.name) {
                ModsScreen(
                    viewModel = viewModel,
                    onNavigateToAdmin = { navController.navigate(NavDestination.ADMIN.name) }
                )
            }
            composable(NavDestination.REQUEST.name) {
                RequestModScreen(viewModel = viewModel)
            }
            composable(NavDestination.ADMIN.name) {
                AdminPanelScreen(viewModel = viewModel)
            }
            composable(NavDestination.NOTIFICATIONS.name) {
                NotificationsScreen(viewModel = viewModel)
            }
        }
    }
}
