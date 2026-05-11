package com.brn.licensing_portal.workflow.repository

import com.brn.licensing_portal.workflow.model.WorkflowTransition
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface FlowTransitionRepository:JpaRepository<WorkflowTransition,String> {

    fun findByWorkflow_NameAndFromStateAndActionAndAllowedRole(
        workflowName: String,
        fromState: String,
        action: String,
        allowedRole: String): Optional<WorkflowTransition>
}