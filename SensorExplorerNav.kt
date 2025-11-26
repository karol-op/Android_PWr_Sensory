package com.example.sensorexplorer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.sensorexplorer.screens.*


@Composable
fun SensorExplorerNav() {
    val navController = rememberNavController()

    //lista ekranów do nawigacji dolnej
    val items = listOf(
        Screen.Accelerometer,
        Screen.Light,
        Screen.Gyroscope
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                //unikaj wielokrotnego stackowania tego samego ekranu
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        //graf nawigacji
        NavHost(
            navController = navController,
            startDestination = Screen.Accelerometer.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Accelerometer.route) { AccelerometerScreen() }
            composable(Screen.Light.route) { LightScreen() }
            composable(Screen.Gyroscope.route) { GyroscopeScreen() }
        }
    }
}

// class definiująca ekrany aplikacji
sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Accelerometer : Screen("accelerometer", "Akcelerometr", Icons.Default.Settings)
    object Light : Screen("light", "Światło", Icons.Default.Star)
    object Gyroscope : Screen("gyroscope", "Żyroskop", Icons.Default.Refresh)
}
