package com.employeetracker.ui.navigation

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    // Auth screens
    data object Login : Screen("login")
    
    // Staff screens
    data object StaffHome : Screen("staff_home")
    data object StaffHistory : Screen("staff_history")
    
    // Admin screens
    data object AdminDashboard : Screen("admin_dashboard")
    data object AdminStaffList : Screen("admin_staff_list")
    data object AdminAttendance : Screen("admin_attendance")
    data object AdminSettings : Screen("admin_settings")
    data object AddStaff : Screen("add_staff")
}

/**
 * Bottom navigation items for Staff
 */
object StaffNavItem {
    const val PUNCH = 0
    const val HISTORY = 1
}

/**
 * Bottom navigation items for Admin
 */
object AdminNavItem {
    const val DASHBOARD = 0
    const val ATTENDANCE = 1
    const val STAFF = 2
    const val SETTINGS = 3
}
