package io.smileinspector.lps.dto

import io.micronaut.core.annotation.Introspected
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull

@Serdeable
@Introspected
data class SaveMetricsRequestDto(
    @field:NotNull(message = "Metric item list cannot be blank")
    @field:Valid
    val items: List<MetricItemDto>,
)
