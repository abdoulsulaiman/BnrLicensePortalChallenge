package com.brn.licensing_portal.audit.repository

import com.brn.licensing_portal.audit.model.AuditTrail
import org.springframework.data.jpa.repository.JpaRepository

interface AuditTrailRepository: JpaRepository<AuditTrail, String> {

}