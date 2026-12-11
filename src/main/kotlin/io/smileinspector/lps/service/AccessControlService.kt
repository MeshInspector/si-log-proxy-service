package io.smileinspector.lps.service

import io.smileinspector.lps.auth.UserSecurityContext
import jakarta.inject.Singleton
import java.util.UUID

@Singleton
open class AccessControlService(
    private val userSecurityContext: UserSecurityContext,
) {

    open suspend fun canAggregateMetricsInAccount(accountUid: UUID): Boolean {
        val hasRootPermission = userSecurityContext.hasRootPermission()
        val isAccountAdmin = userSecurityContext.hasAccountAdminPermission()
        val isSameAccount = accountUid == userSecurityContext.getAccountUid()

        return hasRootPermission || (isSameAccount && isAccountAdmin)
    }

}