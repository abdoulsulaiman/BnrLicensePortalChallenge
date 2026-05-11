package com.brn.licensing_portal.license.dto

import com.brn.licensing_portal.helpers.enums.ApplicationStatus
import com.brn.licensing_portal.helpers.enums.LicenseType
import java.time.LocalDateTime

data class ApplicationResponse(

    val id: String,
    val institutionId: String,
    val licenseType: LicenseType,
    val status: ApplicationStatus,
    val description: String,
    val submittedBy: String,
    val reviewerId: String?,
    val approverId: String?,
    val createdAt: String
)
