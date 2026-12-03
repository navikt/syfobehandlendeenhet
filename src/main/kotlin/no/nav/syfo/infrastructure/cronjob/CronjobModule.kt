package no.nav.syfo.infrastructure.cronjob

import no.nav.syfo.ApplicationState
import no.nav.syfo.Environment
import no.nav.syfo.launchBackgroundTask
import no.nav.syfo.application.EnhetService
import no.nav.syfo.application.IEnhetRepository
import no.nav.syfo.infrastructure.client.syfooversiktsrv.SyfooversiktsrvClient
import no.nav.syfo.infrastructure.kafka.OppfolgingsenhetProducer
import no.nav.syfo.infrastructure.clients.leaderelection.LeaderPodClient

fun launchCronjobs(
    applicationState: ApplicationState,
    environment: Environment,
    enhetService: EnhetService,
    repository: IEnhetRepository,
    syfooversiktsrvClient: SyfooversiktsrvClient,
    oppfolgingsenhetProducer: OppfolgingsenhetProducer,
) {
    val leaderPodClient = LeaderPodClient(
        electorPath = environment.electorPath
    )
    val cronjobRunner = CronjobRunner(
        applicationState = applicationState,
        leaderPodClient = leaderPodClient,
    )
    val cronjobs = mutableListOf<Cronjob>()

    cronjobs.add(
        RemoveOppfolgingsenhetCronjob(
            enhetService = enhetService,
            repository = repository,
        )
    )
    cronjobs.add(
        PublishOppfolgingsenhetCronjob(
            repository = repository,
            producer = oppfolgingsenhetProducer,
        )
    )

    cronjobs.forEach {
        launchBackgroundTask(
            applicationState = applicationState,
        ) {
            cronjobRunner.start(cronjob = it)
        }
    }
}
