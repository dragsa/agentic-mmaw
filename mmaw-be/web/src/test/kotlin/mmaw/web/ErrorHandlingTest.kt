package mmaw.web

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import mmaw.protocol.ErrorDetail
import mmaw.protocol.ErrorResponse

private data class Case(
    val path: String,
    val status: HttpStatusCode,
    val error: ErrorDetail,
)

class ErrorHandlingTest :
    FunSpec({
        context("failures are reported as ErrorResponse without internals") {
            withData(
                nameFn = { it.path },
                Case("/missing", HttpStatusCode.NotFound, ErrorDetail("http_404", "Not Found")),
                Case("/bad", HttpStatusCode.BadRequest, ErrorDetail("http_400", "Bad Request")),
                Case("/broken", HttpStatusCode.InternalServerError, ErrorDetail("http_500", "Internal Server Error")),
            ) { case ->
                testApplication {
                    application {
                        web()
                        routing {
                            get("/bad") { throw BadRequestException("internal detail") }
                            get("/broken") { error("internal detail") }
                        }
                    }

                    val response = client.get(case.path)
                    val body = response.bodyAsText()

                    response.status shouldBe case.status
                    response.contentType()?.withoutParameters() shouldBe ContentType.Application.Json
                    withClue(body) {
                        Json.decodeFromString<ErrorResponse>(body) shouldBe ErrorResponse(listOf(case.error))
                    }
                }
            }
        }
    })
