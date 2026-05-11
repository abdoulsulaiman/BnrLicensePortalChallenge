package com.brn.licensing_portal.license.dto

import com.brn.licensing_portal.helpers.enums.DocumentType
import java.time.LocalDateTime

data class DocumentResponse(
    val id: String,
    val documentType: DocumentType,
    val fileName: String,
    val fileType: String,
    val fileSize: Long,
    val version: Int,
    val uploadedAt: String
)
