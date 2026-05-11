package com.brn.licensing_portal.audit.model


import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "audit_trails")
data class AuditTrail(

    @Id
    val id: String,

    @Column(nullable = false)
    val entityType: String,

    @Column(nullable = false)
    val entityId: String,

    @Column(nullable = false)
    val action: String,

    @Column(nullable = false)
    val performedBy: String,

    @Column(columnDefinition = "TEXT")
    val previousState: String? = null,

    @Column(columnDefinition = "TEXT")
    val newState: String? = null,

    @Column(columnDefinition = "TEXT")
    val description: String? = null,

    val createdAt: LocalDateTime = LocalDateTime.now()
)