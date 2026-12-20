package mmaw.core

/**
 * Lets services set transaction boundaries without knowing the database.
 *
 * Keep slow work such as LLM calls and planning outside [inTransaction]: it
 * would hold a pooled connection and locks.
 */
interface TransactionRunner {
    /** Runs [block] once: commits when it returns, rolls back when it throws. */
    suspend fun <T> inTransaction(block: suspend () -> T): T
}
