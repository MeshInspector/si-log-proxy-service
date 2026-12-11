package io.smileinspector.lps.auth

import io.micronaut.security.utils.SecurityService
import jakarta.inject.Singleton
import java.util.UUID

const val USER_UID_ATTR = "userUid"
const val USER_EMAIL_ATTR = "userEmail"
const val USER_DISABLED_ATTR = "disabled"
const val ACCOUNT_UID_ATTR = "accountUid"
const val ACCOUNT_NAME_ATTR = "accountName"

@Singleton
open class UserSecurityContext(private val securityService: SecurityService) {
    open fun getCurrentUserUid(): UUID {
        val authentication = securityService.authentication.orElseThrow {
            IllegalStateException("User is not authenticated")
        }
        return authentication.attributes[USER_UID_ATTR] as UUID
    }

    open fun getAccountUid(): UUID {
        val authentication = securityService.authentication.orElseThrow {
            IllegalStateException("User is not authenticated")
        }
        return authentication.attributes[ACCOUNT_UID_ATTR] as UUID
    }

    open fun hasPermission(permission: String): Boolean {
        val authentication = securityService.authentication.orElseThrow {
            IllegalStateException("User is not authenticated")
        }
        return authentication.roles.contains(permission)
    }

    open fun hasRootPermission(): Boolean {
        val authentication = securityService.authentication.orElseThrow {
            IllegalStateException("User is not authenticated")
        }
        return authentication.roles.contains(Permission.ROOT_ADMIN)
    }

    open fun hasAccountAdminPermission(): Boolean {
        return hasPermission(Permission.ACCOUNT_ADMIN)
    }
}