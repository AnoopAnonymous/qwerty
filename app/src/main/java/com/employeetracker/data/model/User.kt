package com.employeetracker.data.model

/**
 * User roles in the system
 */
enum class UserRole {
    ADMIN,
    STAFF
}

/**
 * User model representing an employee or admin
 */
data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val employeeId: String = "",
    val role: UserRole = UserRole.STAFF,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)
