package com.employeetracker.data.repository

import com.employeetracker.data.model.Result
import com.employeetracker.data.model.User
import com.employeetracker.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    
    val currentUser: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            if (user != null) {
                trySend(auth.currentUser?.uid?.let { getUserById(it) })
            } else {
                trySend(null)
            }
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("User not found")
            val user = getUserById(uid)
            if (user != null) {
                Result.Success(user)
            } else {
                firebaseAuth.signOut()
                Result.Error("User data not found")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Login failed")
        }
    }

    suspend fun getUserById(uid: String): User? {
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            if (doc.exists()) {
                User(
                    uid = doc.id,
                    email = doc.getString("email") ?: "",
                    name = doc.getString("name") ?: "",
                    employeeId = doc.getString("employeeId") ?: "",
                    role = UserRole.valueOf(doc.getString("role") ?: "STAFF"),
                    createdAt = doc.getLong("createdAt") ?: 0,
                    isActive = doc.getBoolean("isActive") ?: true
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createUser(
        email: String,
        password: String,
        name: String,
        employeeId: String,
        role: UserRole
    ): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("Failed to create user")
            
            val user = User(
                uid = uid,
                email = email,
                name = name,
                employeeId = employeeId,
                role = role
            )
            
            firestore.collection("users").document(uid).set(user).await()
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to create user")
        }
    }

    suspend fun deleteUser(uid: String): Result<Unit> {
        return try {
            firestore.collection("users").document(uid).delete().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to delete user")
        }
    }

    fun logout() {
        firebaseAuth.signOut()
    }

    fun isLoggedIn(): Boolean = firebaseAuth.currentUser != null

    fun getCurrentUserId(): String? = firebaseAuth.currentUser?.uid
}
