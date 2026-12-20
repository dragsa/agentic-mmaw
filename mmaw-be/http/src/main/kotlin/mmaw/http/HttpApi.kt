package mmaw.http

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing

/** Installs the REST API described in `openapi.yaml`. */
fun Application.httpApi() {
    install(ContentNegotiation) { json() }
    routing { healthRoutes() }
}
