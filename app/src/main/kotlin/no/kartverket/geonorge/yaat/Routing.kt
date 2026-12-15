package no.kartverket.geonorge.yaat
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText(
                """
       **** Y A A S  Q U E E N ****

                 .-“”"“-.
                /  _  _  \
               |  ◕  ◕   |
               |    ᴗ     |
                \  \__/  /
                 ‘------’
                 /|    |\
                / |    | \
               /  |    |  \
                  |    |
                 /      \
                /________\

            .----------------.
           /                  \
          |     YAS YAAT!     |
           \                  /
            ‘----------------’

         SLAY THE GEOSPATIAL DATA                        
            """,
            )
        }
    }
}
