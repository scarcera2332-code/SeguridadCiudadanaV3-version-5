package com.seguridadciudadana.app.domain.repository

import com.seguridadciudadana.app.domain.model.User
import com.seguridadciudadana.app.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

data class UserRecord(
    val user: User,
    val passwordHash: String
)

interface AuthRepository {
    val currentUser: StateFlow<User?>
    val registeredUsers: StateFlow<List<UserRecord>>
    suspend fun login(email: String, password: String, termsAccepted: Boolean): Result<User>
    suspend fun updateUserPassword(email: String, newPassword: String): Result<Unit>
    suspend fun registerUser(name: String, email: String, password: String, role: UserRole): Result<User>
    suspend fun logout()
}
