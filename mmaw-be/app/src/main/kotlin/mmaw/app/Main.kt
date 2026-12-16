package mmaw.app

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import mmaw.web.web
import org.koin.ktor.plugin.Koin

private const val PORT = 8080

fun main() {
    val config = AppConfig.fromEnv(System.getenv())
    embeddedServer(Netty, port = PORT) { mmaw(config) }.start(wait = true)
}

private fun Application.mmaw(config: AppConfig) {
    install(Koin) { modules(appModule(config)) }
    web()
}
