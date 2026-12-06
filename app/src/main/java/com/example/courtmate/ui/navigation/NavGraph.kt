package com.example.courtmate.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.courtmate.ui.admin.*
import com.example.courtmate.ui.auth.*
import com.example.courtmate.ui.customer.*

@Composable
fun CourtMateNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                onNavigateToLogin = { navController.navigate("login") { popUpTo("splash") { inclusive = true } } },
                onNavigateToCustomerDashboard = { navController.navigate("customer_dashboard") { popUpTo("splash") { inclusive = true } } },
                onNavigateToAdminDashboard = { navController.navigate("admin_dashboard") { popUpTo("splash") { inclusive = true } } }
            )
        }
        composable("login") {
            LoginScreen(
                onLoginSuccess = { role ->
                    if (role == "admin") {
                        navController.navigate("admin_dashboard") { popUpTo("login") { inclusive = true } }
                    } else {
                        navController.navigate("customer_dashboard") { popUpTo("login") { inclusive = true } }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                onRegisterSuccess = { role ->
                    if (role == "admin") {
                        navController.navigate("admin_dashboard") { popUpTo("register") { inclusive = true } }
                    } else {
                        navController.navigate("customer_dashboard") { popUpTo("register") { inclusive = true } }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // Customer routes
        composable("customer_dashboard") {
            CustomerDashboardScreen(
                onNavigateToCourtList = { navController.navigate("court_list") },
                onNavigateToCourtDetail = { courtId -> navController.navigate("court_detail/$courtId") },
                onNavigateToHistory = { navController.navigate("booking_history") },
                onNavigateToNotifications = { navController.navigate("customer_notifications") },
                onNavigateToProfile = { navController.navigate("customer_profile") },
                onNavigateToPayment = { bookingId -> navController.navigate("payment/$bookingId") },
                onLogout = { navController.navigate("login") { popUpTo("customer_dashboard") { inclusive = true } } }
            )
        }
        composable("customer_notifications") {
            NotificationScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("court_list") {
            CourtListScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { courtId -> navController.navigate("court_detail/$courtId") }
            )
        }
        composable(
            route = "court_detail/{courtId}",
            arguments = listOf(navArgument("courtId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courtId = backStackEntry.arguments?.getString("courtId") ?: ""
            CourtDetailScreen(
                courtId = courtId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSchedule = { cId -> navController.navigate("schedule_selection/$cId") }
            )
        }
        composable(
            route = "schedule_selection/{courtId}",
            arguments = listOf(navArgument("courtId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courtId = backStackEntry.arguments?.getString("courtId") ?: ""
            ScheduleSelectionScreen(
                courtId = courtId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToConfirmation = { cId, date, slot, price ->
                    navController.navigate("booking_confirmation/$cId/$date/$slot/$price")
                }
            )
        }
        composable(
            route = "booking_confirmation/{courtId}/{date}/{timeSlot}/{price}",
            arguments = listOf(
                navArgument("courtId") { type = NavType.StringType },
                navArgument("date") { type = NavType.StringType },
                navArgument("timeSlot") { type = NavType.StringType },
                navArgument("price") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            val courtId = backStackEntry.arguments?.getString("courtId") ?: ""
            val date = backStackEntry.arguments?.getString("date") ?: ""
            val timeSlot = backStackEntry.arguments?.getString("timeSlot") ?: ""
            val price = backStackEntry.arguments?.getFloat("price")?.toDouble() ?: 0.0

            BookingConfirmationScreen(
                courtId = courtId,
                date = date,
                timeSlot = timeSlot,
                price = price,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPayment = { bookingId -> navController.navigate("payment/$bookingId") }
            )
        }
        composable(
            route = "payment/{bookingId}",
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
            PaymentScreen(
                bookingId = bookingId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToUploadProof = { bId, amt -> navController.navigate("upload_proof/$bId/$amt") }
            )
        }
        composable(
            route = "upload_proof/{bookingId}/{amount}",
            arguments = listOf(
                navArgument("bookingId") { type = NavType.StringType },
                navArgument("amount") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
            val amount = backStackEntry.arguments?.getFloat("amount")?.toDouble() ?: 0.0
            UploadProofScreen(
                bookingId = bookingId,
                amount = amount,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHistory = {
                    navController.navigate("booking_history") {
                        popUpTo("customer_dashboard")
                    }
                }
            )
        }
        composable("booking_history") {
            BookingHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPayment = { bookingId -> navController.navigate("payment/$bookingId") }
            )
        }
        composable("customer_profile") {
            CustomerProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = { navController.navigate("login") { popUpTo("customer_profile") { inclusive = true } } }
            )
        }

        // Admin routes
        composable("admin_dashboard") {
            AdminDashboardScreen(
                onNavigateToManageCourts = { navController.navigate("manage_courts") },
                onNavigateToManageSchedule = { navController.navigate("manage_schedule") },
                onNavigateToBookingList = { navController.navigate("admin_bookings") },
                onNavigateToVerifyPayment = { navController.navigate("verify_payments") },
                onNavigateToRevenueReport = { navController.navigate("revenue_report") },
                onNavigateToCustomerList = { navController.navigate("customer_list") },
                onNavigateToProfile = { navController.navigate("admin_profile") }
            )
        }
        composable("customer_list") {
            CustomerListScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("manage_courts") {
            ManageCourtsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddCourt = { navController.navigate("add_edit_court/none") },
                onNavigateToEditCourt = { courtId -> navController.navigate("add_edit_court/$courtId") }
            )
        }
        composable(
            route = "add_edit_court/{courtId}",
            arguments = listOf(navArgument("courtId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courtId = backStackEntry.arguments?.getString("courtId")
            val actualId = if (courtId == "none") null else courtId
            AddEditCourtScreen(
                courtId = actualId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("manage_schedule") {
            ManageScheduleScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("admin_bookings") {
            AdminBookingListScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("verify_payments") {
            VerifyPaymentScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("revenue_report") {
            RevenueReportScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("admin_profile") {
            AdminProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = { navController.navigate("login") { popUpTo("admin_profile") { inclusive = true } } }
            )
        }
    }
}
