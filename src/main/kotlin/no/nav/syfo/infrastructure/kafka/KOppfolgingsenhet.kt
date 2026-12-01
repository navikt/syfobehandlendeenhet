package no.nav.syfo.infrastructure.kafka

import java.time.OffsetDateTime

data class KOppfolgingsenhet(
    val personident: String,
    val enhetId: String?,
    val veilederident: String,
    val createdAt: OffsetDateTime,
)
