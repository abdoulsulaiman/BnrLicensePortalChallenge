package com.brn.licensing_portal.identity.service

import com.brn.licensing_portal.exceptions.BadRequestExceptionHandler
import com.brn.licensing_portal.identity.dto.LoginRequest
import com.brn.licensing_portal.identity.dto.LoginResponse
import com.brn.licensing_portal.identity.dto.UserDetails
import com.brn.licensing_portal.identity.repository.UserRepository
import com.brn.licensing_portal.security.CustomUserDetailsService
import com.brn.licensing_portal.security.JwtService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService (
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val customUserDetailsService: CustomUserDetailsService
) {
    fun login(
    request: LoginRequest
    ): LoginResponse {

        val user = userRepository
            .findByEmail(request.email)
            .orElseThrow {
                BadRequestExceptionHandler("INVALID_CREDENTIALS")
            }

        if (
            !passwordEncoder.matches(
                request.password,
                user.password
            )
        ) {
            throw BadRequestExceptionHandler("INVALID_CREDENTIALS")
        }

        val userDetails =
            customUserDetailsService
                .loadUserByUsername(user.email)

        val token =
            jwtService.generateToken(userDetails)

        return LoginResponse(
            accessToken  = token,
            user = UserDetails(
                id = user.id,
                email = user.email,
                role = user.role.name,
                active = user.active,
                institutionId = user.institution?.id,
                institutionName=user.institution?.name
            )
        )
    }
}