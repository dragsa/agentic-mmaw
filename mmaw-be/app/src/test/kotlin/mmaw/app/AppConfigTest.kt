package mmaw.app

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AppConfigTest :
    FunSpec({
        val env = mapOf("DB_URL" to "jdbc:postgresql://db/test", "DB_USER" to "user", "DB_PASSWORD" to "secret")

        test("reads storage settings") {
            val config = AppConfig.fromEnv(env)

            config.storage.url shouldBe "jdbc:postgresql://db/test"
            config.storage.user shouldBe "user"
            config.storage.password shouldBe "secret"
        }

        test("names every missing variable at once") {
            val failure = shouldThrow<IllegalArgumentException> { AppConfig.fromEnv(env - "DB_URL" - "DB_PASSWORD") }

            failure.message shouldBe "Missing environment variables: DB_URL, DB_PASSWORD"
        }
    })
