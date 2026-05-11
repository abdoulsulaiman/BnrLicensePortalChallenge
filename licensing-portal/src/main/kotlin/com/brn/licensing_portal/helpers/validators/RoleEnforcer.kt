package com.brn.licensing_portal.helpers.validators

import com.brn.licensing_portal.exceptions.UnAuthorizedExceptionHandler
import com.brn.licensing_portal.helpers.enums.RoleType
import com.brn.licensing_portal.identity.model.User
import com.brn.licensing_portal.license.model.LicenseApplication
import org.springframework.stereotype.Component


@Component
class RoleEnforcer {
    fun enforceReviewRights(user: User) {
        if (user.role.name!=RoleType.REVIEWER.name) {
            throw UnAuthorizedExceptionHandler("Only reviewers allowed")
        }
    }

    fun enforceApprovalRights(user: User) {
        if (user.role.name!=RoleType.APPROVER.name) {
            throw UnAuthorizedExceptionHandler("Only approvers allowed")
        }
    }

    fun preventSelfApproval(user: User, app: LicenseApplication) {
        check(app.reviewerId != user.id) { "Reviewer cannot approve their own review" }
    }
}