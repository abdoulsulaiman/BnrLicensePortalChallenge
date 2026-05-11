package com.brn.licensing_portal.license.model

import com.brn.licensing_portal.helpers.enums.DocumentType
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "application_documents")
data class ApplicationDocument(

    @Id
    val id: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id")
    val application: LicenseApplication,

    @Enumerated(EnumType.STRING)
    val documentType: DocumentType,

    val fileName: String,

    val fileType: String,

    val filePath: String,

    val fileSize: Long,

    val version: Int,

    val uploadedBy: String,

    val uploadedAt: LocalDateTime = LocalDateTime.now()

    )
