package com.employeetracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.employeetracker.ui.screens.admin.AdminAttendanceScreen
import com.employeetracker.ui.screens.admin.AdminDashboardScreen
import com.employeetracker.ui.screens.admin.AdminSettingsScreen
import com.employeetracker.ui.screens.admin.AdminStaffListScreen
import com.employeetracker.ui.screens.admin.AddStaffScreen
import com.employeetracker.ui.screens.login.LoginScreen
import com.employeetracker.ui.screens.staff.StaffHistoryScreen
import com.employeetracker.ui.screens.staff.StaffHomeScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(
                onAdminLoginSuccess = {
                    navController.navigate(Screen.AdminDashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onStaffLoginSuccess = {
                    navController.navigate(Screen.StaffHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // Staff Screens
        composable(Screen.StaffHome.route) {
            StaffHomeScreen(
                onNavigateToHistory = {
                    navController.navigate(Screen.StaffHistory.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.StaffHistory.route) {
            StaffHistoryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Admin Screens
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onNavigateToAttendance = {
                    navController.navigate(Screen.AdminAttendance.route)
                },
                onNavigateToStaff = {
                    navController.navigate(Screen.AdminStaffList.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.AdminSettings.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminStaffList.route) {
            AdminStaffListScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddStaff = {
                    navController.navigate(Screen.AddStaff.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminAttendance.route) {
            AdminAttendanceScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminSettings.route) {
            AdminSettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AddStaff.route) {
            AddStaffScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onStaffAdded = {
                    navController.popBackStack()
                }
            )
        }
    }
}
