package com.brn.licensing_portal.license.repository

import com.brn.licensing_portal.license.model.LicenseApplication
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import java.util.*


interface LicenseApplicationRepository:
    JpaRepository<LicenseApplication, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM LicenseApplication l WHERE l.id = :id")
    fun findLocked(id: String?): Optional<LicenseApplication?>?

    fun findTopByInstitutionIdOrderByVersionDesc(institutionId: String): LicenseApplication?
}