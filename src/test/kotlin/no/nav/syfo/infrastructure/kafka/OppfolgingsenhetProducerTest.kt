package no.nav.syfo.infrastructure.kafka

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import no.nav.syfo.infrastructure.database.repository.POppfolgingsenhet
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.clients.producer.RecordMetadata
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.util.UUID
import java.util.concurrent.Future

class OppfolgingsenhetProducerTest {
    private val kafkaProducer = mockk<KafkaProducer<String, KOppfolgingsenhet>>()
    private val record = slot<ProducerRecord<String, KOppfolgingsenhet>>()
    private val producer = OppfolgingsenhetProducer(kafkaProducer)

    @Test
    fun `Publiserer komplett record med nullable enhetId`() {
        val createdAt = OffsetDateTime.now()
        val oppfolgingsenhet = POppfolgingsenhet(
            id = 1,
            uuid = UUID.randomUUID(),
            personident = "12345678901",
            oppfolgingsenhet = null,
            behandlendeEnhetFra = null,
            behandlendeEnhetTil = null,
            veilederident = "Z123456",
            createdAt = createdAt,
        )
        every { kafkaProducer.send(capture(record)) } returns mockk<Future<RecordMetadata>>(relaxed = true)

        producer.send(oppfolgingsenhet)

        assertEquals(OppfolgingsenhetProducer.OPPFOLGINGSENHET_TOPIC, record.captured.topic())
        assertEquals("12345678901", record.captured.value().personident)
        assertNull(record.captured.value().enhetId)
        assertEquals("Z123456", record.captured.value().veilederident)
        assertEquals(createdAt, record.captured.value().createdAt)
    }
}
