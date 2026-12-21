package no.kartverket.geonorge.yaat

import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    embeddedServer(Netty, port = 8080) {
        configureRouting(ExposedRepository(connectDatabase(DatabaseConfig.fromEnv())))
    }.start(wait = true)
}
