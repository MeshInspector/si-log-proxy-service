package io.smileinspector.lps.dto

import io.micronaut.core.annotation.Introspected
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.constraints.NotBlank
import java.time.OffsetDateTime
import java.util.UUID

@Serdeable
@Introspected
data class LogItemDto(
    @field:NotBlank(message = "Account Name cannot be blank")
    val environment: String,
    @field:NotBlank(message = "Platform cannot be blank")
    val platform: String,
    @field:NotBlank(message = "Service Version cannot be blank")
    val serviceVersion: String,
    @field:NotBlank(message = "Service Name cannot be blank")
    val serviceName: String,
    @field:NotBlank(message = "Log message cannot be blank")
    val message: String,
    val logLevel: String = "INFO",
    val timestamp: OffsetDateTime = OffsetDateTime.now(),
    val traceId: UUID?,
    val spanId: UUID?,
    val customFields: Map<String, String>? = null,
)