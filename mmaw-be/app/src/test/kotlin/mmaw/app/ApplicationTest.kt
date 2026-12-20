package mmaw.app

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import mmaw.data.DatabaseConfig
import org.testcontainers.postgresql.PostgreSQLContainer

// The image docker-compose.yaml runs: keep the two in step.
private const val POSTGRES_IMAGE = "postgres:17-alpine"

class ApplicationTest :
    FunSpec({
        val postgres = PostgreSQLContainer(POSTGRES_IMAGE)

        beforeSpec { postgres.start() }
        afterSpec { postgres.stop() }

        test("all modules assemble into a running application") {
            testApplication {
                application {
                    mmaw(AppConfig(DatabaseConfig(postgres.jdbcUrl, postgres.username, postgres.password)))
                }

                client.get("/health").status shouldBe HttpStatusCode.OK
            }
        }
    })
