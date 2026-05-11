package com.brn.licensing_portal.identity.dto


import io.swagger.v3.oas.annotations.media.Schema

data class UpdateUserRoleRequest(
    @Schema(
        description = "New user role",
        example = "APPROVER"
    )
    val role: String=""
)
