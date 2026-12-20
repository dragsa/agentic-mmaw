package mmaw.data

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import mmaw.core.TransactionRunner
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.koin.dsl.koinApplication
import org.testcontainers.postgresql.PostgreSQLContainer

// The image docker-compose.yaml runs: keep the two in step.
private const val POSTGRES_IMAGE = "postgres:17-alpine"

private object Notes : Table("notes") {
    val text = text("text")
    override val primaryKey = PrimaryKey(text)
}

class TransactionRunnerTest :
    FunSpec({
        val postgres = PostgreSQLContainer(POSTGRES_IMAGE)
        val koin by lazy {
            koinApplication {
                modules(dataModule(DatabaseConfig(postgres.jdbcUrl, postgres.username, postgres.password)))
            }
        }
        val transactions by lazy { koin.koin.get<TransactionRunner>() }

        suspend fun savedNotes() = transactions.inTransaction { Notes.selectAll().map { it[Notes.text] } }

        beforeSpec {
            postgres.start()
            transactions.inTransaction { SchemaUtils.create(Notes) }
        }
        afterSpec {
            koin.close()
            postgres.stop()
        }

        test("commits when the block returns, rolls back when it throws") {
            transactions.inTransaction { Notes.insert { it[text] = "kept" } }

            shouldThrow<IllegalStateException> {
                transactions.inTransaction {
                    Notes.insert { it[text] = "discarded" }
                    error("boom")
                }
            }

            savedNotes() shouldBe listOf("kept")
        }

        test("does not run the block again after a database error") {
            var runs = 0

            shouldThrow<ExposedSQLException> {
                transactions.inTransaction {
                    runs++
                    repeat(2) { Notes.insert { it[text] = "duplicate" } }
                }
            }

            runs shouldBe 1
        }
    })
