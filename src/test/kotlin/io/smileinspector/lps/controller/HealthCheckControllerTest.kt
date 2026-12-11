package io.smileinspector.lps.controller

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.micronaut.http.HttpStatus
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.test.extensions.kotest5.annotation.MicronautTest
import io.smileinspector.lps.dto.HealthCheckResponseDto

@MicronautTest
class HealthCheckControllerTest(
    @param:Client("/") private val httpClient: HttpClient,
) : StringSpec({

    "returns OK to /status" {
        val response = httpClient.toBlocking().exchange("/status", HealthCheckResponseDto::class.java)

        response.status() shouldBe HttpStatus.OK
        response.body().status shouldBe "UP"
    }

    "returns UP to /v1/logs/health when the database answers" {
        val response = httpClient.toBlocking().exchange("/v1/logs/health", HealthCheckResponseDto::class.java)

        response.status() shouldBe HttpStatus.OK
        response.body().status shouldBe "UP"
    }
})
