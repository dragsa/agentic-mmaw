package mmaw.web

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation

/** Installs the HTTP layer. Services from core come in as parameters, so this module needs no DI container. */
fun Application.web() {
    install(ContentNegotiation) { json() }
    installErrorHandling()
}
