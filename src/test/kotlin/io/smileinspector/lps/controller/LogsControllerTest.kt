package io.smileinspector.lps.controller

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.micronaut.context.annotation.Replaces
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.test.extensions.kotest5.annotation.MicronautTest
import io.smileinspector.lps.client.CloudApiClient
import io.smileinspector.lps.dto.LogItemDto
import io.smileinspector.lps.dto.PermissionsResponseDto
import io.smileinspector.lps.dto.SaveLogsRequestDto
import jakarta.inject.Singleton
import java.util.UUID

@MicronautTest
class LogsControllerTest(
    @param:Client("/") private val httpClient: HttpClient
) : StringSpec({

    "should create logs and return 201 Created" {
        val item = LogItemDto(
            environment = "dev",
            platform = "win64",
            serviceVersion = "1.0.0",
            serviceName = "lcs",
            message = "User clicked",
            traceId = null,
            spanId = null,
        )
        val requestDto = SaveLogsRequestDto(items = listOf(item))

        val request = HttpRequest.POST("/v1/logs", requestDto)
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)

        val response = httpClient.toBlocking().exchange(request, Any::class.java)
        response.status shouldBe HttpStatus.CREATED
    }

    "should return 400 when serviceName is blank" {
        val item = LogItemDto(
            environment = "dev",
            platform = "win64",
            serviceVersion = "1.0.0",
            serviceName = "", // invalid
            message = "some",
            traceId = null,
            spanId = null,
        )
        val requestDto = SaveLogsRequestDto(items = listOf(item))

        val request = HttpRequest.POST("/v1/logs", requestDto)
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)

        val ex = shouldThrow<HttpClientResponseException> {
            httpClient.toBlocking().exchange(request, String::class.java)
        }
        listOf(HttpStatus.BAD_REQUEST, HttpStatus.UNPROCESSABLE_ENTITY).contains(ex.status) shouldBe true
        val body = ex.response.getBody(String::class.java).orElse("")
        body.shouldContain("Service Name cannot be blank")
    }

    "should return 400 when serviceVersion is blank" {
        val item = LogItemDto(
            environment = "dev",
            platform = "win64",
            serviceVersion = "", // invalid
            serviceName = "lcs",
            message = "some",
            traceId = null,
            spanId = null,
        )
        val requestDto = SaveLogsRequestDto(items = listOf(item))

        val request = HttpRequest.POST("/v1/logs", requestDto)
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)

        val ex = shouldThrow<HttpClientResponseException> {
            httpClient.toBlocking().exchange(request, String::class.java)
        }
        listOf(HttpStatus.BAD_REQUEST, HttpStatus.UNPROCESSABLE_ENTITY).contains(ex.status) shouldBe true
        val body = ex.response.getBody(String::class.java).orElse("")
        body.shouldContain("Service Version cannot be blank")
    }

    "should return 400 when environment is blank" {
        val item = LogItemDto(
            environment = "", // invalid (message text taken from annotation)
            platform = "win64",
            serviceVersion = "1.0.0",
            serviceName = "lcs",
            message = "some",
            traceId = null,
            spanId = null,
        )
        val requestDto = SaveLogsRequestDto(items = listOf(item))

        val request = HttpRequest.POST("/v1/logs", requestDto)
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)

        val ex = shouldThrow<HttpClientResponseException> {
            httpClient.toBlocking().exchange(request, String::class.java)
        }
        listOf(HttpStatus.BAD_REQUEST, HttpStatus.UNPROCESSABLE_ENTITY).contains(ex.status) shouldBe true
        val body = ex.response.getBody(String::class.java).orElse("")
        body.shouldContain("Account Name cannot be blank")
    }

    "should return 400 when platform is blank" {
        val item = LogItemDto(
            environment = "dev",
            platform = "", // invalid
            serviceVersion = "1.0.0",
            serviceName = "lcs",
            message = "some",
            traceId = null,
            spanId = null,
        )
        val requestDto = SaveLogsRequestDto(items = listOf(item))

        val request = HttpRequest.POST("/v1/logs", requestDto)
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)

        val ex = shouldThrow<HttpClientResponseException> {
            httpClient.toBlocking().exchange(request, String::class.java)
        }
        listOf(HttpStatus.BAD_REQUEST, HttpStatus.UNPROCESSABLE_ENTITY).contains(ex.status) shouldBe true
        val body = ex.response.getBody(String::class.java).orElse("")
        body.shouldContain("Platform cannot be blank")
    }

    "should return 400 Bad Request when invalid json payload provided" {
        val invalidRequest = """{ "items": "not-a-list"}"""

        val request = HttpRequest.POST("/v1/logs", invalidRequest)
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)

        val ex = shouldThrow<HttpClientResponseException> {
            httpClient.toBlocking().exchange(request, String::class.java)
        }
        ex.status shouldBe HttpStatus.BAD_REQUEST
        val body = ex.response.getBody(String::class.java).orElse("")
        body.shouldContain("Error parsing the request")
    }

    "should create logs with customFields and return 201 Created" {
        val item = LogItemDto(
            environment = "prod",
            platform = "macos",
            serviceVersion = "2.0.0",
            serviceName = "smileinspector",
            message = "Custom event occurred",
            traceId = UUID.fromString("00000000-0000-0000-0000-000000000789"),
            spanId = UUID.fromString("00000000-0000-0000-0000-000000000abc"),
            customFields = mapOf(
                "caseId" to "case-123",
                "session.id" to "session-456"
            )
        )
        val requestDto = SaveLogsRequestDto(items = listOf(item))

        val request = HttpRequest.POST("/v1/logs", requestDto)
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)

        val response = httpClient.toBlocking().exchange(request, Any::class.java)
        response.status shouldBe HttpStatus.CREATED
    }
})

@Singleton
@Replaces(CloudApiClient::class)
class CloudApiClientStub : CloudApiClient {
    override suspend fun fetchPermissions(bearer: String): PermissionsResponseDto {
        val uid1 = UUID.fromString("00000000-0000-0000-0000-000000000001")
        val uid2 = UUID.fromString("00000000-0000-0000-0000-000000000002")
        return PermissionsResponseDto(
            userUid = uid1,
            userEmail = "test@example.com",
            disabled = false,
            username = "tester",
            accountUid = uid2,
            accountName = "test-account",
            permissions = listOf(
                PermissionsResponseDto.Permission(
                    permissionUid = UUID.fromString("00000000-0000-0000-0000-000000000010"),
                    permissionCode = "account_admin"
                )
            )
        )
    }
}
