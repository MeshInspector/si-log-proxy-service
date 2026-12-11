package io.smileinspector.lps.logging

import io.micronaut.context.annotation.Value
import io.micronaut.context.propagation.slf4j.MdcPropagationContext
import io.micronaut.core.propagation.MutablePropagatedContext
import io.micronaut.http.HttpRequest
import io.micronaut.http.annotation.RequestFilter
import io.micronaut.http.annotation.ServerFilter
import io.micronaut.security.utils.SecurityService
import io.smileinspector.lps.auth.USER_UID_ATTR
import jakarta.inject.Singleton

@Singleton
@ServerFilter("/**")
class MdcServerFilter(
    private val securityService: SecurityService,
    @Value("\${app.metadata.service-name:client-logs}") private val serviceName: String,
    @Value("\${app.metadata.service-version:1.0.0}") private val serviceVersion: String,
    @Value("\${app.metadata.environment:local}") private val environment: String,
    @Value("\${app.metadata.host}") private val host: String
) {
    private companion object {
        private const val KEY_USER_UID = "user.uid"
        private const val KEY_HOST = "host"
        private const val KEY_SERVICE_NAME = "service.name"
        private const val KEY_SERVICE_VERSION = "service.version"
        private const val KEY_ENVIRONMENT = "environment"
    }

    @RequestFilter
    fun putUserMdc(
        @Suppress("UNUSED_PARAMETER") request: HttpRequest<*>,
        propagatedContext: MutablePropagatedContext
    ) {
        val auth = securityService.authentication.orElse(null)
        val userUid = auth?.attributes?.get(USER_UID_ATTR)?.toString() ?: "Unknown"

        val mdcMap = mutableMapOf(
            KEY_USER_UID to userUid,
            KEY_HOST to host,
            KEY_SERVICE_NAME to serviceName,
            KEY_SERVICE_VERSION to serviceVersion,
            KEY_ENVIRONMENT to environment,
        )
        propagatedContext.add(MdcPropagationContext(mdcMap))
    }
}