package com.brn.licensing_portal.audit.controller

import com.brn.licensing_portal.audit.model.AuditTrail
import com.brn.licensing_portal.audit.service.AuditService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
    @RequestMapping("/api/v1/audit-trail")
    @Tag(
        name = "Audit Trails",
        description = "Audit Trail management APIs"
    )
    class AuditTrailController(
        private val auditService: AuditService
    ) {


        @Operation(
            summary = "Get Audit Trail By ID",
            description = "Returns Audit Trail details"
        )
        @ApiResponses(
            value = [
                ApiResponse(
                    responseCode = "200",
                    description = "Audit Trail retrieved successfully"
                ),
                ApiResponse(
                    responseCode = "404",
                    description = "Institution not found"
                )
            ]
        )
        @GetMapping("/{id}")
        fun getAuditTrailById(
            @PathVariable
            id: String
        ): ResponseEntity<AuditTrail> {

            return ResponseEntity.ok(
                auditService.getInstitutionById(id)
            )
        }

        @Operation(
            summary = "Get All Audit Trails",
            description = "Returns all Added Audit Trail"
        )
        @ApiResponses(
            value = [
                ApiResponse(
                    responseCode = "200",
                    description = "Audit Trail retrieved successfully"
                )
            ]
        )
        @GetMapping
        fun getAllAuditTrails():
                ResponseEntity<List<AuditTrail>> {

            return ResponseEntity.ok(
                auditService.getAllAuditTrails()
            )
        }
}