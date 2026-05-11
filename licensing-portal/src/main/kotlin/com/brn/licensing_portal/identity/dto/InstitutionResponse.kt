package com.brn.licensing_portal.identity.dto

import io.swagger.v3.oas.annotations.media.Schema

data class InstitutionResponse(

    @Schema(
        description = "Institution unique identifier",
        example = "INST-001"
    )
    val id: String,

    @Schema(
        description = "Institution name",
        example = "Bank of Kigali"
    )
    val name: String,

    @Schema(
        description = "Institution type",
        example = "COMMERCIAL_BANK"
    )
    val institutionType: String,

    @Schema(
        description = "Registration number",
        example = "REG-001"
    )
    val registrationNumber: String,

    @Schema(
        description = "Institution email",
        example = "info@bk.rw"
    )
    val email: String,

    @Schema(
        description = "Institution phone number",
        example = "0788000000"
    )
    val phoneNumber: String,

    @Schema(
        description = "Institution address",
        example = "Kigali Rwanda"
    )
    val address: String
)
