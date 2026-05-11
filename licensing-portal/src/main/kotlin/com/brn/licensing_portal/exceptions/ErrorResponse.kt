package com.brn.licensing_portal.exceptions

import java.time.LocalDateTime
import java.util.Date

data class ErrorResponse(
    val timestamp: Date = Date(),
    val status: Int,
    val error: String,
    val message: String?,
    val path: String?
)