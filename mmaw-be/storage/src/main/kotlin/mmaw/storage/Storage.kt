package mmaw.storage

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database

class StorageConfig(
    val url: String,
    val user: String,
    val password: String,
)

/** Owns the connection pool. Opening it brings the schema up to date. */
class Storage private constructor(
    private val dataSource: HikariDataSource,
) : AutoCloseable {
    internal val database: Database = Database.connect(dataSource)

    override fun close() = dataSource.close()

    companion object {
        fun open(config: StorageConfig): Storage {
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
            return Storage(dataSource)
        }
    }
}
