package com.brn.licensing_portal.identity.controller

import com.brn.licensing_portal.identity.dto.CreateInstitutionRequest
import com.brn.licensing_portal.identity.dto.InstitutionResponse
import com.brn.licensing_portal.identity.service.InstitutionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/institutions")
@Tag(
    name = "Institutions",
    description = "Institution management APIs"
)

class InstitutionController(
    private val institutionService: InstitutionService
) {

    @Operation(
        summary = "Create Institution",
        description = "Creates a new institution"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "201",
                description = "Institution created successfully"
            ),
            ApiResponse(
                responseCode = "400",
                description = "Validation error"
            ),
            ApiResponse(
                responseCode = "403",
                description = "Forbidden"
            )
        ]
    )
    @PostMapping
    fun createInstitution(
        @Valid
        @RequestBody
        request: CreateInstitutionRequest
    ): ResponseEntity<InstitutionResponse> {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(
                institutionService.createInstitution(request)
            )
    }

    @Operation(
        summary = "Get Institution By ID",
        description = "Returns institution details"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Institution retrieved successfully"
            ),
            ApiResponse(
                responseCode = "404",
                description = "Institution not found"
            )
        ]
    )
    @GetMapping("/{id}")
    fun getInstitutionById(
        @PathVariable
        id: String
    ): ResponseEntity<InstitutionResponse> {

        return ResponseEntity.ok(
            institutionService.getInstitutionById(id)
        )
    }

    @Operation(
        summary = "Get All Institutions",
        description = "Returns all registered institutions"
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Institutions retrieved successfully"
            )
        ]
    )
    @GetMapping
    fun getAllInstitutions():
            ResponseEntity<List<InstitutionResponse>> {

        return ResponseEntity.ok(
            institutionService.getAllInstitutions()
        )
    }
}