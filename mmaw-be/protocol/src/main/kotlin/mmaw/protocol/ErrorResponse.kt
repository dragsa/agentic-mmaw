package mmaw.protocol

import kotlinx.serialization.Serializable

/** Error body of every failed call; lists all problems found, not just the first. */
@Serializable
data class ErrorResponse(
    val errors: List<ErrorDetail>,
)

/** [code] is stable and meant for programs, [message] for people. [field] names the offending input, if any. */
@Serializable
data class ErrorDetail(
    val code: String,
    val message: String,
    val field: String? = null,
)
