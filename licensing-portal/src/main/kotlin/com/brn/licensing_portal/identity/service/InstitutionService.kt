package com.brn.licensing_portal.identity.service



import com.brn.licensing_portal.audit.service.AuditService
import com.brn.licensing_portal.exceptions.BadRequestExceptionHandler
import com.brn.licensing_portal.exceptions.NotFoundExceptionHandler
import com.brn.licensing_portal.identity.dto.CreateInstitutionRequest
import com.brn.licensing_portal.identity.dto.InstitutionResponse
import com.brn.licensing_portal.identity.model.Institution
import com.brn.licensing_portal.identity.model.User
import com.brn.licensing_portal.identity.repository.InstitutionRepository
import com.brn.licensing_portal.identity.repository.RoleRepository
import com.brn.licensing_portal.identity.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class InstitutionService(
    private val institutionRepository: InstitutionRepository,
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val auditService: AuditService,
    private val roleRepository: RoleRepository
)  {

      fun createInstitution(
        request: CreateInstitutionRequest
    ): InstitutionResponse {

          try {

              val newRegistrationNumber = generateInstitutionRegistrationNumber()

              if (institutionRepository.existsByEmail(request.email)) {
                  throw BadRequestExceptionHandler(
                      "Institution with email already exists"
                  )
              }
              val institution = Institution(
                  id = UUID.randomUUID().toString(),
                  name = request.name,
                  institutionType = request.institutionType,
                  registrationNumber = newRegistrationNumber,
                  email = request.email,
                  phoneNumber = request.phoneNumber,
                  address = request.address
              )

              if (userRepository.existsByEmail(request.email)) {
                  throw BadRequestExceptionHandler(
                      "User with email already exists"
                  )
              }
              val savedInstitution =institutionRepository.save(institution)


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
                  performedBy ="",
                  newState = "ACTIVE",
                  description = "Created new user ${user.email}",
                  previousState = null
              )

              userRepository.save(user)

              return mapToResponse(
                  savedInstitution
              )
          }catch (ex : Exception){
              ex.printStackTrace()
              throw BadRequestExceptionHandler(ex.localizedMessage)
          }
    }

      fun getInstitutionById(
        id: String
    ): InstitutionResponse {

        val institution = institutionRepository.findById(id)
            .orElseThrow {
                BadRequestExceptionHandler(
                    "Institution not found"
                )
            }

        return mapToResponse(institution)
    }

     fun getAllInstitutions():
            List<InstitutionResponse> {

        return institutionRepository.findAll()
            .map {
                mapToResponse(it)
            }
    }

    private fun mapToResponse(
        institution: Institution
    ): InstitutionResponse {

        return InstitutionResponse(
            id = institution.id,
            name = institution.name,
            institutionType = institution.institutionType,
            registrationNumber = institution.registrationNumber,
            email = institution.email,
            phoneNumber = institution.phoneNumber,
            address = institution.address
        )
    }

    private fun generateInstitutionRegistrationNumber(): String {

        var registrationNumber: String

        do {
            registrationNumber = "INST${(1000..9999).random()}"
        } while (
            institutionRepository.existsByRegistrationNumber(registrationNumber)
        )

        return registrationNumber
    }
}