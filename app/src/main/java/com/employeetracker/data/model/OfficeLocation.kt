package com.employeetracker.data.model

/**
 * Office location model for geofencing
 */
data class OfficeLocation(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val radius: Double = 100.0, // Default radius in meters
    val address: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
