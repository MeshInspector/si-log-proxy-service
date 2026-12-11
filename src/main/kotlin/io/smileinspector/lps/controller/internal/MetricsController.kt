package io.smileinspector.lps.controller.internal

import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Consumes
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.Post
import io.micronaut.http.annotation.Produces
import io.micronaut.http.annotation.QueryValue
import io.micronaut.http.annotation.Status
import io.micronaut.openapi.annotation.OpenAPIGroup
import io.micronaut.security.rules.SecurityRule.IS_AUTHENTICATED
import io.micronaut.validation.Validated
import io.smileinspector.lps.auth.Permission.ACCOUNT_ADMIN
import io.smileinspector.lps.auth.Permission.ROOT_ADMIN
import io.smileinspector.lps.auth.PermissionsAllowed
import io.smileinspector.lps.dto.MetricAggregateResultDto
import io.smileinspector.lps.dto.MetricAggregation
import io.smileinspector.lps.dto.MetricGroupBy
import io.smileinspector.lps.dto.SaveMetricsRequestDto
import io.smileinspector.lps.service.MetricsService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.Pattern
import java.util.UUID

@Controller("/v1/metrics")
@Validated
@Tag(name = "Metrics API")
@OpenAPIGroup("private")
class MetricsController(private val metricsService: MetricsService) {

    @Post
    @Consumes(MediaType.APPLICATION_JSON)
    @Status(HttpStatus.CREATED)
    @PermissionsAllowed(IS_AUTHENTICATED)
    suspend fun create(@Valid @Body saveMetricsRequestDto: SaveMetricsRequestDto) {
        metricsService.saveAllMetrics(saveMetricsRequestDto.items)
    }

    @Get
    @Status(HttpStatus.OK)
    @Produces(MediaType.APPLICATION_JSON)
    @PermissionsAllowed(ACCOUNT_ADMIN, ROOT_ADMIN)
    suspend fun searchMetrics(
        @QueryValue("metricName") metricName: String,
        @QueryValue("accountUid") accountUid: UUID?,
        @QueryValue("userUid") userUid: UUID?,
        @QueryValue("aggregation") aggregation: MetricAggregation?,
        @QueryValue("groupBy") groupBy: MetricGroupBy?,
        @QueryValue("groupByAccount", defaultValue = "false") groupByAccount: Boolean,
        @QueryValue("from") @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$") from: String?,
        @QueryValue("to") @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$") to: String?,
        @QueryValue("groupBySessionId", defaultValue = "false") groupBySessionId: Boolean,
        @QueryValue("customFieldName") customFieldName: String?,
        @QueryValue("customFieldValue") customFieldValue: String?,
    ): List<MetricAggregateResultDto> =
        metricsService.aggregateMetrics(metricName, accountUid, userUid, aggregation, groupBy, groupByAccount, from, to, groupBySessionId, customFieldName, customFieldValue)
}
