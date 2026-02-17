package com.example.satalignsolutions.data.repository

import com.example.satalignsolutions.data.local.DataStoreManager
import com.example.satalignsolutions.data.local.dao.UserDao
import com.example.satalignsolutions.data.model.User
import com.example.satalignsolutions.data.model.toEntity
import com.example.satalignsolutions.data.model.toModel
import com.example.satalignsolutions.domain.repository.AuthRepository
import com.example.satalignsolutions.util.EmailValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AuthRepository using Room Database
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val dataStore: DataStoreManager
) : AuthRepository {

    override suspend fun register(
        email: String,
        password: String,
        name: String
    ): Result<User> {
        // Validate email format
        val emailValidation = EmailValidator.validateEmail(email)
        if (!emailValidation.isValid) {
            return Result.failure(Exception(emailValidation.errorMessage))
        }

        // Validate password length
        if (password.length < 6) {
            return Result.failure(Exception("Le mot de passe doit contenir au moins 6 caractères"))
        }

        // Validate name is not empty
        if (name.isBlank()) {
            return Result.failure(Exception("Le nom est requis"))
        }

        // Check if user already exists
        if (userDao.isEmailExists(email)) {
            return Result.failure(Exception("Un compte existe déjà avec cet email"))
        }

        // Create new user
        val userId = UUID.randomUUID().toString()
        val user = User(
            id = userId,
            email = email,
            name = name
        )

        return try {
            // Save to Room database
            userDao.insertUser(user.toEntity(password))

            // Save session to DataStore
            dataStore.saveUserSession(userId, email, name)

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de l'inscription: ${e.message}"))
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        // Validate email format
        if (email.isBlank()) {
            return Result.failure(Exception("L'email est requis"))
        }

        // Validate password
        if (password.isBlank()) {
            return Result.failure(Exception("Le mot de passe est requis"))
        }

        // Authenticate user
        val hashedPassword = password.toHash()
        val userEntity = userDao.authenticateUser(email, hashedPassword)

        return if (userEntity != null) {
            val user = userEntity.toModel()

            // Save session
            dataStore.saveUserSession(user.id, user.email, user.name)

            Result.success(user)
        } else {
            Result.failure(Exception("Email ou mot de passe incorrect"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            dataStore.clearUserSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isUserAuthenticated(): Boolean {
        return dataStore.isLoggedIn.first()
    }

    override fun getCurrentUser(): Flow<User?> {
        return dataStore.userId.map { userId ->
            userId?.let { id ->
                userDao.getUserById(id)?.toModel()
            }
        }
    }

    override suspend fun updateUser(user: User): Result<Unit> {
        return try {
            // Get existing user to preserve password
            val existingUser = userDao.getUserById(user.id)
                ?: return Result.failure(Exception("Utilisateur non trouvé"))

            // Update user with existing password
            val updatedEntity = user.toEntity(existingUser.password)
            userDao.updateUser(updatedEntity)

            // Update session
            dataStore.saveUserSession(user.id, user.email, user.name)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Hash password using SHA-256
     */
    private fun String.toHash(): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(toByteArray())
            .fold(StringBuilder()) { sb, it -> sb.append("%02x".format(it)) }
            .toString()
    }
}
