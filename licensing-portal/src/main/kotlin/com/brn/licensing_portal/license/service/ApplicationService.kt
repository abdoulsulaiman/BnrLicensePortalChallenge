package com.brn.licensing_portal.license.service


import com.brn.licensing_portal.audit.service.AuditService
import com.brn.licensing_portal.exceptions.BadRequestExceptionHandler
import com.brn.licensing_portal.exceptions.NotFoundExceptionHandler
import com.brn.licensing_portal.exceptions.UnAuthorizedExceptionHandler
import com.brn.licensing_portal.helpers.enums.ApplicationStatus
import com.brn.licensing_portal.helpers.enums.DocumentType
import com.brn.licensing_portal.helpers.enums.LicenseType
import com.brn.licensing_portal.helpers.utils.DateUtils
import com.brn.licensing_portal.helpers.utils.FileStorageService
import com.brn.licensing_portal.helpers.utils.PermissionCheck
import com.brn.licensing_portal.helpers.validators.ApplicationStateValidator
import com.brn.licensing_portal.helpers.validators.RoleEnforcer
import com.brn.licensing_portal.identity.model.User
import com.brn.licensing_portal.identity.repository.InstitutionRepository
import com.brn.licensing_portal.identity.repository.UserRepository
import com.brn.licensing_portal.license.dto.ApplicationResponse
import com.brn.licensing_portal.license.dto.CreateApplicationRequest
import com.brn.licensing_portal.license.dto.DocumentResponse
import com.brn.licensing_portal.license.dto.ReviewApplicationRequest
import com.brn.licensing_portal.license.model.ApplicationDocument
import com.brn.licensing_portal.license.model.LicenseApplication
import com.brn.licensing_portal.license.repository.DocumentRepository
import com.brn.licensing_portal.license.repository.LicenseApplicationRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.time.format.DateTimeFormatter
import java.util.*


