package com.employeetracker.data.model

/**
 * Represents the current location state
 */
data class LocationState(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distanceFromOffice: Double = -1.0, // -1 means not calculated
    val isWithinRange: Boolean = false,
    val isLocationAvailable: Boolean = false,
    val lastUpdated: Long = 0
)
