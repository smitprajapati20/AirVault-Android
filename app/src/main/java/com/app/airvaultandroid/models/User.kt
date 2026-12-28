package com.app.airvaultandroid.models

enum class Role { ADMIN, CUSTOMER, WAREHOUSE_STAFF }

data class User(
    val name: String,
    val email: String,
    val role: Role,
    val active: Boolean,
    val createdAt: Long,
    val uid: String = ""
)
