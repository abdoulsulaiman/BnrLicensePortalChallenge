package com.brn.licensing_portal.identity.dto


import java.io.Serializable

data class LoginResponse(
    val accessToken: String,
    val type: String = "Bearer",
    val user:UserDetails? = null
): Serializable

data class UserDetails(
    val id: String,
    val email: String,
    val role: String,
    val active: Boolean,
    val institutionId: String?,
    val institutionName: String?,
)