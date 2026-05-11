package com.brn.licensing_portal.license.dto

import jakarta.validation.constraints.NotBlank

data class ReviewApplicationRequest(
    @field:NotBlank
    val comments: String = ""
)
