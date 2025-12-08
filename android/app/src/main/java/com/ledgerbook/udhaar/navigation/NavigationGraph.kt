package com.ledgerbook.udhaar.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ledgerbook.udhaar.ui.screens.*

@Composable
fun NavigationGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToAddCustomer = {
                    navController.navigate(Screen.AddCustomer.route)
                },
                onNavigateToCustomerProfile = { contactId ->
                    navController.navigate(Screen.CustomerProfile.createRoute(contactId))
                },
                onNavigateToCamera = {
                    navController.navigate(Screen.Camera.createRoute("home"))
                },
                onNavigateToSpeech = {
                    navController.navigate(Screen.Speech.route)
                },
                onNavigateToReports = {
                    navController.navigate(Screen.Reports.route)
                },
                onNavigateToParties = {
                    navController.navigate(Screen.Parties.route)
                },
                onNavigateToBills = {
                    navController.navigate(Screen.Bills.route)
                },
                onNavigateToItems = {
                    navController.navigate(Screen.Items.route)
                },
                onNavigateToMore = {
                    navController.navigate(Screen.More.route)
                }
            )
        }
        
        composable(Screen.AddCustomer.route) {
            AddCustomerScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCamera = {
                    navController.navigate(Screen.Camera.createRoute("add_customer"))
                }
            )
        }
        
        composable(
            route = Screen.CustomerProfile.route,
            arguments = listOf(navArgument("contactId") { type = NavType.LongType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getLong("contactId") ?: 0L
            CustomerProfileScreen(
                contactId = contactId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddTransaction = { cId ->
                    navController.navigate(Screen.AddTransaction.createRoute(cId))
                }
            )
        }
        
        composable(
            route = Screen.AddTransaction.route,
            arguments = listOf(navArgument("contactId") { type = NavType.LongType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getLong("contactId") ?: 0L
            AddTransactionScreen(
                contactId = contactId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCamera = {
                    navController.navigate(Screen.Camera.createRoute("add_transaction"))
                }
            )
        }
        
        composable(
            route = Screen.Camera.route,
            arguments = listOf(navArgument("returnRoute") { type = NavType.StringType })
        ) { backStackEntry ->
            val returnRoute = backStackEntry.arguments?.getString("returnRoute") ?: "home"
            CameraScreen(
                onNavigateBack = { navController.popBackStack() },
                onPhotoTaken = { uri ->
                    // Handle photo URI
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Speech.route) {
            SpeechScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Reports.route) {
            ReportsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Placeholder screens for bottom navigation
        composable(Screen.Parties.route) {
            PlaceholderScreen(title = "Parties", onNavigateBack = { navController.popBackStack() })
        }
        
        composable(Screen.Bills.route) {
            PlaceholderScreen(title = "Bills", onNavigateBack = { navController.popBackStack() })
        }
        
        composable(Screen.Items.route) {
            PlaceholderScreen(title = "Items", onNavigateBack = { navController.popBackStack() })
        }
        
        composable(Screen.More.route) {
            PlaceholderScreen(title = "More", onNavigateBack = { navController.popBackStack() })
        }
    }
}
