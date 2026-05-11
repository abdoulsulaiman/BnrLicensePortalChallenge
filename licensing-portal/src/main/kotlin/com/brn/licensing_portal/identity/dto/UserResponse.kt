package com.brn.licensing_portal.identity.dto

import io.swagger.v3.oas.annotations.media.Schema

data class UserResponse(

    @Schema(
        description = "User unique identifier",
        example = "USER-001"
    )
    val id: String,

    @Schema(
        description = "User email",
        example = "admin@nbr.rw"
    )
    val email: String,

    @Schema(
        description = "User first name",
        example = "John"
    )
    val firstName: String,

    @Schema(
        description = "User last name",
        example = "Doe"
    )
    val lastName: String,

    @Schema(
        description = "User role",
        example = "ADMIN"
    )
    val role: String,

    @Schema(
        description = "User active status",
        example = "true"
    )
    val active: Boolean,

    @Schema(
        description = "Institution ID",
        example = "INST-001"
    )
    val institutionId: String?

)


data class UserDataResponse(
    @Schema(
        description = "User unique identifier",
        example = "USER-001"
    )
    val id: String,

    @Schema(
        description = "User email",
        example = "admin@nbr.rw"
    )
    val email: String,

    @Schema(
        description = "User first name",
        example = "John"
    )
    val firstName: String,

    @Schema(
        description = "User last name",
        example = "Doe"
    )
    val lastName: String,

    @Schema(
        description = "User role",
        example = "ADMIN"
    )
    val role: String,

    @Schema(
        description = "User active status",
        example = "true"
    )
    val active: Boolean,

    @Schema(
        description = "Institution ID",
        example = "INST-001"
    )
    val institutionId: InstitutionUserResponse?
)

data class InstitutionUserResponse(
    val id: String,
    val email: String,
    val phoneNumber: String,
    val institutionName: String
)