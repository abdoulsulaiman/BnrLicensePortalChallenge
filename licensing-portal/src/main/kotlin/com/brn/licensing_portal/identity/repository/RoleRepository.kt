package com.brn.licensing_portal.identity.repository

import com.brn.licensing_portal.identity.model.Role
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface RoleRepository: JpaRepository<Role, String> {
    fun findByName(roleName: String): Optional<Role>
}