package io.smileinspector.lps.service

import io.micronaut.transaction.annotation.Transactional
import io.smileinspector.lps.auth.UserSecurityContext
import io.smileinspector.lps.dto.MetricAggregateResultDto
import io.smileinspector.lps.dto.MetricAggregation
import io.smileinspector.lps.dto.MetricGroupBy
import io.smileinspector.lps.dto.MetricItemDto
import io.smileinspector.lps.entity.MetricEntity
import io.smileinspector.lps.query.MetricAggregateQueryBuilder
import io.smileinspector.lps.repository.MetricQueryRepository
import io.smileinspector.lps.repository.MetricRepository
import jakarta.inject.Singleton
import org.slf4j.LoggerFactory
import java.util.UUID

@Singleton
open class MetricsService(
    private val metricRepository: MetricRepository,
    private val metricQueryRepository: MetricQueryRepository,
    private val userSecurityContext: UserSecurityContext,
    private val accessControlService: AccessControlService
) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    open suspend fun saveAllMetrics(items: List<MetricItemDto>) {
        val entities = items.map {
            it.toEntity(userSecurityContext.getCurrentUserUid(), userSecurityContext.getAccountUid())
        }
        metricRepository.saveAll(entities)
    }

    @Transactional
    open suspend fun aggregateMetrics(
        metricName: String,
        accountUid: UUID?,
        userUid: UUID?,
        aggregation: MetricAggregation?,
        groupBy: MetricGroupBy?,
        groupByAccount: Boolean,
        from: String?,
        to: String?,
        groupBySessionId: Boolean = false,
        customFieldName: String? = null,
        customFieldValue: String? = null,
    ): List<MetricAggregateResultDto> {
        if (groupByAccount && !userSecurityContext.hasRootPermission()) {
            logger.warn("User ${userSecurityContext.getCurrentUserUid()} attempted to group by account without root permission")
            throw IllegalAccessException("Insufficient permissions to create a metric aggregation")
        }

        if (accountUid != null && !accessControlService.canAggregateMetricsInAccount(accountUid)) {
            logger.warn("User ${userSecurityContext.getCurrentUserUid()} attempted to aggregate metrics without sufficient permissions")
            throw IllegalAccessException("Insufficient permissions to create a metric aggregation")
        }
        val accountUid = if (groupByAccount) accountUid else accountUid ?: userSecurityContext.getAccountUid()
        val query = MetricAggregateQueryBuilder.forMetric(metricName)
            .withAccountUid(accountUid)
            .withUserUid(userUid)
            .withAggregation(aggregation)
            .withGroupBy(groupBy)
            .withGroupByAccount(groupByAccount)
            .withFrom(from)
            .withTo(to)
            .withPreAggregateBySession(groupBySessionId)
            .withCustomField(customFieldName, customFieldValue)
            .build()
        return metricQueryRepository.aggregate(query)
    }

    private fun MetricItemDto.toEntity(userUid: UUID, accountUid: UUID) = MetricEntity(
        createdAt = timestamp,
        accountUid = accountUid,
        userUid = userUid,
        sessionId = sessionId,
        serviceName = serviceName,
        serviceVersion = serviceVersion,
        platform = platform,
        metricName = metricName,
        metricValue = metricValue,
        customFields = customFields ?: emptyMap(),
    )
}
