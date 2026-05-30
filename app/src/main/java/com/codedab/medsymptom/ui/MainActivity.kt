package com.codedab.medsymptom.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.codedab.medsymptom.ui.screen.DashboardScreen
import com.codedab.medsymptom.ui.screen.MedicationScreen
import com.codedab.medsymptom.ui.screen.ReminderScreen
import com.codedab.medsymptom.ui.screen.SymptomScreen
import com.codedab.medsymptom.ui.screen.VitalScreen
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
                medTrackerApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun medTrackerApp() {
    val navController = rememberNavController()
    val screens =
        listOf(
            Screen.Dashboard,
            Screen.Symptoms,
            Screen.Medications,
            Screen.Vitals,
            Screen.Reminders,
        )

    Scaffold(
        bottomBar = { bottomNavBar(navController, screens) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding),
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
fun bottomNavBar(
    navController: NavController,
    screens: List<Screen>,
) {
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
                },
            )
        }
    }
}
