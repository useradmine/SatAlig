package com.example.satalignsolutions.domain.repository

import com.example.satalignsolutions.data.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user authentication and profile
 */
interface AuthRepository {
    suspend fun register(email: String, password: String, name: String): Result<User>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun isUserAuthenticated(): Boolean
    fun getCurrentUser(): Flow<User?>
    suspend fun updateUser(user: User): Result<Unit>
}