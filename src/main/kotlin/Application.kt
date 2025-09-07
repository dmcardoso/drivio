package br.com

import br.com.drivio.infrastructure.config.DatabaseConfig
import br.com.drivio.infrastructure.config.JWTConfig
import br.com.drivio.infrastructure.web.controllers.brandRoutes
import br.com.drivio.infrastructure.web.controllers.purchaseRoutes
import br.com.drivio.infrastructure.web.controllers.vehicleRoutes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.metrics.micrometer.MicrometerMetrics
import io.ktor.server.plugins.callid.CallId
import io.ktor.server.plugins.callid.callIdMdc
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.path
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.micrometer.prometheus.PrometheusConfig
import io.micrometer.prometheus.PrometheusMeterRegistry
import kotlinx.serialization.json.Json
import org.slf4j.event.Level
import java.util.UUID

fun main(args: Array<String>) {
    io.ktor.server.cio.EngineMain
        .main(args)
}

fun Application.module() {
    DatabaseConfig.configureDatabase(environment)

    JWTConfig.configureJWT(this)

    configureMonitoring()
    configureSerialization()
    configureStatusPages()
    configureCallLogging()

    configureRouting()
}

fun Application.configureMonitoring() {
    val appMicrometerRegistry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)

    install(MicrometerMetrics) {
        registry = appMicrometerRegistry
    }

    install(CallId) {
        header(HttpHeaders.XRequestId)
        verify { callId: String ->
            callId.isNotEmpty()
        }
        generate { UUID.randomUUID().toString() }
    }
}

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            },
        )
    }
}

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(text = "500: $cause", status = HttpStatusCode.InternalServerError)
        }
    }
}

fun Application.configureCallLogging() {
    install(CallLogging) {
        level = Level.INFO
        filter { call -> call.request.path().startsWith("/") }
        callIdMdc("call-id")
    }
}

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Drivio API - Sistema de Revenda de Veículos (Cognito Auth)")
        }

        get("/health") {
            call.respond(HttpStatusCode.OK, mapOf("status" to "OK", "service" to "Drivio API"))
        }

        vehicleRoutes()
        purchaseRoutes()
        brandRoutes()

        get("/metrics") {
            val appMicrometerRegistry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)
            call.respond(appMicrometerRegistry.scrape())
        }
    }
}
