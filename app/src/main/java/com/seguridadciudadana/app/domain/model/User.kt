package com.seguridadciudadana.app.domain.model

enum class UserRole {
    CITIZEN,
    ADMIN
}

data class User(
    val email: String,
    val name: String,
    val role: UserRole
)
