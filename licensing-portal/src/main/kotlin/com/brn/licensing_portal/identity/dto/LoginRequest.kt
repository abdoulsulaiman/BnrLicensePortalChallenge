package com.brn.licensing_portal.identity.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:Email
    @field:NotBlank
    @Schema(
        description = "User email address",
        example = "admin@nbr.rw"
    )
    val email: String="",

    @field:NotBlank
    @Schema(
        description = "User password",
        example = "Password@123"
    )
    val password: String=""
)
