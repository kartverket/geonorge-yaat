package no.kartverket.geonorge.yaat
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.openapi.OpenApiInfo
import io.ktor.openapi.jsonSchema
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.response.respond
import io.ktor.server.response.respondRedirect
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.get
import io.ktor.server.routing.openapi.OpenApiDocSource
import io.ktor.server.routing.openapi.describe
import io.ktor.server.routing.routing
import io.ktor.server.routing.routingRoot
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

fun Application.configureRouting(repository: Repository) {
    install(ContentNegotiation) { json() }
    install(StatusPages) {
        exception<IllegalArgumentException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, "Invalid id")
        }
    }
    routing {
        swaggerUI("/swagger") {
            info = OpenApiInfo("YAAT API", "1.0.0")
            source =
                OpenApiDocSource.Routing(ContentType.Application.Json) {
                    routingRoot.descendants().filterNot {
                        "/swagger" in
                            it.toString()
                    }
                }
        }
        get("/swagger/index.html") { call.respondRedirect("/swagger") }
        listRoute("/policies", repository::policies)
        listRoute("/data", repository::data)
        byIdRoute("/metadata", repository::metadata)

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

private inline fun <reified T : Any> Route.listRoute(
    path: String,
    crossinline list: () -> List<T>,
) {
    get(path) { call.respond(list()) }.describe {
        summary = "List $path"
        responses {
            HttpStatusCode.OK {
                description = "All entries"
                schema = jsonSchema<List<T>>()
            }
        }
    }
}

@OptIn(ExperimentalUuidApi::class)
private inline fun <reified T : Any> Route.byIdRoute(
    path: String,
    crossinline find: (Uuid) -> T?,
) {
    get("$path/{id}") {
        val id = Uuid.parse(call.parameters["id"].orEmpty())
        call.respondOrNotFound(find(id))
    }.describe {
        summary = "Get one entry from $path by id"
        parameters {
            path("id") {
                description = "UUID of the entry"
                required = true
            }
        }
        responses {
            HttpStatusCode.OK {
                description = "The entry"
                schema = jsonSchema<T>()
            }
            HttpStatusCode.NotFound { description = "No entry with that id" }
            HttpStatusCode.BadRequest { description = "Malformed id" }
        }
    }
}

private suspend inline fun <reified T : Any> RoutingCall.respondOrNotFound(value: T?) {
    if (value == null) respond(HttpStatusCode.NotFound, "Not found") else respond(value)
}
