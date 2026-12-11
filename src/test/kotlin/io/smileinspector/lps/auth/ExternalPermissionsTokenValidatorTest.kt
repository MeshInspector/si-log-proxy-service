package io.smileinspector.lps.auth

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.micronaut.http.HttpRequest
import io.smileinspector.lps.client.CloudApiClient
import io.smileinspector.lps.controller.internal.HEALTH_CHECK_PATH
import io.smileinspector.lps.dto.PermissionsResponseDto
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow

class ExternalPermissionsTokenValidatorTest : StringSpec({

    class UnavailableCloudApiClient : CloudApiClient {
        val calls = mutableListOf<String>()

        override suspend fun fetchPermissions(bearer: String): PermissionsResponseDto {
            calls += bearer
            throw RuntimeException("users-api is down")
        }
    }

    "does not resolve permissions for the health check" {
        val cloudApiClient = UnavailableCloudApiClient()

        val authentications = ExternalPermissionsTokenValidator(cloudApiClient)
            .validateToken("pt-probe", HttpRequest.GET<Any>(HEALTH_CHECK_PATH)).asFlow().toList()

        authentications.shouldBeEmpty()
        cloudApiClient.calls.shouldBeEmpty()
    }

    "resolves permissions for any other path" {
        val cloudApiClient = UnavailableCloudApiClient()

        ExternalPermissionsTokenValidator(cloudApiClient)
            .validateToken("pt-probe", HttpRequest.GET<Any>("$HEALTH_CHECK_PATH/other")).asFlow().toList()

        cloudApiClient.calls shouldBe listOf("Bearer pt-probe")
    }
})
