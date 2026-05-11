package com.brn.licensing_portal.identity.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class CreateInstitutionRequest(
    @field:NotBlank
    @Schema(
        description = "Institution name",
        example = "Bank of Kigali"
    )
    val name: String = "",

    @field:NotBlank
    @Schema(
        description = "Institution type",
        example = "COMMERCIAL_BANK"
    )
    val institutionType: String = "",

    @field:Email
    @field:NotBlank
    @Schema(
        description = "Institution email",
        example = "info@bk.rw"
    )
    val email: String = "",

    @field:NotBlank
    @Schema(
        description = "Institution phone number",
        example = "0788000000"
    )
    val phoneNumber: String = "",

    @field:NotBlank
    @Schema(
        description = "Institution address",
        example = "Kigali Rwanda"
    )
    val address: String = "",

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



)
