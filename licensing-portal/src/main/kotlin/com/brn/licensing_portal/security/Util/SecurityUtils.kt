package com.brn.licensing_portal.security.Util

import com.brn.licensing_portal.security.AuthenticatedUser
import org.springframework.security.core.context.SecurityContextHolder

class SecurityUtils {

    fun getCurrentUser(): AuthenticatedUser {

        return SecurityContextHolder
            .getContext()
            .authentication
            .principal as AuthenticatedUser
    }

    fun getCurrentUserId(): String {

        return getCurrentUser().id
    }
}