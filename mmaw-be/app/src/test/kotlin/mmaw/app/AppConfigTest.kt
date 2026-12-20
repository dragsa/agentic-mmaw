package mmaw.app

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class AppConfigTest :
    FunSpec({
        val complete =
            mapOf(
                "DB_URL" to "jdbc:postgresql://localhost:5432/test",
                "DB_USER" to "test-user",
                "DB_PASSWORD" to "test-password",
            )

        test("maps the environment to the database config") {
            val database = loadConfig(complete).getOrNull().shouldNotBeNull().database

            database.url shouldBe "jdbc:postgresql://localhost:5432/test"
            database.user shouldBe "test-user"
            database.password shouldBe "test-password"
        }

        test("reports every missing or blank variable at once") {
            val missing = loadConfig(complete - "DB_URL" + ("DB_PASSWORD" to " ")).leftOrNull()

            missing.shouldNotBeNull().map { it.name } shouldBe listOf("DB_URL", "DB_PASSWORD")
        }
    })
