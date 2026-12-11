package io.smileinspector.lps.auth

import io.micronaut.core.annotation.NonNull
import io.micronaut.core.annotation.Nullable
import io.micronaut.core.order.Ordered
import io.micronaut.http.HttpRequest
import io.micronaut.security.authentication.Authentication
import io.micronaut.security.token.validator.TokenValidator
import io.smileinspector.lps.client.CloudApiClient
import io.smileinspector.lps.controller.internal.HEALTH_CHECK_PATH
import io.smileinspector.lps.dto.PermissionsResponseDto
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.reactive.asPublisher
import org.reactivestreams.Publisher
import org.slf4j.LoggerFactory
import kotlin.onFailure
import kotlin.onSuccess

@Singleton
class ExternalPermissionsTokenValidator(
    private val cloudApiClient: CloudApiClient
) : TokenValidator<HttpRequest<*>>, Ordered {

    private val log = LoggerFactory.getLogger(this::class.java)
    override fun getOrder(): Int = Ordered.HIGHEST_PRECEDENCE

    override fun validateToken(
        token: @NonNull String,
        request: @Nullable HttpRequest<*>
    ): @NonNull Publisher<Authentication> = flow {
        if (request?.path == HEALTH_CHECK_PATH) return@flow // Do not load UMS on status page
        runCatching { cloudApiClient.fetchPermissions("Bearer $token") }
            .onSuccess { emit(buildAuth(it)) }
            .onFailure { log.error("ExternalPermissionsTokenValidator => External auth failed", it) }
    }.asPublisher()

    private fun buildAuth(response: PermissionsResponseDto): Authentication =
        Authentication.build(
            response.username,
            response.permissions.map { it.permissionCode },
            mapOf(
                USER_UID_ATTR to response.userUid,
                USER_EMAIL_ATTR to response.userEmail,
                USER_DISABLED_ATTR to response.disabled,
                ACCOUNT_UID_ATTR to response.accountUid,
                ACCOUNT_NAME_ATTR to response.accountName
            )
        )
}