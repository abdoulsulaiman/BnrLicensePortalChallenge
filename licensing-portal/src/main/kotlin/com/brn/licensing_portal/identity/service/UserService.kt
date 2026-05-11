package com.brn.licensing_portal.identity.service





import com.brn.licensing_portal.audit.service.AuditService
import com.brn.licensing_portal.exceptions.BadRequestExceptionHandler
import com.brn.licensing_portal.exceptions.NotFoundExceptionHandler
import com.brn.licensing_portal.helpers.enums.RoleType
import com.brn.licensing_portal.identity.dto.*
import com.brn.licensing_portal.identity.model.User
import com.brn.licensing_portal.identity.repository.*
import org.springframework.security.core.Authentication

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val institutionRepository: InstitutionRepository,
    private val passwordEncoder: PasswordEncoder,
    private val auditService: AuditService,
    private val roleRepository: RoleRepository,
    private val permissionRepository: PermissionRepository,
    private val rolePermissionRepository: RolePermissionRepository
){

    fun createUser(
        request: CreateUserRequest,
        authentication: Authentication
    ): UserResponse {
        try {

            if (userRepository.existsByEmail(request.email)) {
                throw BadRequestExceptionHandler(
                    "User with email already exists"
                )
            }

            val institution = request.institutionId?.let {

                institutionRepository.findById(it)
                    .orElseThrow {
                        NotFoundExceptionHandler("Institution not found")
                    }
            }


            val user = User(
                id = UUID.randomUUID().toString(),
                email = request.email,
                password = passwordEncoder.encode(request.password),
                firstName = request.firstName,
                lastName = request.lastName,
                role = roleRepository.findByName("APPLICANT").get(),
                institution = institution,
                active = true,
                createdAt = LocalDateTime.now()
            )

            auditService.log(
                entityType = "USER",
                entityId = user.id,
                action = "CREATE_USER",
                performedBy = authentication.name,
                newState = "ACTIVE",
                description = "Created new user ${user.email}",
                previousState = null
            )


            return mapToResponse(
                userRepository.save(user)
            )
        }catch (ex  :Exception){
            throw BadRequestExceptionHandler(ex.localizedMessage)
        }
    }

    fun getCurrentUser(
        email: String,
    ): UserProfileResponse {

        try {

            val user = userRepository.findByEmail(email)
                .orElseThrow {
                    NotFoundExceptionHandler(
                        "Authenticated user not found"
                    )
                }

            return UserProfileResponse(
                id = user.id,
                email = user.email,
                firstName = user.firstName,
                lastName = user.lastName,
                role = user.role.name,
                institutionName = user.institution?.name,
                institutionId = user.institution?.id,
                roleId = user.role.id
            )
        }catch (ex : Exception){
            throw BadRequestExceptionHandler(ex.localizedMessage)
        }
    }

     fun getUserById(
        id: String
    ): UserResponse {

         try {

             val user = userRepository.findById(id)
                 .orElseThrow {
                     NotFoundExceptionHandler("User not found")
                 }

             return mapToResponse(user)
         }catch (ex : Exception){
             throw BadRequestExceptionHandler(ex.localizedMessage)
         }
    }

     fun getAllUsers(): List<UserDataResponse> {
        try {

            return userRepository.findAll()
                .map {
                    mapToInstitutionResponse(it)
                }
        }catch (ex : Exception){
            throw BadRequestExceptionHandler(ex.localizedMessage)
        }
    }

     fun updateUserStatus(
        id: String,
        request: UpdateUserStatusRequest
    ): UserResponse {
        try {

            val user = userRepository.findById(id)
                .orElseThrow {
                    NotFoundExceptionHandler("User not found")
                }

            val updatedUser = user.copy(
                active = request.active
            )

            return mapToResponse(
                userRepository.save(updatedUser)
            )
        }catch (ex : Exception){
            throw BadRequestExceptionHandler(ex.localizedMessage)
        }
    }

     fun updateUserRole(
        id: String,
        request: UpdateUserRoleRequest,
        authentication: Authentication
    ): UserResponse {

         try {

        val user = userRepository.findById(id)
            .orElseThrow {
                NotFoundExceptionHandler("User not found")
            }

       val role=roleRepository.findById(request.role)

        if (
            user.role.name == RoleType.ADMIN.name &&
            role.get().name != RoleType.ADMIN.name
        ) {

            val adminCount = userRepository.countByRole(
                RoleType.ADMIN
            )

            if (adminCount <= 1) {
                throw BadRequestExceptionHandler(
                    "System must have at least one admin user"
                )
            }
        }

        user.role=roleRepository.findById(request.role).get()


         auditService.log(
             entityType = "USER",
             entityId = user.id,
             action = "UPDATE_ROLE",
             performedBy = authentication.name,
             previousState = user.role.name,
             newState = role.get().name,
             description = "Updated user role"
         )

        return mapToResponse(
            userRepository.save(user)
        )
        }catch (ex : Exception){
            throw BadRequestExceptionHandler(ex.localizedMessage)
        }
    }

    private fun mapToResponse(
        user: User
    ): UserResponse {

        return UserResponse(
            id = user.id,
            email = user.email,
            firstName = user.firstName,
            lastName = user.lastName,
            role = user.role.name,
            active = user.active,
            institutionId = user.institution?.id
        )
    }

    fun hasPermission(user: User?, permissionName: String): Boolean {
        if (user == null) return false

        val permission = permissionRepository.findByName(permissionName)
            .orElse(null) ?: return false

        return rolePermissionRepository.existsByRoleIdAndPermissionId(
            user.role.id,
            permission.id
        )
    }

}

private fun mapToInstitutionResponse(
    user: User
): UserDataResponse {

    return UserDataResponse(
        id = user.id,
        email = user.email,
        firstName = user.firstName,
        lastName = user.lastName,
        role = user.role.name,
        active = user.active,
        institutionId = InstitutionUserResponse(
            id = user.institution?.id.toString(),
            email = user.institution?.email.toString(),
            institutionName = user.institution?.name.toString(),
            phoneNumber = user.institution?.phoneNumber.toString(),
        )
    )
}

