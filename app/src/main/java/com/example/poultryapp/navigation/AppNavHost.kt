package com.example.poultryapp.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.poultryapp.ui.*
import com.example.poultryapp.viewmodel.AppViewModel

@Composable
fun AppNavHost(modifier: Modifier = Modifier, viewModel: AppViewModel) {
    val navController = rememberNavController()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val hasUser by viewModel.hasUser.collectAsState()

    val startDestination = if (isLoggedIn) "dashboard" else "login"

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        composable("login") {
            LoginScreen(
                onLogin = { u, p -> viewModel.login(u, p) { navController.navigate("dashboard") { popUpTo("login") { inclusive = true } } } },
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToReset = { navController.navigate("reset-password") },
                hasUser = hasUser
            )
        }
        composable("register") {
            RegisterScreen(
                onRegister = { f, u, p, cp, pin -> viewModel.register(f, u, p, cp, pin) { navController.popBackStack() } },
                onBack = { navController.popBackStack() }
            )
        }
        composable("reset-password") {
            ResetPasswordScreen(
                onReset = { u, pin, p, cp -> viewModel.resetPassword(u, pin, p, cp) { navController.popBackStack() } },
                onBack = { navController.popBackStack() }
            )
        }
        composable("dashboard") {
            DashboardScreen(
                onStartSession = { navController.navigate("start-session") },
                onHistory = { navController.navigate("history") },
                onReports = { navController.navigate("reports") },
                onLogout = { viewModel.logout { navController.navigate("login") { popUpTo("dashboard") { inclusive = true } } } }
            )
        }
        composable("reports") {
            ReportsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("start-session") {
            StartSessionScreen(
                onStart = { viewModel.startSession { id -> navController.navigate("session-screen/$id") { popUpTo("start-session") { inclusive = true } } } },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            "session-screen/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            SessionScreen(
                sessionId = sessionId,
                viewModel = viewModel,
                onAddVehicle = { navController.navigate("start-vehicle/$sessionId") },
                onOpenVehicle = { vehicleId -> navController.navigate("vehicle-entry/$vehicleId") },
                onDone = { navController.navigate("session-summary/$sessionId") { popUpTo("dashboard") { inclusive = false } } },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            "start-vehicle/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            StartVehicleScreen(
                onStart = { vn, bc ->
                    viewModel.addVehicle(sessionId, vn, bc) { vehicleId ->
                        navController.navigate("vehicle-entry/$vehicleId") { popUpTo("start-vehicle/$sessionId") { inclusive = true } }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            "vehicle-entry/{vehicleId}",
            arguments = listOf(navArgument("vehicleId") { type = NavType.LongType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getLong("vehicleId") ?: 0L
            VehicleEntryScreen(
                vehicleId = vehicleId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("history") {
            HistoryScreen(
                viewModel = viewModel,
                onOpenSession = { id, status -> 
                    if (status == "IN_PROGRESS") {
                        navController.navigate("session-screen/$id")
                    } else {
                        navController.navigate("session-summary/$id")
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            "session-summary/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            SessionSummaryScreen(
                sessionId = sessionId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
