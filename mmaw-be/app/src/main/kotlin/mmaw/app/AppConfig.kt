package mmaw.app

import arrow.core.Either
import arrow.core.NonEmptyList
import arrow.core.raise.Raise
import arrow.core.raise.either
import arrow.core.raise.ensureNotNull
import arrow.core.raise.zipOrAccumulate
import mmaw.data.DatabaseConfig

class AppConfig(
    val database: DatabaseConfig,
)

data class MissingVariable(
    val name: String,
)

/** Builds the configuration of all modules, or reports every missing variable at once. */
fun loadConfig(environment: Map<String, String>): Either<NonEmptyList<MissingVariable>, AppConfig> =
    either {
        zipOrAccumulate(
            { required(environment, "DB_URL") },
            { required(environment, "DB_USER") },
            { required(environment, "DB_PASSWORD") },
        ) { url, user, password ->
            AppConfig(DatabaseConfig(url, user, password))
        }
    }

private fun Raise<MissingVariable>.required(
    environment: Map<String, String>,
    name: String,
): String = ensureNotNull(environment[name]?.takeIf { it.isNotBlank() }) { MissingVariable(name) }
