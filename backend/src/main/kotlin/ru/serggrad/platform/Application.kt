package ru.serggrad.platform

import io.ktor.http.ContentType
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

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

fun Application.module() {
    routing {
        get("/health") {
            call.respondText("OK", ContentType.Text.Plain)
        }
    }
}
