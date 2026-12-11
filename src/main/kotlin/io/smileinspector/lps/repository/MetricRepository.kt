package io.smileinspector.lps.repository

import io.micronaut.data.annotation.Query
import io.micronaut.data.jdbc.annotation.JdbcRepository
import io.micronaut.data.model.query.builder.sql.Dialect
import io.micronaut.data.repository.kotlin.CoroutineCrudRepository
import io.smileinspector.lps.entity.MetricEntity

@JdbcRepository(dialect = Dialect.POSTGRES)
interface MetricRepository : CoroutineCrudRepository<MetricEntity, Long> {
    @Query("SELECT 1")
    suspend fun ping(): Int
    suspend fun saveAll(metrics: List<MetricEntity>): List<MetricEntity>
    suspend fun findByMetricName(metricName: String): List<MetricEntity>
}
