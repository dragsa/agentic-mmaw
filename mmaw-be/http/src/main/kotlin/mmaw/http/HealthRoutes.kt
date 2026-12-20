package mmaw.http

import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import mmaw.protocol.HealthResponse
import mmaw.protocol.HealthStatus

/** Open without an API key: it reaches no service in `core`. */
internal fun Route.healthRoutes() {
    get("/health") {
        call.respond(HealthResponse(HealthStatus.OK))
    }
}
