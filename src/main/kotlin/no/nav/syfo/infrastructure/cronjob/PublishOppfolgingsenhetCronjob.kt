package no.nav.syfo.infrastructure.cronjob

import no.nav.syfo.application.IEnhetRepository
import no.nav.syfo.infrastructure.kafka.OppfolgingsenhetProducer
import org.slf4j.LoggerFactory

class PublishOppfolgingsenhetCronjob(
    private val repository: IEnhetRepository,
    private val producer: OppfolgingsenhetProducer,
) : Cronjob {
    override val initialDelayMinutes: Long = 1
    override val intervalDelayMinutes: Long = 10

    override suspend fun run(): List<Result<Any>> {
        val results = mutableListOf<Result<Any>>()
        for (oppfolgingsenhet in repository.getUnpublishedOppfolgingsenheter()) {
            try {
                producer.send(oppfolgingsenhet)
                repository.markOppfolgingsenhetPublished(oppfolgingsenhet.uuid)
                results.add(Result.success(oppfolgingsenhet.uuid))
            } catch (e: Exception) {
                log.error("Failed to publish oppfolgingsenhet", e)
                results.add(Result.failure(e))
                break
            }
        }
        return results
    }

    companion object {
        private val log = LoggerFactory.getLogger(PublishOppfolgingsenhetCronjob::class.java)
    }
}
