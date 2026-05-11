package com.brn.licensing_portal.identity.repository

import com.brn.licensing_portal.helpers.enums.RoleType
import com.brn.licensing_portal.identity.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UserRepository: JpaRepository<User, String> {

    fun findByEmail(
        email: String
    ): Optional<User>

    fun existsByEmail(email: String): Boolean

    fun countByRole(role: RoleType): Long
}
