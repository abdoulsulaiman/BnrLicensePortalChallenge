package com.brn.licensing_portal.workflow.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "work_flow_definition")
data class WorkflowDefinition(
    @Id
    val id: String,

    val name: String, // e.g. "STANDARD_LICENSE_FLOW"

    val licenseType: String
)
