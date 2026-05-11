package com.brn.licensing_portal.identity.repository

import com.brn.licensing_portal.identity.model.RolePermission
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface RolePermissionRepository: JpaRepository<RolePermission, String> {

    fun findByRoleId(roleId: String): List<RolePermission>
    fun findByPermissionId(permissionId: String): List<RolePermission>
    fun existsByRoleIdAndPermissionId(roleId: String, permissionId: String): Boolean
}