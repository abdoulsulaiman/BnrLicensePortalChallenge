package com.brn.licensing_portal.identity.repository

import com.brn.licensing_portal.identity.model.Institution
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InstitutionRepository:JpaRepository<Institution, String> {

    fun findByName(institutionName: String): Institution?

    fun existsByRegistrationNumber(
        registrationNumber: String
    ): Boolean

     fun existsByEmail(email: String): Boolean

}