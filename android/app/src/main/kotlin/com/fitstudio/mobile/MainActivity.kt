package com.fitstudio.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitStudioTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = ClubBg) {
                    val nav = rememberNavController()
                    NavHost(navController = nav, startDestination = "home") {
                        composable("home") { HomeScreen(nav) }
                        composable("clients") { ClientsScreen(nav) }
                        composable("client/{id}") { entry ->
                            ClientDetailScreen(nav, entry.arguments?.getString("id")?.toIntOrNull() ?: 0)
                        }
                        composable("client/edit/{id}") { entry ->
                            ClientFormScreen(nav, entry.arguments?.getString("id")?.toIntOrNull() ?: 0)
                        }
                        composable("classes") { ClassesScreen(nav) }
                        composable("class/{id}") { entry ->
                            ClassDetailScreen(nav, entry.arguments?.getString("id")?.toIntOrNull() ?: 0)
                        }
                        composable("class/edit/{id}") { entry ->
                            ClassFormScreen(nav, entry.arguments?.getString("id")?.toIntOrNull() ?: 0)
                        }
                    }
                }
            }
        }
    }
}
