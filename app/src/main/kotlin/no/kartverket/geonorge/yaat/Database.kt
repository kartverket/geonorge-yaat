package no.kartverket.geonorge.yaat

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import javax.sql.DataSource

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
) {
    companion object {
        fun fromEnv(): DatabaseConfig =
            DatabaseConfig(
                url = System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5432/yaat",
                user = System.getenv("DB_USER") ?: "yaat",
                password = System.getenv("DB_PASSWORD") ?: "yaat",
            )
    }
}

fun connectDatabase(config: DatabaseConfig): Database {
    val dataSource: DataSource =
        HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = config.url
                username = config.user
                password = config.password
            },
        )
    Flyway
        .configure()
        .dataSource(dataSource)
        .load()
        .migrate()
    return Database.connect(dataSource)
}
