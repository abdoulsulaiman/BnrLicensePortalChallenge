package com.brn.licensing_portal.license.repository

import com.brn.licensing_portal.license.model.ApplicationDocument
import org.springframework.data.jpa.repository.JpaRepository

interface DocumentRepository: JpaRepository<ApplicationDocument, String> {

    fun findByApplicationId(applicationId: String): List<ApplicationDocument>
}