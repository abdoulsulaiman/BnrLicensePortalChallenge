package com.brn.licensing_portal.identity.dto

import com.brn.licensing_portal.helpers.enums.RoleType
import io.swagger.v3.oas.annotations.media.Schema


data class UserProfileResponse(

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
        example = "System"
    )
    val firstName: String,

    @Schema(
        description = "User last name",
        example = "Administrator"
    )
    val lastName: String,

    @Schema(
        description = "User role",
        example = "ADMIN"
    )
    val role: String,

    @Schema(
        description = "Institution name",
        example = "Bank of Kigali"
    )
    val institutionName: String?,
    val institutionId: String?,
    val roleId:String
)