@Service
@Transactional
class ApplicationService(
    private val applicationRepository: LicenseApplicationRepository,
    private val documentRepository: DocumentRepository,
    private val institutionRepository: InstitutionRepository,
    private val userRepository: UserRepository,
    private val auditService: AuditService,
    private val stateValidator: ApplicationStateValidator,
    private val roleEnforcer: RoleEnforcer,
    private val fileStorageService: FileStorageService,
    private val permissionCheck: PermissionCheck
){


    @Value("\${permissions.create-application}")
    lateinit var CREATE_APPLICATION: String

    @Value("\${permissions.submit-application-review}")
    lateinit var APPLICATION_REVIEW: String

    @Value("\${permissions.review-application}")
    lateinit var REVIEW_APPLICATION: String

    @Value("\${permissions.approve-application}")
    lateinit var APPROVE_APPLICATION: String

    @Value("\${permissions.reject-application}")
    lateinit var REJECT_APPLICATION: String

     fun createApplication(
        request: CreateApplicationRequest,
        userEmail: String
    ): ApplicationResponse {

         try {

             if (permissionCheck.hasPermission(userRepository.findByEmail(userEmail).get(), CREATE_APPLICATION) == false)
                 throw UnAuthorizedExceptionHandler("Not Allowed to Perform This Action")

             val institution = institutionRepository.findById(request.institutionId)
                 .orElseThrow { NotFoundExceptionHandler("Institution not found") }

             val latestVersion = applicationRepository
                 .findTopByInstitutionIdOrderByVersionDesc(request.institutionId)
                 ?.version ?: 0L

             val application = LicenseApplication(
                 id = UUID.randomUUID().toString(),
                 institution = institution,
                 licenseType = LicenseType.valueOf(request.licenseType),
                 description = request.description,
                 submittedBy = userEmail,
                 version = latestVersion + 1
             )

             val saved = applicationRepository.save(application)

             auditService.log(
                 entityType = "APPLICATION",
                 entityId = saved.id,
                 action = "CREATE_APPLICATION",
                 performedBy = userEmail,
                 newState = saved.status.name,
                 previousState = null,
                 description = "Created new application"

             )

             return map(saved)
         }catch (e: Exception){
             throw BadRequestExceptionHandler("Error creating application")
         }
    }

    fun submitApplication(id: String, userEmail: String): ApplicationResponse {

        if (permissionCheck.hasPermission(userRepository.findByEmail(userEmail).get(), CREATE_APPLICATION) == false)
            throw UnAuthorizedExceptionHandler("Not Allowed to Perform This Action")

        val app = getApplication(id)

        val nextState = stateValidator.validateAndTransition(
            workflowName = app.licenseType.name,
            currentState = app.status.name,
            action = "SUBMIT",
            role = "APPLICANT",
        )

        val updated = app.copy(status = ApplicationStatus.valueOf(nextState))
        val saved = applicationRepository.save(updated)

        audit(saved, app.status.name, saved.status.name, userEmail, "SUBMIT_APPLICATION")

        return map(saved)
    }

    fun reviewApplication(
        id: String,
        request: ReviewApplicationRequest,
        reviewerEmail: String
    ): ApplicationResponse {

        try {

            if (permissionCheck.hasPermission(userRepository.findByEmail(reviewerEmail).get(), APPLICATION_REVIEW) == false)
                throw UnAuthorizedExceptionHandler("Not Allowed to Perform This Action")

            val app = getApplication(id)

            val user = getLoggedInUser(reviewerEmail)

            roleEnforcer.enforceReviewRights(user)

            if (app.reviewerId == user.id) {
                throw BadRequestExceptionHandler("Reviewer cannot review own application")
            }

            val nextState = stateValidator.validateAndTransition(
                workflowName = app.licenseType.name,
                currentState = app.status.name,
                action = "REVIEW",
                role = "REVIEWER",
            )

            app.status = ApplicationStatus.valueOf(nextState)
            app.reviewerId = user.id

            val saved = applicationRepository.save(app)

            audit(saved, app.status.name, saved.status.name, reviewerEmail, "REVIEW_APPLICATION")

            return map(saved)
        }catch (e: Exception){
            throw BadRequestExceptionHandler("Error reviewing application")
        }
    }

    fun approveApplication(id: String, approverEmail: String): ApplicationResponse {


        try {

            if (permissionCheck.hasPermission(userRepository.findByEmail(approverEmail).get(), APPROVE_APPLICATION) == false)
                throw UnAuthorizedExceptionHandler("Not Allowed to Perform This Action")


            val app = getApplication(id)
            val user = getLoggedInUser(approverEmail)

            if (user.role.name != "APPROVER") throw UnAuthorizedExceptionHandler("Not Allowed to Perform This Action")
            roleEnforcer.enforceApprovalRights(user)
            roleEnforcer.preventSelfApproval(user, app)

            val nextState = stateValidator.validateAndTransition(
                workflowName = app.licenseType.name,
                currentState = app.status.name,
                action = "APPROVE",
                role = "APPROVER",
            )

            app.status = ApplicationStatus.valueOf(nextState)
            app.approverId = getLoggedInUser(approverEmail).id

            val saved = applicationRepository.save(app)

            audit(saved, app.status.name, saved.status.name, approverEmail, "APPROVE_APPLICATION")

            return map(saved)
        }catch (e: Exception){
            throw BadRequestExceptionHandler("Error approving application")
        }
    }

    fun rejectApplication(
        id: String,
        request: ReviewApplicationRequest,
        approverEmail: String
    ): ApplicationResponse {


        try {

            if (permissionCheck.hasPermission(
                    userRepository.findByEmail(approverEmail).get(),
                    APPROVE_APPLICATION
                ) == false
            )
                throw UnAuthorizedExceptionHandler("Not Allowed to Perform This Action")

            val app = getApplication(id)

            val nextState = stateValidator.validateAndTransition(
                workflowName = app.licenseType.name,
                currentState = app.status.name,
                action = "REJECT",
                role = "APPROVER",
            )

            val updated = app.copy(status = ApplicationStatus.valueOf(nextState))
            val saved = applicationRepository.save(updated)

            audit(saved, app.status.name, saved.status.name, approverEmail, "REJECT_APPLICATION")

            return map(saved)
        }catch (e: Exception){
            throw BadRequestExceptionHandler("Error rejecting application")
        }
    }

     fun requestMoreInformation(
        id: String,
        request: ReviewApplicationRequest,
        reviewerEmail: String
    ): ApplicationResponse {

        val app = getApplication(id)

        val updated = app.copy(status = ApplicationStatus.INFO_REQUESTED)
        val saved = applicationRepository.save(updated)

        audit(saved, app.status.name, saved.status.name, reviewerEmail, "REQUEST_INFO")

        return map(saved)
    }

    fun resubmitApplication(id: String, userEmail: String): ApplicationResponse {

        val app = getApplication(id)

        val nextState = stateValidator.validateAndTransition(
            workflowName = app.licenseType.name,
            currentState = app.status.name,
            action = "RESUBMIT",
            role = "APPLICANT",
        )

        val updated = app.copy(status = ApplicationStatus.valueOf(nextState))
        val saved = applicationRepository.save(updated)

        audit(saved, app.status.name, saved.status.name, userEmail, "RESUBMIT_APPLICATION")

        return map(saved)
    }

     fun uploadDocument(
        applicationId: String,
        documentType: String,
        file: MultipartFile,
        uploadedBy: String
    ): DocumentResponse {

        if (file.size > 5 * 1024 * 1024) {
            throw BadRequestExceptionHandler("File size exceeds 5MB")
        }

        val app = getApplication(applicationId)

        val version = documentRepository.findByApplicationId(applicationId).size + 1

         val path = fileStorageService.store(file)
        val document = ApplicationDocument(
            id = UUID.randomUUID().toString(),
            application = app,
            documentType = DocumentType.valueOf(documentType),
            fileName = file.originalFilename ?: "file",
            fileType = file.contentType ?: "unknown",
            filePath = path,
            fileSize = file.size,
            version = version,
            uploadedBy = uploadedBy
        )


        val saved = documentRepository.save(document)

        auditService.log(
            entityType = "DOCUMENT",
            entityId = saved.id,
            action = "UPLOAD_DOCUMENT",
            performedBy = uploadedBy,
            newState = "v$version",
            previousState = null,
            description = "Uploaded new document"
        )

        return DocumentResponse(
            id = saved.id,
            documentType = saved.documentType,
            fileName = saved.fileName,
            fileType = saved.fileType,
            fileSize = saved.fileSize,
            version = saved.version,
            uploadedAt = DateUtils.formatDate(saved.uploadedAt)
        )
    }

     fun getApplicationDocuments(applicationId: String): List<DocumentResponse> {
        return documentRepository.findByApplicationId(applicationId)
            .map {
                DocumentResponse(
                    id = it.id,
                    documentType = it.documentType,
                    fileName = it.fileName,
                    fileType = it.fileType,
                    fileSize = it.fileSize,
                    version = it.version,
                    uploadedAt = DateUtils.formatDate(it.uploadedAt)
                )
            }
    }

     fun getApplicationById(id: String): ApplicationResponse {
        return map(getApplication(id))
    }

     fun getAllApplications(): List<ApplicationResponse> {
        return applicationRepository.findAll().map { map(it) }
    }

    private fun getApplication(id: String): LicenseApplication {
        return applicationRepository.findById(id)
            .orElseThrow { NotFoundExceptionHandler("Application not found") }
    }
    private fun getLoggedInUser(email: String): User {
        return userRepository.findByEmail(email)
            .orElseThrow { NotFoundExceptionHandler("User not found") }
    }

    private fun map(app: LicenseApplication): ApplicationResponse {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val createdAt = app.createdAt.format(formatter)
        return ApplicationResponse(
            id = app.id,
            institutionId = app.institution.id,
            licenseType = app.licenseType,
            status = app.status,
            description = app.description,
            submittedBy = app.submittedBy,
            reviewerId = app.reviewerId,
            approverId = app.approverId,
            createdAt = createdAt
        )
    }

    private fun audit(
        app: LicenseApplication,
        oldState: String,
        newState: String,
        user: String,
        action: String
    ) {
        auditService.log(
            entityType = "APPLICATION",
            entityId = app.id,
            action = action,
            performedBy = user,
            previousState = oldState,
            newState = newState,
            description = "Updated application status"
        )
    }
}