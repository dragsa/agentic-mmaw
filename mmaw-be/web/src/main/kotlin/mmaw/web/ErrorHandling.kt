package mmaw.web

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.engine.defaultExceptionStatusCode
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import kotlinx.coroutines.CancellationException
import mmaw.protocol.ErrorDetail
import mmaw.protocol.ErrorResponse

internal fun Application.installErrorHandling() {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            if (cause is CancellationException) throw cause
            val status = defaultExceptionStatusCode(cause) ?: HttpStatusCode.InternalServerError
            if (status == HttpStatusCode.InternalServerError) {
                call.application.log.error("Unhandled failure", cause)
            }
            call.respondError(status)
        }
        unhandled { call -> call.respondError(HttpStatusCode.NotFound) }
    }
}

// Only the status goes out: exception messages may expose internals.
private suspend fun ApplicationCall.respondError(status: HttpStatusCode) {
    val error = ErrorDetail(code = "http_${status.value}", message = status.description)
    respond(status, ErrorResponse(listOf(error)))
}
