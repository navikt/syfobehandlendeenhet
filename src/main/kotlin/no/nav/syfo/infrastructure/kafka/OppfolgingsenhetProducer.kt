package no.nav.syfo.infrastructure.kafka

import no.nav.syfo.infrastructure.database.repository.POppfolgingsenhet
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerRecord
import org.slf4j.LoggerFactory
import java.util.UUID

class OppfolgingsenhetProducer(
    private val kafkaProducer: KafkaProducer<String, KOppfolgingsenhet>,
) {
    fun send(oppfolgingsenhet: POppfolgingsenhet) {
        val key = UUID.nameUUIDFromBytes(oppfolgingsenhet.personident.toByteArray()).toString()
        try {
            kafkaProducer.send(
                ProducerRecord(
                    OPPFOLGINGSENHET_TOPIC,
                    key,
                    KOppfolgingsenhet(
                        personident = oppfolgingsenhet.personident,
                        enhetId = oppfolgingsenhet.oppfolgingsenhet,
                        veilederident = oppfolgingsenhet.veilederident,
                        createdAt = oppfolgingsenhet.createdAt,
                    ),
                )
            ).also { it.get() }
        } catch (e: Exception) {
            log.error(
                "Failed to send oppfolgingsenhet for uuid=${oppfolgingsenhet.uuid}, kafkaKey=$key",
                e,
            )
            throw e
        }
    }

    companion object {
        const val OPPFOLGINGSENHET_TOPIC = "teamsykefravr.oppfolgingsenhet"
        private val log = LoggerFactory.getLogger(OppfolgingsenhetProducer::class.java)
    }
}
