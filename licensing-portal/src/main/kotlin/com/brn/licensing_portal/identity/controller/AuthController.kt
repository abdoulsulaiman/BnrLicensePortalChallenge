package com.brn.licensing_portal.identity.controller

import com.brn.licensing_portal.identity.dto.LoginRequest
import com.brn.licensing_portal.identity.dto.LoginResponse
import com.brn.licensing_portal.identity.service.AuthService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
@Tag(
    name = "Authentication",
    description = "Authentication APIs for login and access management"
)
class AuthController(
private val authService: AuthService
){

    @Operation(
        summary = "Authenticate user",
        description = """
            Authenticates a system user using email and password.
            
            Returns a JWT token upon successful authentication.
        """
    )
    @ApiResponses(
        value = [

            ApiResponse(
                responseCode = "200",
                description = "Authentication successful",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(
                            implementation = LoginResponse::class
                        ),
                        examples = [
                            ExampleObject(
                                value = """
                                {
                                  "token": "eyJhbGciOiJIUzI1NiJ9...",
                                  "type": "Bearer"
                                }
                                """
                            )
                        ]
                    )
                ]
            ),

            ApiResponse(
                responseCode = "400",
                description = "Invalid credentials",
                content = [
                    Content(
                        mediaType = "application/json",
                        examples = [
                            ExampleObject(
                                value = """
                                {
                                  "timestamp": "2026-05-09T10:20:11",
                                  "status": 400,
                                  "error": "BAD_REQUEST",
                                  "message": "INVALID_CREDENTIALS",
                                  "path": "/api/v1/auth/login"
                                }
                                """
                            )
                        ]
                    )
                ]
            )
        ]
    )
    @PostMapping("/login")
    fun login(
         @RequestBody request: LoginRequest
    ): LoginResponse {
             return authService.login(request)
    }
}