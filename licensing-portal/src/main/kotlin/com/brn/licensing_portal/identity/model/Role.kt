package com.brn.licensing_portal.identity.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "role")
data class Role(
    @Id
    val id: String,
    val name: String,
    val description: String
)
