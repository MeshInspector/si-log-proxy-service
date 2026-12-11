package io.smileinspector.lps.controller.internal

import io.micronaut.http.HttpResponse
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.Produces
import io.micronaut.security.annotation.Secured
import io.micronaut.security.rules.SecurityRule
import io.smileinspector.lps.dto.HealthCheckResponseDto
import io.smileinspector.lps.repository.MetricRepository
import io.swagger.v3.oas.annotations.Hidden
import kotlinx.coroutines.CancellationException
import org.slf4j.LoggerFactory

const val HEALTH_CHECK_PATH = "/v1/logs/health"

@Controller
@Hidden
@Secured(SecurityRule.IS_ANONYMOUS)
open class HealthCheckController(private val metricRepository: MetricRepository) {

    private val log = LoggerFactory.getLogger(this::class.java)

    @Get("/status")
    @Produces(MediaType.APPLICATION_JSON)
    open suspend fun status(): HttpResponse<HealthCheckResponseDto> = HttpResponse.ok(HealthCheckResponseDto())

    @Get(HEALTH_CHECK_PATH)
    @Produces(MediaType.APPLICATION_JSON)
    open suspend fun health(): HttpResponse<HealthCheckResponseDto> =
        try {
            metricRepository.ping()
            HttpResponse.ok(HealthCheckResponseDto())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("Database health check failed", e)
            HttpResponse.status<HealthCheckResponseDto>(HttpStatus.SERVICE_UNAVAILABLE)
                .body(HealthCheckResponseDto(status = "DOWN", message = "Database is unavailable"))
        }
}
