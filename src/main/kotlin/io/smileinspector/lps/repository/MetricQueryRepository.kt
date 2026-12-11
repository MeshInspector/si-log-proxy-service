package io.smileinspector.lps.repository

import io.smileinspector.lps.dto.MetricAggregateResultDto
import io.smileinspector.lps.query.MetricAggregateQueryBuilder.BuiltQuery
import io.smileinspector.lps.utils.withIoAndMdc
import jakarta.inject.Singleton
import org.jdbi.v3.core.Jdbi

@Singleton
class MetricQueryRepository(private val jdbi: Jdbi) {

    suspend fun aggregate(query: BuiltQuery): List<MetricAggregateResultDto> = withIoAndMdc {
            jdbi.withHandle<List<MetricAggregateResultDto>, Exception> { handle ->
                handle.createQuery(query.sql)
                    .bindMap(query.params)
                    .mapTo(MetricAggregateResultDto::class.java)
                    .list()
                    .filter { it.value != null }
            }
        }
}
