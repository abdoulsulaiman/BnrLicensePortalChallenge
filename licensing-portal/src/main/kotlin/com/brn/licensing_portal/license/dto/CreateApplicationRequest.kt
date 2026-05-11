package com.brn.licensing_portal.license.dto

import com.brn.licensing_portal.helpers.enums.LicenseType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

data class CreateApplicationRequest(
    @field:NotBlank
    @Schema(example = "INST-001")
    val institutionId: String = ""
    ,
    @Schema(example = "COMMERCIAL_BANK")
    val licenseType: String = LicenseType.COMMERCIAL_BANK.name,
    @field:NotBlank
    @Schema(example = "Application for commercial banking license")
    val description: String = ""
)
