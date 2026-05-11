package com.brn.licensing_portal.workflow.model

import jakarta.persistence.*

@Entity
@Table(name = "work_flow_transition")
data class WorkflowTransition(
    @Id
    val id: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flow_id")
    val workflow: WorkflowDefinition,

    val fromState: String,

    val toState: String,

    val allowedRole: String, // REVIEWER, APPROVER

    val action: String, // REVIEW, APPROVE, REJECT

    val conditionExpression: String? = null // optional rules
)
