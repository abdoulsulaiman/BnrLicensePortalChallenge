package com.brn.licensing_portal.security

import com.brn.licensing_portal.exceptions.NotFoundExceptionHandler
import com.brn.licensing_portal.identity.repository.UserRepository
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service


@Service
class CustomUserDetailsService(
    private val userRepository: UserRepository
) : UserDetailsService {

    override fun loadUserByUsername(
        username: String
    ): UserDetails {

        val user = userRepository
            .findByEmail(username)
            .orElseThrow {
                NotFoundExceptionHandler("USER_NOT_FOUND")
            }

        val authorities = listOf(
            SimpleGrantedAuthority(
                "ROLE_${user.role.name}"
            )
        )

        return AuthenticatedUser(
            id = user.id!!,
            email = user.email,
            password = user.password,
            authorities = authorities
        )
    }
}