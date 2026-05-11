package com.brn.licensing_portal.identity.model

import jakarta.persistence.*

@Entity
@Table(name = "role_permission")
data class RolePermission(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    var role: Role,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id", nullable = false)
    var permission: Permission
)
