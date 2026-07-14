package com.employeetracker.data.model

/**
 * Types of punch actions
 */
enum class PunchType {
    PUNCH_IN,
    PUNCH_OUT
}

/**
 * Status of a punch record
 */
enum class PunchStatus {
    SUCCESS,
    FAILED,
    OUTSIDE_RANGE
}

/**
 * Punch record model representing a punch in/out action
 */
data class PunchRecord(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val employeeId: String = "",
    val punchType: PunchType = PunchType.PUNCH_IN,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distanceFromOffice: Double = 0.0,
    val status: PunchStatus = PunchStatus.SUCCESS,
    val date: String = "" // Format: yyyy-MM-dd
)
