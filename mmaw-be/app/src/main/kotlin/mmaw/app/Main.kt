package mmaw.app

import arrow.core.getOrElse
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import mmaw.data.dataModule
import mmaw.http.httpApi
import org.koin.ktor.plugin.Koin

private const val PORT = 8080

fun main() {
    val config =
        loadConfig(System.getenv()).getOrElse { missing ->
            error("Missing environment variables: ${missing.joinToString { it.name }}")
        }
    embeddedServer(Netty, port = PORT) { mmaw(config) }.start(wait = true)
}

/** Assembles all modules into one application. */
fun Application.mmaw(config: AppConfig) {
    install(Koin) {
        modules(dataModule(config.database))
    }
    httpApi()
}
