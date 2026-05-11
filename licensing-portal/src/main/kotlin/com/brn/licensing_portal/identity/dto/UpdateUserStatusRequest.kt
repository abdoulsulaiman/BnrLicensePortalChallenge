package com.brn.licensing_portal.identity.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull

data class UpdateUserStatusRequest(
    @field:NotNull
    @Schema(
        description = "User account status",
        example = "true"
    )
    val active: Boolean
)
