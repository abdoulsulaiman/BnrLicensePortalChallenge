package com.brn.licensing_portal.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService,
    private val userDetailsService: UserDetailsService
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {

        println("JWT FILTER EXECUTED")

        val authHeader = request.getHeader("Authorization")

        println("AUTH HEADER: $authHeader")

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        val jwt = authHeader.substring(7)

        println("TOKEN: $jwt")

        val username = jwtService.extractUsername(jwt)

        println("USERNAME: $username")

        if (
            username != null &&
            SecurityContextHolder.getContext().authentication == null
        ) {

            val userDetails =
                userDetailsService.loadUserByUsername(username)

            println("USER DETAILS: ${userDetails.username}")

            if (jwtService.validateToken(jwt, userDetails)) {

                println("TOKEN VALID")

                val authentication =
                    UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.authorities
                    )

                authentication.details =
                    WebAuthenticationDetailsSource()
                        .buildDetails(request)

                SecurityContextHolder.getContext().authentication =
                    authentication

                println("AUTHENTICATION SET")
            } else {
                println("TOKEN INVALID")
            }
        }

        println(
            SecurityContextHolder.getContext().authentication
        )

        filterChain.doFilter(request, response)
    }
}