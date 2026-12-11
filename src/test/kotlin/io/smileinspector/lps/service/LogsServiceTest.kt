package io.smileinspector.lps.service

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.smileinspector.lps.dto.LogItemDto
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import java.util.UUID

class LogsServiceTest : StringSpec({

    val logsService = LogsService()

    "should log info with correct MDC fields" {
        val logger = LoggerFactory.getLogger(LogsService::class.java) as Logger
        val listAppender = ListAppender<ILoggingEvent>()
        listAppender.start()
        logger.addAppender(listAppender)

        val trace = UUID.fromString("00000000-0000-0000-0000-000000000123")
        val span = UUID.fromString("00000000-0000-0000-0000-000000000456")

        val logRecord = LogItemDto(
            serviceName = "LCS",
            serviceVersion = "1.2.3",
            environment = "dev",
            platform = "desktop",
            logLevel = "info",
            message = "User clicked button",
            traceId = trace,
            spanId = span,
            customFields = mapOf(
                "caseId" to "case121",
                "feature.flag" to "dark-mode"
            )
        )

        logsService.saveOneLog(logRecord)

        val events = listAppender.list
        events.shouldHaveSize(1)

        val event = events[0]

        event.level shouldBe Level.INFO
        event.formattedMessage shouldBe "User clicked button"

        val mdc = event.mdcPropertyMap
        mdc["client.service.name"] shouldBe "LCS"
        mdc["client.service.version"] shouldBe "1.2.3"
        mdc["client.environment"] shouldBe "dev"
        mdc["client.platform"] shouldBe "desktop"
        mdc["client.log.level"] shouldBe "INFO"
        mdc["trace.id"] shouldBe trace.toString()
        mdc["span.id"] shouldBe span.toString()
        mdc["client.caseId"] shouldBe "case121"
        mdc["client.feature.flag"] shouldBe "dark-mode"

        MDC.get("client.service.name").shouldBeNull()
        MDC.get("client.caseId").shouldBeNull()
        MDC.get("client.feature.flag").shouldBeNull()
        MDC.get("trace.id").shouldBeNull()
        MDC.get("span.id").shouldBeNull()

        logger.detachAppender(listAppender)
    }

    "should log warn with different fields and mixed-case level" {
        val logger = LoggerFactory.getLogger(LogsService::class.java) as Logger
        val listAppender = ListAppender<ILoggingEvent>()
        listAppender.start()
        logger.addAppender(listAppender)

        val logRecord = LogItemDto(
            serviceName = "smileinspector",
            serviceVersion = "v1.10.9",
            environment = "prod",
            platform = "win64",
            logLevel = "wArN", // mixed case to ensure uppercasing
            message = "Something happened",
            traceId = null,
            spanId = null,
        )

        logsService.saveOneLog(logRecord)

        val events = listAppender.list
        events.shouldHaveSize(1)

        val event = events[0]
        event.level shouldBe Level.WARN
        event.formattedMessage shouldBe "Something happened"

        val mdc = event.mdcPropertyMap
        mdc["client.service.name"] shouldBe "smileinspector"
        mdc["client.service.version"] shouldBe "v1.10.9"
        mdc["client.environment"] shouldBe "prod"
        mdc["client.platform"] shouldBe "win64"
        mdc["client.log.level"] shouldBe "WARN"

        mdc["trace.id"].shouldBeNull()
        mdc["span.id"].shouldBeNull()

        MDC.get("client.service.name").shouldBeNull()
        MDC.get("trace.id").shouldBeNull()
        MDC.get("span.id").shouldBeNull()

        logger.detachAppender(listAppender)
    }

    "should not log anything for empty list in saveAllLogs" {
        val logger = LoggerFactory.getLogger(LogsService::class.java) as Logger
        val listAppender = ListAppender<ILoggingEvent>()
        listAppender.start()
        logger.addAppender(listAppender)

        logsService.saveAllLogs(emptyList())

        val events = listAppender.list
        events.shouldHaveSize(0)

        MDC.get("client.service.name").shouldBeNull()
        MDC.get("trace.id").shouldBeNull()
        MDC.get("span.id").shouldBeNull()

        logger.detachAppender(listAppender)
    }
})
