package io.smileinspector.lps.config

import org.testcontainers.containers.PostgreSQLContainer

class PostgresTestContainer {
    val instance: PostgreSQLContainer<Nothing> = PostgreSQLContainer("postgres:16")

    fun start(): Map<String, String> {
        instance.start()
        System.setProperty("datasources.default.url", instance.jdbcUrl)
        System.setProperty("datasources.default.username", instance.username)
        System.setProperty("datasources.default.password", instance.password)
        return mapOf(
            "jdbcUrl" to instance.jdbcUrl,
            "username" to instance.username,
            "password" to instance.password,
        )
    }
}
