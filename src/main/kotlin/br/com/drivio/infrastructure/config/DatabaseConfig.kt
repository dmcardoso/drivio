package br.com.drivio.infrastructure.config

import br.com.drivio.infrastructure.database.Brands
import br.com.drivio.infrastructure.database.Purchases
import br.com.drivio.infrastructure.database.Vehicles
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.ApplicationEnvironment
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseConfig {
    fun configureDatabase(environment: ApplicationEnvironment): Database {
        val databaseUrl = environment.config.property("database.url").getString()
        val username = environment.config.property("database.user").getString()
        val password = environment.config.property("database.password").getString()

        val config =
            HikariConfig().apply {
                jdbcUrl = databaseUrl
                this.username = username
                this.password = password

                driverClassName =
                    when {
                        databaseUrl.contains("postgresql") -> "org.postgresql.Driver"
                        databaseUrl.contains("h2") -> "org.h2.Driver"
                        else -> throw IllegalArgumentException("Unsupported database type in URL: $databaseUrl")
                    }

                maximumPoolSize = 10
                minimumIdle = 5
                connectionTimeout = 30000
                idleTimeout = 600000
                maxLifetime = 1800000
            }

        val dataSource = HikariDataSource(config)
        val database = Database.connect(dataSource)

        transaction(database) {
            SchemaUtils.createMissingTablesAndColumns(Brands, Vehicles, Purchases)
        }

        return database
    }
}
