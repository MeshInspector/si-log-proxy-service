package io.smileinspector.lps.entity

import io.micronaut.core.annotation.Introspected
import io.micronaut.data.annotation.GeneratedValue
import io.micronaut.data.annotation.Id
import io.micronaut.data.annotation.MappedEntity
import io.micronaut.data.annotation.MappedProperty
import io.micronaut.data.annotation.TypeDef
import io.micronaut.data.model.DataType
import java.time.OffsetDateTime
import java.util.UUID

@MappedEntity(value = "metrics")
@Introspected
data class MetricEntity(
    @field:Id
    @field:GeneratedValue(GeneratedValue.Type.AUTO)
    val id: Long = 0,

    @field:TypeDef(type = DataType.TIMESTAMP)
    @MappedProperty(value = "created_at")
    val createdAt: OffsetDateTime,

    @MappedProperty(value = "account_uid")
    val accountUid: UUID,

    @MappedProperty(value = "user_uid")
    val userUid: UUID,

    @MappedProperty(value = "session_id")
    val sessionId: String? = null,

    @MappedProperty(value = "service_name")
    val serviceName: String,

    @MappedProperty(value = "service_version")
    val serviceVersion: String? = null,

    @MappedProperty(value = "platform")
    val platform: String? = null,

    @MappedProperty(value = "metric_name")
    val metricName: String,

    @MappedProperty(value = "metric_value")
    val metricValue: Double,

    @field:TypeDef(type = DataType.JSON)
    @MappedProperty(value = "custom_fields")
    val customFields: Map<String, String> = emptyMap(),
)
