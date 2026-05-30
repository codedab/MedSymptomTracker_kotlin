package com.codedab.medsymptom.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.codedab.medsymptom.ui.screen.*
import com.codedab.medsymptom.ui.theme.MedSymptomTheme
import dagger.hilt.android.AndroidEntryPoint

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Home)
    object Symptoms : Screen("symptoms", "Symptoms", Icons.Default.MonitorHeart)
    object Medications : Screen("medications", "Medications", Icons.Default.Medication)
    object Vitals : Screen("vitals", "Vitals", Icons.Default.Favorite)
    object Reminders : Screen("reminders", "Reminders", Icons.Default.Alarm)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MedSymptomTheme {
                MedTrackerApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedTrackerApp() {
    val navController = rememberNavController()
    val screens = listOf(
        Screen.Dashboard, Screen.Symptoms, Screen.Medications,
        Screen.Vitals, Screen.Reminders
    )

    Scaffold(
        bottomBar = { BottomNavBar(navController, screens) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen() }
            composable(Screen.Symptoms.route) { SymptomScreen() }
            composable(Screen.Medications.route) { MedicationScreen() }
            composable(Screen.Vitals.route) { VitalScreen() }
            composable(Screen.Reminders.route) { ReminderScreen() }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController, screens: List<Screen>) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        screens.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.label) },
                label = { Text(screen.label) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
