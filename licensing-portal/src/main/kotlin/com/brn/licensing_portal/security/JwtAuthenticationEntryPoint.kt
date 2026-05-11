package com.brn.licensing_portal.security

import com.brn.licensing_portal.exceptions.ErrorResponse
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.core.AuthenticationException
import java.time.LocalDateTime
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import java.util.*

@Component
class JwtAuthenticationEntryPoint : AuthenticationEntryPoint {

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {

        val errorResponse = ErrorResponse(
            timestamp = Date(),
            status = HttpStatus.UNAUTHORIZED.value(),
            error = "UNAUTHORIZED",
            message = "Authentication is required",
            path = request.requestURI
        )

        response.status = HttpServletResponse.SC_UNAUTHORIZED
        response.contentType = MediaType.APPLICATION_JSON_VALUE

        val mapper = ObjectMapper()

        mapper.writeValue(
            response.outputStream,
            errorResponse
        )
    }
}