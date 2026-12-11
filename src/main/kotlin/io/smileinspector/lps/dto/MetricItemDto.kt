package io.smileinspector.lps.dto

import io.micronaut.core.annotation.Introspected
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.constraints.NotBlank

import java.time.OffsetDateTime

@Serdeable
@Introspected
data class MetricItemDto(
    val timestamp: OffsetDateTime = OffsetDateTime.now(),

    val sessionId: String? = null,

    @field:NotBlank(message = "Service Name cannot be blank")
    val serviceName: String,

    val serviceVersion: String? = null,

    val platform: String? = null,

    @field:NotBlank(message = "Metric Name cannot be blank")
    val metricName: String,
    val metricValue: Double,

    val customFields: Map<String, String>? = null,
)
