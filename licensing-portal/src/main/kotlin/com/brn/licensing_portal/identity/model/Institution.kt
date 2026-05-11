package com.brn.licensing_portal.identity.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "institutions")
data class Institution(

    @Id
    val id: String,

    val name: String,

    val institutionType: String,

    val registrationNumber:String,

    val email: String,

    val phoneNumber: String,

    val address: String
)
