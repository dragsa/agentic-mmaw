package mmaw.storage

import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.testcontainers.postgresql.PostgreSQLContainer
import java.sql.DriverManager
import kotlin.time.Duration.Companion.seconds

// The image docker-compose.yaml runs: keep the two in step.
private const val POSTGRES_IMAGE = "postgres:17-alpine"

class StorageTest :
    FunSpec({
        val postgres = autoClose(PostgreSQLContainer(POSTGRES_IMAGE))

        beforeSpec { postgres.start() }

        fun open() = Storage.open(StorageConfig(postgres.jdbcUrl, postgres.username, postgres.password))

        test("opens and runs a query") {
            open().use { it.selectOne() shouldBe 1 }
        }

        test("opens again on a database it has already migrated") {
            open().close()

            open().use { it.selectOne() shouldBe 1 }
        }

        test("close releases every pooled connection") {
            val storage = open()
            storage.selectOne()
            postgres.otherConnections() shouldBeGreaterThan 0

            storage.close()

            // The server drops a closed connection with a slight delay.
            eventually(5.seconds) { postgres.otherConnections() shouldBe 0 }
        }
    })

private fun Storage.selectOne(): Int? =
    transaction(database) {
        exec("SELECT 1") { rows ->
            rows.next()
            rows.getInt(1)
        }
    }

/** Counted by the server over a connection of its own, so the pool does not report on itself. */
private fun PostgreSQLContainer.otherConnections(): Int =
    DriverManager.getConnection(jdbcUrl, username, password).use { connection ->
        val rows =
            connection.createStatement().executeQuery(
                """
                SELECT count(*) FROM pg_stat_activity
                WHERE datname = current_database()
                  AND backend_type = 'client backend'
                  AND pid <> pg_backend_pid()
                """.trimIndent(),
            )
        rows.next()
        rows.getInt(1)
    }
