package mmaw.app

import mmaw.storage.StorageConfig

class AppConfig(
    val storage: StorageConfig,
) {
    companion object {
        fun fromEnv(env: Map<String, String>): AppConfig {
            val missing = listOf("DB_URL", "DB_USER", "DB_PASSWORD").filter { env[it].isNullOrBlank() }
            require(missing.isEmpty()) { "Missing environment variables: ${missing.joinToString()}" }
            return AppConfig(
                storage =
                    StorageConfig(
                        url = env.getValue("DB_URL"),
                        user = env.getValue("DB_USER"),
                        password = env.getValue("DB_PASSWORD"),
                    ),
            )
        }
    }
}
