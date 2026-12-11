package io.smileinspector.lps.config

import io.micronaut.context.annotation.Factory
import jakarta.inject.Singleton
import org.jdbi.v3.core.Jdbi
import org.jdbi.v3.core.kotlin.KotlinPlugin
import java.time.OffsetDateTime
import javax.sql.DataSource

@Factory
class JdbiFactory {

    @Singleton
    fun jdbi(dataSource: DataSource): Jdbi =
        Jdbi.create(dataSource)
            .installPlugin(KotlinPlugin())
            .registerColumnMapper(OffsetDateTime::class.java) { rs, col, _ ->
                rs.getObject(col, OffsetDateTime::class.java)
            }
}
