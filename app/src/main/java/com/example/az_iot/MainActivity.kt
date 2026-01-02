package com.example.az_iot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.az_iot.ui.theme.Az_IoTTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Az_IoTTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen(navController = navController)
                    }
                    composable("register") {
                        RegisterScreen(navController = navController)
                    }
                    composable("dashboard") {
                        DashboardScreen(navController = navController)
                    }
                    composable("profile") {
                        val userId = FirebaseAuth.getInstance().currentUser?.uid
                        if (userId != null) {
                            ProfileScreen(navController = navController, userId = userId)
                        }
                    }
                    composable("createUser") {
                        CreateUserScreen(navController = navController)
                    }
                    composable("userList") {
                        UserListScreen(navController = navController)
                    }
                    composable("monitorearBodega") {
                        MonitorearBodegaScreen(navController = navController)
                    }
                    composable("products") {
                        ProductosScreen(navController = navController)
                    }
                    composable("productDetail") {
                        ProductDetailScreen(navController = navController)
                    }
                }
            }
        }
    }
}
