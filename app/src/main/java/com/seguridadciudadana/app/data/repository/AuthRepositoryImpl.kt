package com.seguridadciudadana.app.data.repository

import com.seguridadciudadana.app.domain.model.User
import com.seguridadciudadana.app.domain.model.UserRole
import com.seguridadciudadana.app.domain.repository.AuthRepository
import com.seguridadciudadana.app.domain.repository.UserRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AuthRepositoryImpl(context: android.content.Context) : AuthRepository {
    private val preferences = context.getSharedPreferences("accounts", android.content.Context.MODE_PRIVATE)
    private fun hash(password: String, salt: ByteArray): ByteArray = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
        .generateSecret(javax.crypto.spec.PBEKeySpec(password.toCharArray(), salt, 120000, 256)).encoded
    private fun encode(password: String): String {
        val salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
        return android.util.Base64.encodeToString(salt, 2) + ":" + android.util.Base64.encodeToString(hash(password, salt), 2)
    }
    private fun matches(password: String, stored: String): Boolean = runCatching {
        val parts = stored.split(":")
        java.security.MessageDigest.isEqual(hash(password, android.util.Base64.decode(parts[0], 2)), android.util.Base64.decode(parts[1], 2))
    }.getOrDefault(false)
    private fun persist() {
        val array = org.json.JSONArray()
        _registeredUsers.value.forEach { record ->
            array.put(org.json.JSONObject().put("email", record.user.email).put("name", record.user.name)
                .put("role", record.user.role.name).put("hash", record.passwordHash))
        }
        preferences.edit().putString("users", array.toString()).apply()
    }


    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _registeredUsers = MutableStateFlow<List<UserRecord>>(
        listOf(
            UserRecord(
                user = User("ciudadano@gmail.com", "Ciudadano Registrado", UserRole.CITIZEN),
                passwordHash = encode("123456")
            ),
            UserRecord(
                user = User("admin@gmail.com", "Administrador Municipal", UserRole.ADMIN),
                passwordHash = encode("admin123")
            )
        )
    )
    override val registeredUsers: StateFlow<List<UserRecord>> = _registeredUsers.asStateFlow()

    init {
        preferences.getString("users", null)?.let { saved ->
            val array = org.json.JSONArray(saved)
            _registeredUsers.value = (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                UserRecord(User(item.getString("email"), item.getString("name"), UserRole.valueOf(item.getString("role"))), item.getString("hash"))
            }
        }
    }

    override suspend fun login(
        email: String,
        password: String,
        termsAccepted: Boolean
    ): Result<User> {
        if (!termsAccepted) {
            return Result.failure(IllegalArgumentException("Debes aceptar los Términos y Condiciones."))
        }

        val cleanEmail = email.trim().lowercase()
        val record = _registeredUsers.value.find { it.user.email == cleanEmail }

        if (record != null && matches(password, record.passwordHash)) {
            _currentUser.value = record.user
            return Result.success(record.user)
        }

        return Result.failure(IllegalArgumentException("Credenciales inválidas o contraseña incorrecta."))
    }

    override suspend fun updateUserPassword(email: String, newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres."))
        }
        val cleanEmail = email.trim().lowercase()
        var updated = false
        _registeredUsers.update { list ->
            list.map { record ->
                if (record.user.email == cleanEmail) {
                    updated = true
                    record.copy(passwordHash = encode(newPassword))
                } else {
                    record
                }
            }
        }
        if (updated) persist()
        return if (updated) Result.success(Unit) else Result.failure(IllegalArgumentException("Usuario no encontrado."))
    }

    override suspend fun registerUser(
        name: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<User> {
        if (name.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Ingresa un nombre, un correo válido y una contraseña de al menos 6 caracteres."))
        }
        val cleanEmail = email.trim().lowercase()
        if (_registeredUsers.value.any { it.user.email == cleanEmail }) {
            return Result.failure(IllegalArgumentException("El correo ya está registrado."))
        }
        val newUser = User(cleanEmail, name.trim(), role)
        val newRecord = UserRecord(newUser, encode(password))
        _registeredUsers.update { it + newRecord }
        persist()
        return Result.success(newUser)
    }

    override suspend fun logout() {
        _currentUser.value = null
    }
}
