package mmaw.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mmaw.core.TransactionRunner
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction

internal class ExposedTransactionRunner(
    private val database: Database,
) : TransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T =
        withContext(Dispatchers.IO) {
            suspendTransaction(db = database) {
                // Exposed retries on SQL errors by default, which would run the block again.
                maxAttempts = 1
                block()
            }
        }
}
