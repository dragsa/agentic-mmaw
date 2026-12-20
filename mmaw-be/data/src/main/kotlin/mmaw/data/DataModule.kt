package mmaw.data

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import mmaw.core.TransactionRunner
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

/** Umbrella Koin module of `data`. Starting it connects to the database and migrates it. */
fun dataModule(config: DatabaseConfig): Module =
    module {
        includes(databaseModule(config))
    }

private fun databaseModule(config: DatabaseConfig): Module =
    module {
        single(createdAtStart = true) { migratedDataSource(config) } onClose { it?.close() }
        single { Database.connect(get<HikariDataSource>()) }
        single<TransactionRunner> { ExposedTransactionRunner(get()) }
    }

private fun migratedDataSource(config: DatabaseConfig): HikariDataSource {
    val dataSource =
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
    return dataSource
}
