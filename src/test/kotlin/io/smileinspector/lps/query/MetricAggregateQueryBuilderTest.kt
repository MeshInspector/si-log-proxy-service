package io.smileinspector.lps.query

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.smileinspector.lps.dto.MetricAggregation
import io.smileinspector.lps.dto.MetricGroupBy
import java.util.UUID

class MetricAggregateQueryBuilderTest : StringSpec({

    "only required metricName — AVG with no filters" {
        val query = MetricAggregateQueryBuilder.forMetric("segmentation_duration").build()

        query.sql shouldBe "SELECT AVG(metric_value) AS value FROM metrics WHERE metric_name = :metricName"
        query.params shouldContainExactly mapOf("metricName" to "segmentation_duration")
        query.hasGroupBy shouldBe false
    }

    "aggregation MAX with accountUid and userUid filters" {
        val accountUid = UUID.fromString("00000000-0000-0000-0000-000000000001")
        val userUid = UUID.fromString("00000000-0000-0000-0000-000000000002")
        val query = MetricAggregateQueryBuilder.forMetric("segmentation_duration")
            .withAggregation(MetricAggregation.MAX)
            .withAccountUid(accountUid)
            .withUserUid(userUid)
            .build()

        query.sql shouldBe "SELECT MAX(metric_value) AS value FROM metrics " +
            "WHERE metric_name = :metricName AND account_uid = :accountUid AND user_uid = :userUid"
        query.params shouldContainExactly mapOf(
            "metricName" to "segmentation_duration",
            "accountUid" to accountUid,
            "userUid" to userUid,
        )
    }

    "aggregation P95 — correct PERCENTILE_CONT expression" {
        val query = MetricAggregateQueryBuilder.forMetric("latency")
            .withAggregation(MetricAggregation.P95)
            .build()

        query.sql shouldBe "SELECT PERCENTILE_CONT(0.95) WITHIN GROUP (ORDER BY metric_value) AS value " +
            "FROM metrics WHERE metric_name = :metricName"
        query.params["metricName"] shouldBe "latency"
    }

    "groupBy DAY — adds DATE_TRUNC, GROUP BY, ORDER BY" {
        val query = MetricAggregateQueryBuilder.forMetric("segmentation_duration")
            .withGroupBy(MetricGroupBy.DAY)
            .build()

        query.sql shouldBe "SELECT DATE_TRUNC('day', created_at) AS period, AVG(metric_value) AS value " +
            "FROM metrics WHERE metric_name = :metricName " +
            "GROUP BY period ORDER BY period"
        query.hasGroupBy shouldBe true
    }

    "groupBy MONTH with date range from/to" {
        val query = MetricAggregateQueryBuilder.forMetric("segmentation_duration")
            .withGroupBy(MetricGroupBy.MONTH)
            .withFrom("2024-01-01")
            .withTo("2024-03-31")
            .build()

        query.sql shouldBe "SELECT DATE_TRUNC('month', created_at) AS period, AVG(metric_value) AS value " +
            "FROM metrics WHERE metric_name = :metricName " +
            "AND created_at >= :from::date AND created_at < (:to::date + interval '1 day') " +
            "GROUP BY period ORDER BY period"
        query.params shouldContainExactly mapOf(
            "metricName" to "segmentation_duration",
            "from" to "2024-01-01",
            "to" to "2024-03-31",
        )
    }

    "only from without to — only lower bound condition" {
        val query = MetricAggregateQueryBuilder.forMetric("segmentation_duration")
            .withFrom("2024-06-01")
            .build()

        query.sql shouldBe "SELECT AVG(metric_value) AS value FROM metrics " +
            "WHERE metric_name = :metricName AND created_at >= :from::date"
        query.params shouldContainExactly mapOf(
            "metricName" to "segmentation_duration",
            "from" to "2024-06-01",
        )
    }

    "preAggregateBySession with groupBy DAY and AVG — wraps in subquery with SUM inner and AVG outer" {
        val accountUid = UUID.fromString("00000000-0000-0000-0000-000000000001")
        val query = MetricAggregateQueryBuilder.forMetric("session_duration")
            .withAggregation(MetricAggregation.AVG)
            .withGroupBy(MetricGroupBy.DAY)
            .withAccountUid(accountUid)
            .withPreAggregateBySession(true)
            .build()

        query.sql shouldBe "SELECT period, AVG(session_value) AS value " +
            "FROM (SELECT session_id, DATE_TRUNC('day', created_at) AS period, SUM(metric_value) AS session_value " +
            "FROM metrics WHERE metric_name = :metricName AND account_uid = :accountUid " +
            "GROUP BY session_id, period) s " +
            "GROUP BY period ORDER BY period"
        query.params shouldContainExactly mapOf(
            "metricName" to "session_duration",
            "accountUid" to accountUid,
        )
        query.hasGroupBy shouldBe true
    }
})
