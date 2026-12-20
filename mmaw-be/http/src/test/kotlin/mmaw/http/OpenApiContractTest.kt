package mmaw.http

import com.atlassian.oai.validator.OpenApiInteractionValidator
import com.atlassian.oai.validator.model.Request
import com.atlassian.oai.validator.model.SimpleResponse
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication

class OpenApiContractTest :
    FunSpec({
        val document = OpenApiInteractionValidator.createFor("/openapi.yaml").build()

        test("GET /health matches the OpenAPI document") {
            testApplication {
                application { httpApi() }

                val response = client.get("/health")

                response.status shouldBe HttpStatusCode.OK
                val recorded =
                    SimpleResponse.Builder
                        .status(response.status.value)
                        .withContentType(response.headers[HttpHeaders.ContentType])
                        .withBody(response.bodyAsText())
                        .build()
                document.validateResponse("/health", Request.Method.GET, recorded).messages.shouldBeEmpty()
            }
        }
    })
