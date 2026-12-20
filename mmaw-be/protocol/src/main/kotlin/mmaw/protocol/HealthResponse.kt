package mmaw.protocol

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    val status: HealthStatus,
)

@Serializable
enum class HealthStatus {
    @SerialName("ok")
    OK,
}
