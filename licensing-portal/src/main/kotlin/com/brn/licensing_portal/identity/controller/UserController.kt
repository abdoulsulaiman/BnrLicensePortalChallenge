package com.brn.licensing_portal.identity.controller

import com.brn.licensing_portal.identity.dto.*
import com.brn.licensing_portal.identity.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User management APIs")
class UserController(
 private val userService: UserService
) {
    @Operation(
        summary = "Create user",
        description = "Creates a new system user"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "User created successfully"),
            ApiResponse(responseCode = "400", description = "Validation error"),
            ApiResponse(responseCode = "403", description = "Forbidden")
        ]
    )
    @PostMapping
    fun createUser(
        @Valid
        @RequestBody
        request: CreateUserRequest,
        authentication: Authentication
    ): ResponseEntity<UserResponse> {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(userService.createUser(request,authentication))
    }

    @Operation(
        summary = "Get current authenticated user",
        description = "Returns authenticated user profile using JWT token"
    )
    @GetMapping("/me")
    fun getCurrentUser(
        authentication: Authentication
    ): ResponseEntity<UserProfileResponse> {

        return ResponseEntity.ok(
            userService.getCurrentUser(authentication.name)
        )
    }

    @Operation(
        summary = "Get user by ID",
        description = "Retrieves user details by ID"
    )
    @GetMapping("/{id}")
    fun getUserById(
        @PathVariable
        id: String
    ): ResponseEntity<UserResponse> {

        return ResponseEntity.ok(
            userService.getUserById(id)
        )
    }

    @Operation(
        summary = "Get all users",
        description = "Returns all users"
    )
    @GetMapping
    fun getAllUsers(): ResponseEntity<List<UserDataResponse>> {

        return ResponseEntity.ok(
            userService.getAllUsers()
        )
    }

    @Operation(
        summary = "Update user status",
        description = "Activate or deactivate user account"
    )
    @PatchMapping("/{id}/status")
    fun updateUserStatus(
        @PathVariable
        id: String,

        @Valid
        @RequestBody
        request: UpdateUserStatusRequest
    ): ResponseEntity<UserResponse> {

        return ResponseEntity.ok(
            userService.updateUserStatus(id, request)
        )
    }

    @Operation(
        summary = "Update user role",
        description = "Assign or update user role"
    )
    @PatchMapping("/{id}/role")
    fun updateUserRole(
        @PathVariable
        id: String,

        @Valid
        @RequestBody
        request: UpdateUserRoleRequest,
        authentication: Authentication
    ): ResponseEntity<UserResponse> {

        return ResponseEntity.ok(
            userService.updateUserRole(id, request,authentication)
        )
    }
}