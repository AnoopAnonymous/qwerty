package com.employeetracker.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.employeetracker.data.model.LocationState
import com.employeetracker.data.model.OfficeLocation
import com.employeetracker.data.model.Result
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Singleton
class LocationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    
    private val locationCollection = firestore.collection("office_location")

    private var officeLocation: OfficeLocation? = null
    private var officeLocationLoadAttempted = false

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Result<LocationState> {
        if (!hasLocationPermission()) {
            return Result.Error("Location permission not granted")
        }

        return try {
            val location = fusedLocationClient.lastLocation.await()
            if (location != null) {
                val state = calculateLocationState(location)
                Result.Success(state)
            } else {
                Result.Error("Unable to get current location")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to get location")
        }
    }

    @SuppressLint("MissingPermission")
    fun getLocationUpdates(): Flow<LocationState> = callbackFlow {
        if (!hasLocationPermission()) {
            trySend(LocationState())
            close()
            return@callbackFlow
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L // Update every 5 seconds
        ).apply {
            setMinUpdateIntervalMillis(3000L)
            setWaitForAccurateLocation(false)
        }.build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    val state = calculateLocationState(location)
                    trySend(state)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )

        awaitClose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    private fun calculateLocationState(location: Location): LocationState {
        val office = officeLocation ?: return LocationState(
            latitude = location.latitude,
            longitude = location.longitude,
            isLocationAvailable = true,
            lastUpdated = System.currentTimeMillis()
        )

        val distance = calculateDistance(
            location.latitude,
            location.longitude,
            office.latitude,
            office.longitude
        )

        return LocationState(
            latitude = location.latitude,
            longitude = location.longitude,
            distanceFromOffice = distance,
            isWithinRange = distance <= office.radius,
            isLocationAvailable = true,
            lastUpdated = System.currentTimeMillis()
        )
    }

    /**
     * Calculate distance between two coordinates using Haversine formula
     * @return distance in meters
     */
    private fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val earthRadius = 6371000.0 // meters

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }

    suspend fun getOfficeLocation(): Result<OfficeLocation> {
        if (officeLocation != null) {
            return Result.Success(officeLocation!!)
        }

        return try {
            val docs = locationCollection.limit(1).get().await()
            if (!docs.isEmpty) {
                val doc = docs.documents.first()
                val location = OfficeLocation(
                    latitude = doc.getDouble("latitude") ?: 0.0,
                    longitude = doc.getDouble("longitude") ?: 0.0,
                    radius = doc.getDouble("radius") ?: 100.0,
                    address = doc.getString("address") ?: "",
                    updatedAt = doc.getLong("updatedAt") ?: 0
                )
                officeLocation = location
                Result.Success(location)
            } else {
                // Default office location (can be changed by admin)
                val defaultLocation = OfficeLocation(
                    latitude = 37.7749, // San Francisco (example)
                    longitude = -122.4194,
                    radius = 100.0,
                    address = "Default Office Location"
                )
                officeLocation = defaultLocation
                Result.Success(defaultLocation)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to get office location")
        }
    }

    suspend fun updateOfficeLocation(location: OfficeLocation): Result<Unit> {
        return try {
            val data = hashMapOf(
                "latitude" to location.latitude,
                "longitude" to location.longitude,
                "radius" to location.radius,
                "address" to location.address,
                "updatedAt" to System.currentTimeMillis()
            )
            locationCollection.document("main_office").set(data).await()
            officeLocation = location
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to update office location")
        }
    }

    fun isWithinOfficeRange(distance: Double): Boolean {
        return officeLocation?.let { distance <= it.radius } ?: false
    }

    fun getCurrentOfficeLocation(): OfficeLocation? = officeLocation
}
