package no.nav.syfo

import kotlinx.coroutines.*
import no.nav.syfo.util.Unbounded
import org.slf4j.Logger
import org.slf4j.LoggerFactory

private val log: Logger = LoggerFactory.getLogger("no.nav.syfo.application")

@OptIn(DelicateCoroutinesApi::class)
fun launchBackgroundTask(
    applicationState: ApplicationState,
    action: suspend CoroutineScope.() -> Unit,
): Job = GlobalScope.launch(Dispatchers.Unbounded) {
    try {
        action()
    } catch (ex: Exception) {
        log.error("Exception received while launching background task. Terminating application.", ex)
    } finally {
        applicationState.alive = false
        applicationState.ready = false
    }
}
