package com.brn.licensing_portal.audit.service


import com.brn.licensing_portal.audit.model.AuditTrail
import com.brn.licensing_portal.audit.repository.AuditTrailRepository
import com.brn.licensing_portal.exceptions.BadRequestExceptionHandler

import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AuditService(
    private val auditTrailRepository: AuditTrailRepository
) {

     fun log(
        entityType: String,
        entityId: String,
        action: String,
        performedBy: String,
        previousState: String?,
        newState: String?,
        description: String?
    ) {

        val auditTrail = AuditTrail(
            id = UUID.randomUUID().toString(),
            entityType = entityType,
            entityId = entityId,
            action = action,
            performedBy = performedBy,
            previousState = previousState,
            newState = newState,
            description = description
        )

        auditTrailRepository.save(auditTrail)
    }

        fun getInstitutionById(
            id: String
        ): AuditTrail {

            val auditTrail = auditTrailRepository.findById(id)
                .orElseThrow {
                    BadRequestExceptionHandler(
                        "Institution not found"
                    )
                }

            return mapToResponse(auditTrail)
        }

        fun getAllAuditTrails():
                List<AuditTrail> {

            return auditTrailRepository.findAll()
                .map {
                    mapToResponse(it)
                }
        }

        private fun mapToResponse(
            audit: AuditTrail
        ): AuditTrail {
            return audit
    }
}