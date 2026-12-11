package io.kotest.provided

import io.kotest.core.config.AbstractProjectConfig
import io.kotest.core.spec.IsolationMode
import io.micronaut.test.extensions.kotest5.MicronautKotest5Extension
import io.smileinspector.lps.config.PostgresTestContainer

object ProjectConfig : AbstractProjectConfig() {
    private val postgres = PostgresTestContainer()

    override fun extensions() = listOf(MicronautKotest5Extension)
    override val isolationMode = IsolationMode.SingleInstance

    override suspend fun beforeProject() {
        postgres.start()
    }

    override suspend fun afterProject() {
        postgres.instance.stop()
    }
}
