package mmaw.app

import mmaw.storage.Storage
import org.koin.dsl.module
import org.koin.dsl.onClose

/** The whole object graph: adapters from storage and external are bound to ports from core here. */
fun appModule(config: AppConfig) =
    module {
        single(createdAtStart = true) { Storage.open(config.storage) } onClose { it?.close() }
    }
