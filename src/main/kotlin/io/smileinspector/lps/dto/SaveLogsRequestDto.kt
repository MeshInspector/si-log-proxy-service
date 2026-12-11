package io.smileinspector.lps.dto

import io.micronaut.core.annotation.Introspected
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull

@Serdeable
@Introspected
data class SaveLogsRequestDto(
    @field:NotNull(message = "Log item list cannot be blank")
    @field:Valid
    val items: List<LogItemDto>,
)
