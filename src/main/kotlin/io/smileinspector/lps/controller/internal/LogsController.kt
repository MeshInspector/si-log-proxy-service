package io.smileinspector.lps.controller.internal

import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Consumes
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Post
import io.micronaut.http.annotation.Status
import io.micronaut.openapi.annotation.OpenAPIGroup
import io.micronaut.security.annotation.Secured
import io.micronaut.security.rules.SecurityRule.IS_AUTHENTICATED
import io.micronaut.validation.Validated
import io.smileinspector.lps.dto.SaveLogsRequestDto
import io.smileinspector.lps.service.LogsService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.slf4j.LoggerFactory

@Controller("/v1/logs")
@Validated
@Tag(name = "Logs API")
@OpenAPIGroup("private")
class LogsController(private val logsService: LogsService) {
    private val log = LoggerFactory.getLogger(this::class.java)

    @Post
    @Consumes(MediaType.APPLICATION_JSON)
    @Status(HttpStatus.CREATED)
    @Secured(IS_AUTHENTICATED)
    suspend fun create(@Valid @Body saveLogListDto: SaveLogsRequestDto) {
        logsService.saveAllLogs(saveLogListDto.items)
    }
}