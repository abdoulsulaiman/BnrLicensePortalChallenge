package com.brn.licensing_portal.identity.repository

import com.brn.licensing_portal.identity.model.Permission
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface PermissionRepository: JpaRepository<Permission, String> {

    fun findByName(permissionName: String): Optional<Permission>
}