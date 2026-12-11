package io.smileinspector.lps.controller

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpStatus
import io.micronaut.http.MediaType
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.http.client.exceptions.HttpClientResponseException
import io.micronaut.test.extensions.kotest5.annotation.MicronautTest
import io.smileinspector.lps.dto.MetricAggregateResultDto
import io.smileinspector.lps.dto.MetricItemDto
import io.smileinspector.lps.dto.SaveMetricsRequestDto
import io.smileinspector.lps.repository.MetricRepository
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

@MicronautTest
class MetricsControllerTest(
    @param:Client("/") private val httpClient: HttpClient,
    private val metricRepository: MetricRepository,
) : StringSpec({

    fun postMetrics(items: List<MetricItemDto>) {
        val request = HttpRequest.POST("/v1/metrics", SaveMetricsRequestDto(items = items))
            .bearerAuth("test-token")
            .contentType(MediaType.APPLICATION_JSON_TYPE)
        val response = httpClient.toBlocking().exchange(request, Any::class.java)
        response.status shouldBe HttpStatus.CREATED
    }

    fun getMetrics(params: Map<String, String?>): List<MetricAggregateResultDto> {
        val query = params.entries
            .filter { it.value != null }
            .joinToString("&") { "${it.key}=${it.value}" }
        val request = HttpRequest.GET<Any>("/v1/metrics?$query")
            .bearerAuth("test-token")
        return httpClient.toBlocking().retrieve(request, Array<MetricAggregateResultDto>::class.java).toList()
    }

    "POST metrics then GET with AVG aggregation returns correct average" {
        val metricName = "segmentation_duration_${UUID.randomUUID()}"
        val now = OffsetDateTime.now(ZoneOffset.UTC)

        postMetrics(listOf(
            MetricItemDto(timestamp = now, serviceName = "app", metricName = metricName, metricValue = 10.0),
            MetricItemDto(timestamp = now, serviceName = "app", metricName = metricName, metricValue = 20.0),
            MetricItemDto(timestamp = now, serviceName = "app", metricName = metricName, metricValue = 30.0),
        ))

        val results = getMetrics(mapOf("metricName" to metricName, "aggregation" to "AVG"))

        results shouldHaveSize 1
        results[0].value!! shouldBe (20.0 plusOrMinus 0.001)
    }

    "POST metrics on different days then GET with groupBy=DAY returns one result per day" {
        val metricName = "session_length_${UUID.randomUUID()}"
        val day1 = OffsetDateTime.of(2024, 3, 10, 12, 0, 0, 0, ZoneOffset.UTC)
        val day2 = OffsetDateTime.of(2024, 3, 11, 12, 0, 0, 0, ZoneOffset.UTC)

        postMetrics(listOf(
            MetricItemDto(timestamp = day1, serviceName = "app", metricName = metricName, metricValue = 5.0),
            MetricItemDto(timestamp = day1, serviceName = "app", metricName = metricName, metricValue = 7.0),
            MetricItemDto(timestamp = day2, serviceName = "app", metricName = metricName, metricValue = 15.0),
        ))

        val results = getMetrics(mapOf(
            "metricName" to metricName,
            "aggregation" to "AVG",
            "groupBy" to "DAY",
        ))

        results shouldHaveSize 2
        results.forEach { it.period shouldNotBe null }
        val values = results.mapNotNull { it.value }.sorted()
        values[0] shouldBe (6.0 plusOrMinus 0.001)   // avg(5, 7)
        values[1] shouldBe (15.0 plusOrMinus 0.001)
    }

    "POST metrics then GET filtered by token accountUid returns results, foreign accountUid returns 403" {
        val metricName = "api_calls_${UUID.randomUUID()}"
        val tokenAccountUid = "00000000-0000-0000-0000-000000000002"
        val now = OffsetDateTime.now(ZoneOffset.UTC)

        postMetrics(listOf(
            MetricItemDto(timestamp = now, serviceName = "app", metricName = metricName, metricValue = 42.0),
        ))

        val results = getMetrics(mapOf(
            "metricName" to metricName,
            "accountUid" to tokenAccountUid,
            "aggregation" to "AVG",
        ))
        results shouldHaveSize 1
        results[0].value!! shouldBe (42.0 plusOrMinus 0.001)

        val ex = shouldThrow<HttpClientResponseException> {
            getMetrics(mapOf(
                "metricName" to metricName,
                "accountUid" to UUID.randomUUID().toString(),
                "aggregation" to "AVG",
            ))
        }
        ex.status shouldBe HttpStatus.FORBIDDEN
    }

    "POST metrics with sessionId then GET with groupBySessionId=true pre-aggregates by session" {
        val metricName = "session_metric_${UUID.randomUUID()}"
        val now = OffsetDateTime.now(ZoneOffset.UTC)

        postMetrics(listOf(
            MetricItemDto(timestamp = now, serviceName = "app", sessionId = "case1", metricName = metricName, metricValue = 3.0),
            MetricItemDto(timestamp = now, serviceName = "app", sessionId = "case1", metricName = metricName, metricValue = 7.0),
            MetricItemDto(timestamp = now, serviceName = "app", sessionId = "case2", metricName = metricName, metricValue = 5.0),
        ))

        val results = getMetrics(mapOf(
            "metricName" to metricName,
            "aggregation" to "AVG",
            "groupBySessionId" to "true",
        ))

        // session case1: SUM = 10, session case2: SUM = 5 → AVG of session sums = 7.5
        results shouldHaveSize 1
        results[0].value!! shouldBe (7.5 plusOrMinus 0.001)
    }

    "POST metrics with customFields then GET filtered by customFieldName and customFieldValue" {
        val metricName = "custom_filter_metric_${UUID.randomUUID()}"
        val now = OffsetDateTime.now(ZoneOffset.UTC)

        postMetrics(listOf(
            MetricItemDto(
                timestamp = now, serviceName = "app", metricName = metricName, metricValue = 10.0,
                customFields = mapOf("browser" to "chrome", "os" to "linux"),
            ),
            MetricItemDto(
                timestamp = now, serviceName = "app", metricName = metricName, metricValue = 20.0,
                customFields = mapOf("browser" to "chrome", "os" to "windows"),
            ),
            MetricItemDto(
                timestamp = now, serviceName = "app", metricName = metricName, metricValue = 30.0,
                customFields = mapOf("browser" to "firefox", "os" to "linux"),
            ),
        ))

        val chromeResults = getMetrics(mapOf(
            "metricName" to metricName,
            "aggregation" to "AVG",
            "customFieldName" to "browser",
            "customFieldValue" to "chrome",
        ))
        chromeResults shouldHaveSize 1
        chromeResults[0].value!! shouldBe (15.0 plusOrMinus 0.001) // avg(10, 20)

        val linuxResults = getMetrics(mapOf(
            "metricName" to metricName,
            "aggregation" to "SUM",
            "customFieldName" to "os",
            "customFieldValue" to "linux",
        ))
        linuxResults shouldHaveSize 1
        linuxResults[0].value!! shouldBe (40.0 plusOrMinus 0.001) // sum(10, 30)

        val noMatchResults = getMetrics(mapOf(
            "metricName" to metricName,
            "aggregation" to "AVG",
            "customFieldName" to "browser",
            "customFieldValue" to "safari",
        ))
        noMatchResults shouldHaveSize 0
    }

    "POST metrics with customFields then verify fields persisted in DB" {
        val metricName = "custom_fields_metric_${UUID.randomUUID()}"
        val now = OffsetDateTime.now(ZoneOffset.UTC)

        postMetrics(listOf(
            MetricItemDto(
                timestamp = now, serviceName = "app", metricName = metricName, metricValue = 1.0,
                customFields = mapOf("browser" to "chrome", "os" to "linux"),
            ),
            MetricItemDto(
                timestamp = now, serviceName = "app", metricName = metricName, metricValue = 2.0,
                customFields = mapOf("browser" to "firefox", "region" to "eu"),
            ),
        ))

        val entities = metricRepository.findByMetricName(metricName).sortedBy { it.metricValue }

        entities shouldHaveSize 2
        entities[0].customFields shouldBe mapOf("browser" to "chrome", "os" to "linux")
        entities[1].customFields shouldBe mapOf("browser" to "firefox", "region" to "eu")
    }
})
