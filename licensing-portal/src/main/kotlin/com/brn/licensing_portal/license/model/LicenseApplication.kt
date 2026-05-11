package com.brn.licensing_portal.license.model

import com.brn.licensing_portal.helpers.enums.ApplicationStatus
import com.brn.licensing_portal.helpers.enums.LicenseType
import com.brn.licensing_portal.identity.model.Institution
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "applications")
data class LicenseApplication (
    @Id
    val id: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id")
    val institution: Institution,

    @Enumerated(EnumType.STRING)
    val licenseType: LicenseType,

    @Enumerated(EnumType.STRING)
    var status: ApplicationStatus = ApplicationStatus.DRAFT,

    @Column(columnDefinition = "TEXT")
    val description: String,

    val submittedBy: String,

    var reviewerId: String? = null,

    var approverId: String? = null,

    @Version
    val  version:Long,

    val createdAt: LocalDateTime = LocalDateTime.now(),

    val updatedAt: LocalDateTime = LocalDateTime.now(),
)