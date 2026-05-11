package com.brn.licensing_portal.helpers.utils

import com.brn.licensing_portal.identity.model.User
import com.brn.licensing_portal.identity.repository.PermissionRepository
import com.brn.licensing_portal.identity.repository.RolePermissionRepository
import org.springframework.stereotype.Service

@Service
class PermissionCheck(
    private val permissionRepository: PermissionRepository,
    private val rolePermissionRepository: RolePermissionRepository
) {

    fun hasPermission(user: User?, permissionName: String): Boolean {
        if (user == null) return false

        val permission = permissionRepository.findByName(permissionName)
            .orElse(null) ?: return false

        return rolePermissionRepository.existsByRoleIdAndPermissionId(
            user.role.id,
            permission.id
        )
    }
}