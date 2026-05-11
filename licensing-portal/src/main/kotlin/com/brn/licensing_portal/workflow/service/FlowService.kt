package com.brn.licensing_portal.workflow.service

import com.brn.licensing_portal.exceptions.NotFoundExceptionHandler
import com.brn.licensing_portal.workflow.repository.FlowTransitionRepository
import org.springframework.stereotype.Service

@Service
class FlowService (
    private val transitionRepo: FlowTransitionRepository
){

    fun getNextState(
        workflowName: String,
        fromState: String,
        action: String,
        role: String
    ): String {

        val transition = transitionRepo
            .findByWorkflow_NameAndFromStateAndActionAndAllowedRole(
                workflowName,
                fromState,
                action,
                role
            ).orElseThrow{
                throw NotFoundExceptionHandler(
                    "No valid transition for $fromState via $action for role $role")
            }

        return transition.toState
    }
}