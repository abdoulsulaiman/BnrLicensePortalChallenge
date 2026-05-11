package com.brn.licensing_portal.identity.dto

import com.brn.licensing_portal.helpers.enums.RoleType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class CreateUserRequest(
    @field:Email
    @field:NotBlank
    @Schema(
        description = "User email address",
        example = "reviewer@nbr.rw"
    )
    val email: String = "",

    @field:NotBlank
    @Schema(
        description = "User password",
        example = "Password@123"
    )
    val password: String = "",

    @field:NotBlank
    @Schema(
        description = "User first name",
        example = "John"
    )
    val firstName: String = "",

    @field:NotBlank
    @Schema(
        description = "User last name",
        example = "Doe"
    )
    val lastName: String = "",

    @Schema(
        description = "User role",
        example = "REVIEWER"
    )
    val role: RoleType,

    @Schema(
        description = "Institution ID for institution users",
        example = "INST-001"
    )
    val institutionId: String? = null

)
