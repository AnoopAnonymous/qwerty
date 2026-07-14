package com.employeetracker.data.repository

import com.employeetracker.data.model.PunchRecord
import com.employeetracker.data.model.PunchType
import com.employeetracker.data.model.Result
import com.employeetracker.data.model.User
import com.employeetracker.data.model.UserRole
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val punchCollection = firestore.collection("punch_records")
    private val userCollection = firestore.collection("users")
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    suspend fun punchIn(
        userId: String,
        userName: String,
        employeeId: String,
        latitude: Double,
        longitude: Double,
        distanceFromOffice: Double
    ): Result<PunchRecord> {
        return try {
            val today = dateFormat.format(Date())
            val existingPunchIn = punchCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", today)
                .whereEqualTo("punchType", PunchType.PUNCH_IN.name)
                .get()
                .await()

            if (!existingPunchIn.isEmpty) {
                return Result.Error("Already punched in today")
            }

            val record = PunchRecord(
                id = UUID.randomUUID().toString(),
                userId = userId,
                userName = userName,
                employeeId = employeeId,
                punchType = PunchType.PUNCH_IN,
                timestamp = System.currentTimeMillis(),
                latitude = latitude,
                longitude = longitude,
                distanceFromOffice = distanceFromOffice,
                date = today
            )

            punchCollection.document(record.id).set(record).await()
            Result.Success(record)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to punch in")
        }
    }

    suspend fun punchOut(
        userId: String,
        userName: String,
        employeeId: String,
        latitude: Double,
        longitude: Double,
        distanceFromOffice: Double
    ): Result<PunchRecord> {
        return try {
            val today = dateFormat.format(Date())
            val existingPunchOut = punchCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", today)
                .whereEqualTo("punchType", PunchType.PUNCH_OUT.name)
                .get()
                .await()

            if (!existingPunchOut.isEmpty) {
                return Result.Error("Already punched out today")
            }

            val record = PunchRecord(
                id = UUID.randomUUID().toString(),
                userId = userId,
                userName = userName,
                employeeId = employeeId,
                punchType = PunchType.PUNCH_OUT,
                timestamp = System.currentTimeMillis(),
                latitude = latitude,
                longitude = longitude,
                distanceFromOffice = distanceFromOffice,
                date = today
            )

            punchCollection.document(record.id).set(record).await()
            Result.Success(record)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to punch out")
        }
    }

    fun getTodayPunches(userId: String): Flow<Result<List<PunchRecord>>> = flow {
        emit(Result.Loading)
        try {
            val today = dateFormat.format(Date())
            val snapshot = punchCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", today)
                .orderBy("timestamp")
                .get()
                .await()

            val records = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PunchRecord::class.java)
            }
            emit(Result.Success(records))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Failed to fetch punches"))
        }
    }

    fun getPunchHistory(userId: String, date: String): Flow<Result<List<PunchRecord>>> = flow {
        emit(Result.Loading)
        try {
            val snapshot = punchCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", date)
                .orderBy("timestamp")
                .get()
                .await()

            val records = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PunchRecord::class.java)
            }
            emit(Result.Success(records))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Failed to fetch history"))
        }
    }

    fun getAllTodayPunches(): Flow<Result<List<PunchRecord>>> = flow {
        emit(Result.Loading)
        try {
            val today = dateFormat.format(Date())
            val snapshot = punchCollection
                .whereEqualTo("date", today)
                .orderBy("timestamp")
                .get()
                .await()

            val records = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PunchRecord::class.java)
            }
            emit(Result.Success(records))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Failed to fetch all punches"))
        }
    }

    fun getAllStaff(): Flow<Result<List<User>>> = flow {
        emit(Result.Loading)
        try {
            val snapshot = userCollection
                .whereEqualTo("role", UserRole.STAFF.name)
                .get()
                .await()

            val users = snapshot.documents.mapNotNull { doc ->
                User(
                    uid = doc.id,
                    email = doc.getString("email") ?: "",
                    name = doc.getString("name") ?: "",
                    employeeId = doc.getString("employeeId") ?: "",
                    role = UserRole.STAFF,
                    createdAt = doc.getLong("createdAt") ?: 0,
                    isActive = doc.getBoolean("isActive") ?: true
                )
            }
            emit(Result.Success(users))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Failed to fetch staff"))
        }
    }

    suspend fun getAttendanceStats(): Result<Map<String, Int>> {
        return try {
            val today = dateFormat.format(Date())
            
            // Get all staff
            val staffSnapshot = userCollection
                .whereEqualTo("role", UserRole.STAFF.name)
                .whereEqualTo("isActive", true)
                .get()
                .await()
            val totalStaff = staffSnapshot.size()

            // Get present staff (those with punch in today)
            val presentSnapshot = punchCollection
                .whereEqualTo("date", today)
                .whereEqualTo("punchType", PunchType.PUNCH_IN.name)
                .get()
                .await()
            val presentToday = presentSnapshot.size()

            // Get on-time (before 9:00 AM)
            val onTimeSnapshot = punchCollection
                .whereEqualTo("date", today)
                .whereEqualTo("punchType", PunchType.PUNCH_IN.name)
                .get()
                .await()
            val onTime = onTimeSnapshot.documents.count { doc ->
                val timestamp = doc.getLong("timestamp") ?: 0
                val hour = java.util.Calendar.getInstance().apply { 
                    timeInMillis = timestamp 
                }.get(java.util.Calendar.HOUR_OF_DAY)
                hour < 9
            }

            Result.Success(mapOf(
                "totalStaff" to totalStaff,
                "presentToday" to presentToday,
                "absentToday" to (totalStaff - presentToday),
                "onTime" to onTime,
                "late" to (presentToday - onTime)
            ))
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to get stats")
        }
    }
}
