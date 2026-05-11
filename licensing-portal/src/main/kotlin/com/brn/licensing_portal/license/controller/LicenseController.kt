package com.brn.licensing_portal.license.controller

import com.brn.licensing_portal.license.dto.*
import com.brn.licensing_portal.license.service.ApplicationService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/applications")
@Tag(
    name = "License Applications",
    description = "APIs for managing license applications lifecycle (create, submit, review, approve, documents)"
)
@SecurityRequirement(name = "bearerAuth")
class LicenseController(
    private val licenseApplicationService: ApplicationService
) {

    @PostMapping
    @Operation(
        summary = "Create a new license application",
        description = "Creates a draft license application linked to an institution"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Application created successfully"),
            ApiResponse(responseCode = "400", description = "Invalid request data"),
            ApiResponse(responseCode = "404", description = "Institution not found")
        ]
    )
    fun createApplication(
        @Valid
        @RequestBody
        request: CreateApplicationRequest,
        authentication: Authentication
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(
                licenseApplicationService.createApplication(
                    request,
                    authentication.name
                )
            )
    }

    @GetMapping
    @Operation(
        summary = "Get all applications",
        description = "Returns all license applications in the system"
    )
    @ApiResponse(responseCode = "200", description = "List retrieved successfully")
    fun getAllApplications(): ResponseEntity<List<ApplicationResponse>> {

        return ResponseEntity.ok(
            licenseApplicationService.getAllApplications()
        )
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get application by ID",
        description = "Fetch a single license application using its unique ID"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Application found"),
            ApiResponse(responseCode = "404", description = "Application not found")
        ]
    )
    fun getApplicationById(
        @Parameter(description = "Application ID", required = true)
        @PathVariable id: String
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.ok(
            licenseApplicationService.getApplicationById(id)
        )
    }

    @PatchMapping("/{id}/submit")
    @Operation(
        summary = "Submit application",
        description = "Submits a draft application for review"
    )
    fun submitApplication(
        @PathVariable id: String,
        authentication: Authentication
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.ok(
            licenseApplicationService.submitApplication(
                id,
                authentication.name
            )
        )
    }

    @PatchMapping("/{id}/review")
    @Operation(
        summary = "Review application",
        description = "Reviewer evaluates submitted application"
    )
    fun reviewApplication(
        @PathVariable id: String,
        @Valid @RequestBody request: ReviewApplicationRequest,
        authentication: Authentication
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.ok(
            licenseApplicationService.reviewApplication(
                id,
                request,
                authentication.name
            )
        )
    }

    @PatchMapping("/{id}/approve")
    @Operation(
        summary = "Approve application",
        description = "Approves application after review stage"
    )
    fun approveApplication(
        @PathVariable id: String,
        authentication: Authentication
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.ok(
            licenseApplicationService.approveApplication(
                id,
                authentication.name
            )
        )
    }


    @PatchMapping("/{id}/reject")
    @Operation(
        summary = "Reject application",
        description = "Rejects application with optional reason"
    )
    fun rejectApplication(
        @PathVariable id: String,
        @Valid @RequestBody request: ReviewApplicationRequest,
        authentication: Authentication
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.ok(
            licenseApplicationService.rejectApplication(
                id,
                request,
                authentication.name
            )
        )
    }


    @PatchMapping("/{id}/request-information")
    @Operation(
        summary = "Request additional information",
        description = "Sends application back requesting more information from applicant"
    )
    fun requestMoreInformation(
        @PathVariable id: String,
        @Valid @RequestBody request: ReviewApplicationRequest,
        authentication: Authentication
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.ok(
            licenseApplicationService.requestMoreInformation(
                id,
                request,
                authentication.name
            )
        )
    }

    @PatchMapping("/{id}/resubmit")
    @Operation(
        summary = "Resubmit application",
        description = "Resubmits application after information request"
    )
    fun resubmitApplication(
        @PathVariable id: String,
        authentication: Authentication
    ): ResponseEntity<ApplicationResponse> {

        return ResponseEntity.ok(
            licenseApplicationService.resubmitApplication(
                id,
                authentication.name
            )
        )
    }

    @PostMapping("/{id}/documents")
    @Operation(
        summary = "Upload document",
        description = "Uploads supporting document for a license application"
    )
    fun uploadDocument(
        @PathVariable id: String,
        @RequestParam documentType: String,
        @RequestParam file: MultipartFile,
        authentication: Authentication
    ): ResponseEntity<DocumentResponse> {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(
                licenseApplicationService.uploadDocument(
                    id,
                    documentType,
                    file,
                    authentication.name
                )
            )
    }

    @GetMapping("/{id}/documents")
    @Operation(
        summary = "Get application documents",
        description = "Retrieves all uploaded documents for a specific application"
    )
    fun getApplicationDocuments(
        @PathVariable id: String
    ): ResponseEntity<List<DocumentResponse>> {

        return ResponseEntity.ok(
            licenseApplicationService.getApplicationDocuments(id)
        )
    }
}