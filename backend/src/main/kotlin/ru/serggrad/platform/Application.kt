package ru.serggrad.platform

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.CancellationException
import ru.serggrad.platform.database.DatabaseConfig
import ru.serggrad.platform.project.ApiError
import ru.serggrad.platform.project.PostgresProjectRepository
import ru.serggrad.platform.project.ProjectRepository
import ru.serggrad.platform.project.projectRoutes

fun main() {
    val host = System.getenv("HOST") ?: "127.0.0.1"
    val portText = System.getenv("PORT") ?: "8080"
    val port = portText.toIntOrNull()
    require(port != null && port in 1..65535) {
        "PORT must be an integer between 1 and 65535"
    }

    embeddedServer(Netty, host = host, port = port) {
        module()
    }.start(wait = true)
}

private fun postgresRepository(): ProjectRepository {
    val config = DatabaseConfig.fromEnvironment()
    return PostgresProjectRepository(config::openConnection).also { it.initialize() }
}

fun Application.module(repository: ProjectRepository = postgresRepository()) {
    install(ContentNegotiation) { json() }
    install(StatusPages) {
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ApiError("INVALID_REQUEST", "Expected JSON with a string field 'name'"))
        }
        exception<ContentTransformationException> { call, _ ->
            call.respond(HttpStatusCode.UnsupportedMediaType, ApiError("UNSUPPORTED_MEDIA_TYPE", "Use Content-Type: application/json"))
        }
        exception<Exception> { call, cause ->
            if (cause is CancellationException) throw cause
            this@module.log.error("Request failed", cause)
            call.respond(HttpStatusCode.InternalServerError, ApiError("INTERNAL_ERROR", "An internal server error occurred"))
        }
    }
    routing {
        get("/health") {
            call.respondText("OK", ContentType.Text.Plain)
        }
        projectRoutes(repository)
    }
}
