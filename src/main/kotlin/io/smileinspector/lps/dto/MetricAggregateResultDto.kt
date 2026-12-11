package io.smileinspector.lps.dto

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL
import io.micronaut.core.annotation.Nullable
import io.micronaut.serde.annotation.Serdeable
import java.time.OffsetDateTime

@Serdeable
@JsonInclude(NON_NULL)
data class MetricAggregateResultDto(
    @field:Nullable val period: OffsetDateTime? = null,
    @field:Nullable val accountUid: String? = null,
    @field:Nullable val value: Double? = null,
)
