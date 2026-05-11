package com.brn.licensing_portal.helpers.validators

import com.brn.licensing_portal.workflow.service.FlowService
import org.springframework.stereotype.Component


@Component
class ApplicationStateValidator(
    private val workflowEngine: FlowService
) {

    fun validateAndTransition(
        workflowName: String,
        currentState: String,
        action: String,
        role: String
    ): String {

        return workflowEngine.getNextState(
            workflowName,
            currentState,
            action,
            role
        )
    }
}