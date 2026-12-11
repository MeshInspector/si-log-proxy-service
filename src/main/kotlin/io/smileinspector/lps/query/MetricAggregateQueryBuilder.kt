package io.smileinspector.lps.query

import io.smileinspector.lps.dto.MetricAggregation
import io.smileinspector.lps.dto.MetricGroupBy
import java.util.UUID

class MetricAggregateQueryBuilder private constructor(
    private val metricName: String,
) {
    private var accountUid: UUID? = null
    private var userUid: UUID? = null
    private var aggregation: MetricAggregation = MetricAggregation.AVG
    private var groupBy: MetricGroupBy? = null
    private var groupByAccount: Boolean = false
    private var from: String? = null
    private var to: String? = null
    private var preAggregateBySession: Boolean = false
    private var customFieldName: String? = null
    private var customFieldValue: String? = null

    companion object {
        fun forMetric(metricName: String) = MetricAggregateQueryBuilder(metricName)
    }

    fun withAccountUid(value: UUID?) = apply { accountUid = value }
    fun withUserUid(value: UUID?) = apply { userUid = value }
    fun withAggregation(value: MetricAggregation?) = apply { aggregation = value ?: MetricAggregation.AVG }
    fun withGroupBy(value: MetricGroupBy?) = apply { groupBy = value }
    fun withGroupByAccount(value: Boolean) = apply { groupByAccount = value }
    fun withFrom(value: String?) = apply { from = value }
    fun withTo(value: String?) = apply { to = value }
    fun withPreAggregateBySession(value: Boolean) = apply { preAggregateBySession = value }
    fun withCustomField(name: String?, value: String?) = apply { customFieldName = name; customFieldValue = value }

    fun build(): BuiltQuery {
        val groupBy = this.groupBy
        val params = mutableMapOf<String, Any>()
        val valueField = if (preAggregateBySession) "session_value" else "metric_value"
        val source = if (preAggregateBySession) buildSessionSubquery(groupBy, params) else buildRawSource(params)
        val sql = buildString {
            append(buildSelect(groupBy, valueField))
            append(source)
            append(buildGroupBy(groupBy))
        }
        return BuiltQuery(sql, params, groupBy != null, groupByAccount)
    }

    private fun buildSelect(groupBy: MetricGroupBy?, valueField: String): String {
        val parts = buildList {
            if (groupBy != null) {
                if (preAggregateBySession) add("period")
                else add("DATE_TRUNC('${groupBy.name.lowercase()}', created_at) AS period")
            }
            if (groupByAccount) add("account_uid AS accountUid")
            add("${buildAggregationExpr(valueField)} AS value")
        }
        return "SELECT ${parts.joinToString(", ")}"
    }

    private fun buildRawSource(params: MutableMap<String, Any>) =
        " FROM metrics${buildWhere(params)}"

    private fun buildSessionSubquery(groupBy: MetricGroupBy?, params: MutableMap<String, Any>): String {
        val columns = buildList {
            add("session_id")
            if (groupBy != null) add("DATE_TRUNC('${groupBy.name.lowercase()}', created_at) AS period")
            if (groupByAccount) add("account_uid")
        }
        val groupByColumns = buildList {
            add("session_id")
            if (groupBy != null) add("period")
            if (groupByAccount) add("account_uid")
        }
        return " FROM (SELECT ${(columns + "SUM(metric_value) AS session_value").joinToString(", ")}" +
            " FROM metrics${buildWhere(params)}" +
            " GROUP BY ${groupByColumns.joinToString(", ")}) s"
    }

    private fun buildGroupBy(groupBy: MetricGroupBy?): String {
        val parts = buildList {
            if (groupBy != null) add("period")
            if (groupByAccount) add("account_uid")
        }
        if (parts.isEmpty()) return ""
        val orderBy = if (groupBy != null) " ORDER BY period" else ""
        return " GROUP BY ${parts.joinToString(", ")}$orderBy"
    }

    private fun buildAggregationExpr(valueField: String) = when (aggregation) {
        MetricAggregation.AVG -> "AVG($valueField)"
        MetricAggregation.P95 -> "PERCENTILE_CONT(0.95) WITHIN GROUP (ORDER BY $valueField)"
        MetricAggregation.MAX -> "MAX($valueField)"
        MetricAggregation.MIN -> "MIN($valueField)"
        MetricAggregation.SUM -> "SUM($valueField)"
    }

    private fun buildWhere(params: MutableMap<String, Any>): String {
        val conditions = mutableListOf<String>()
        params["metricName"] = metricName
        conditions.add("metric_name = :metricName")
        accountUid?.let { params["accountUid"] = it; conditions.add("account_uid = :accountUid") }
        userUid?.let { params["userUid"] = it; conditions.add("user_uid = :userUid") }
        from?.let { params["from"] = it; conditions.add("created_at >= :from::date") }
        to?.let { params["to"] = it; conditions.add("created_at < (:to::date + interval '1 day')") }
        if (customFieldName != null && customFieldValue != null) {
            params["customFieldFilter"] = """{"$customFieldName":"$customFieldValue"}"""
            conditions.add("custom_fields @> CAST(:customFieldFilter AS jsonb)")
        }
        return " WHERE ${conditions.joinToString(" AND ")}"
    }

    data class BuiltQuery(
        val sql: String,
        val params: Map<String, Any>,
        val hasGroupBy: Boolean,
        val hasGroupByAccount: Boolean,
    )
}
