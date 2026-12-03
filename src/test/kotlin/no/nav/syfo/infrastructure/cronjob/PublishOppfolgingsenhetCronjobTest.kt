package no.nav.syfo.infrastructure.cronjob

import io.mockk.clearAllMocks
import io.mockk.mockk
import io.mockk.every
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import no.nav.syfo.infrastructure.database.repository.EnhetRepository
import no.nav.syfo.infrastructure.kafka.OppfolgingsenhetProducer
import no.nav.syfo.testhelper.ExternalMockEnvironment
import no.nav.syfo.testhelper.UserConstants
import no.nav.syfo.testhelper.dropData
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class PublishOppfolgingsenhetCronjobTest {
    private val database = ExternalMockEnvironment.instance.database
    private val repository = EnhetRepository(database)
    private val producer = mockk<OppfolgingsenhetProducer>(relaxed = true)
    private val cronjob = PublishOppfolgingsenhetCronjob(repository, producer)

    @BeforeEach
    fun beforeEach() {
        database.dropData()
    }

    @AfterEach
    fun afterEach() {
        database.dropData()
        clearAllMocks()
    }

    @Test
    fun `Publiserer eksisterende forekomster og markerer dem publisert`() {
        val first = repository.createOppfolgingsenhet(
            personIdent = UserConstants.ARBEIDSTAKER_PERSONIDENT,
            enhetId = null,
            veilederident = UserConstants.VEILEDER_IDENT,
        )
        val second = repository.createOppfolgingsenhet(
            personIdent = UserConstants.ARBEIDSTAKER_PERSONIDENT_2,
            enhetId = null,
            veilederident = UserConstants.VEILEDER_IDENT,
        )

        val results = runBlocking { cronjob.run() }

        assertEquals(2, results.size)
        assertTrue(results.all { it.isSuccess })
        assertTrue(repository.getUnpublishedOppfolgingsenheter().isEmpty())
        verify(exactly = 1) { producer.send(first) }
        verify(exactly = 1) { producer.send(second) }
    }

    @Test
    fun `Stopper ved feil for aa bevare rekkefolgen`() {
        val first = repository.createOppfolgingsenhet(
            personIdent = UserConstants.ARBEIDSTAKER_PERSONIDENT,
            enhetId = null,
            veilederident = UserConstants.VEILEDER_IDENT,
        )
        val second = repository.createOppfolgingsenhet(
            personIdent = UserConstants.ARBEIDSTAKER_PERSONIDENT_2,
            enhetId = null,
            veilederident = UserConstants.VEILEDER_IDENT,
        )
        every { producer.send(first) } throws IllegalStateException("Kafka unavailable")

        val results = runBlocking { cronjob.run() }

        assertEquals(1, results.size)
        assertTrue(results.single().isFailure)
        assertEquals(listOf(first.uuid, second.uuid), repository.getUnpublishedOppfolgingsenheter().map { it.uuid })
        verify(exactly = 0) { producer.send(second) }
    }
}
