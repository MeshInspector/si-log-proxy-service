package io.smileinspector.lps.service

import io.smileinspector.lps.dto.LogItemDto
import jakarta.inject.Singleton
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import kotlin.collections.forEach

private const val PREFIX_FIELD_NAME = "client"

@Singleton
open class LogsService {
    private val log = LoggerFactory.getLogger(this::class.java)

    private companion object {
        private const val MDC_CLIENT_SERVICE_NAME = "$PREFIX_FIELD_NAME.service.name"
        private const val MDC_CLIENT_SERVICE_VERSION = "$PREFIX_FIELD_NAME.service.version"
        private const val MDC_CLIENT_ENVIRONMENT = "$PREFIX_FIELD_NAME.environment"
        private const val MDC_CLIENT_PLATFORM = "$PREFIX_FIELD_NAME.platform"
        private const val MDC_CLIENT_LOG_LEVEL = "$PREFIX_FIELD_NAME.log.level"
        private const val MDC_TRACE_ID = "trace.id"
        private const val MDC_SPAN_ID = "span.id"

        private const val LEVEL_TRACE = "TRACE"
        private const val LEVEL_DEBUG = "DEBUG"
        private const val LEVEL_WARN = "WARN"
        private const val LEVEL_ERROR = "ERROR"
    }

    open fun saveAllLogs(logs: List<LogItemDto>) {
        logs.forEach {
            saveOneLog(it)
        }
    }

    fun saveOneLog(logRecord: LogItemDto) {
        // TODO: Consider using timestamp from logRecord
        val closableList = mutableListOf<AutoCloseable>(
            MDC.putCloseable(MDC_CLIENT_SERVICE_NAME, logRecord.serviceName),
            MDC.putCloseable(MDC_CLIENT_SERVICE_VERSION, logRecord.serviceVersion),
            MDC.putCloseable(MDC_CLIENT_ENVIRONMENT, logRecord.environment),
            MDC.putCloseable(MDC_CLIENT_PLATFORM, logRecord.platform),
            MDC.putCloseable(MDC_CLIENT_LOG_LEVEL, logRecord.logLevel.uppercase())
        )
        logRecord.traceId?.let { closableList += MDC.putCloseable(MDC_TRACE_ID, it.toString()) }
        logRecord.spanId?.let { closableList += MDC.putCloseable(MDC_SPAN_ID, it.toString()) }

        logRecord.customFields?.forEach { (key, value) ->
            closableList += MDC.putCloseable("$PREFIX_FIELD_NAME.$key", value)
        }

        try {
            when (logRecord.logLevel.uppercase()) {
                LEVEL_TRACE -> log.trace(logRecord.message)
                LEVEL_DEBUG -> log.debug(logRecord.message)
                LEVEL_WARN  -> log.warn(logRecord.message)
                LEVEL_ERROR -> log.error(logRecord.message)
                else    -> log.info(logRecord.message)
            }
        } finally {
            closableList.forEach { it.close() }
        }
    }
}