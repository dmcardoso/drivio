package br.com.drivio.infrastructure.web.controllers

import br.com.drivio.domain.commands.PurchaseVehicleCommand
import br.com.drivio.infrastructure.config.DependencyContainer
import br.com.drivio.infrastructure.web.dto.PurchaseResponse
import br.com.drivio.infrastructure.web.dto.PurchaseVehicleRequest
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post

fun Route.purchaseRoutes() {
    authenticate("auth-jwt") {
        post("/purchases") {
            try {
                val principal = call.principal<JWTPrincipal>()
                val userId =
                    principal?.getClaim("sub", String::class)
                        ?: throw IllegalArgumentException("User ID not found in token")
                val userEmail =
                    principal?.getClaim("email", String::class)
                        ?: throw IllegalArgumentException("User email not found in token")

                val request = call.receive<PurchaseVehicleRequest>()
                val command =
                    PurchaseVehicleCommand(
                        vehicleId = request.vehicleId,
                        userId = userId,
                        userEmail = userEmail,
                    )
                val purchase = DependencyContainer.purchaseUseCase.purchaseVehicle(command)

                call.respond(
                    HttpStatusCode.Created,
                    PurchaseResponse(
                        id = purchase.id,
                        vehicleId = purchase.vehicleId,
                        userId = purchase.userId,
                        userEmail = purchase.userEmail,
                        purchasePrice = purchase.purchasePrice,
                        purchaseDate = purchase.purchaseDate,
                    ),
                )
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
            } catch (e: IllegalStateException) {
                call.respond(HttpStatusCode.Conflict, mapOf("error" to e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
            }
        }

        get("/purchases") {
            try {
                val principal = call.principal<JWTPrincipal>()
                val userId =
                    principal?.getClaim("sub", String::class)
                        ?: throw IllegalArgumentException("User ID not found in token")

                val purchases = DependencyContainer.purchaseUseCase.getUserPurchases(userId)
                val response =
                    purchases.map { purchase ->
                        PurchaseResponse(
                            id = purchase.id,
                            vehicleId = purchase.vehicleId,
                            userId = purchase.userId,
                            userEmail = purchase.userEmail,
                            purchasePrice = purchase.purchasePrice,
                            purchaseDate = purchase.purchaseDate,
                        )
                    }

                call.respond(HttpStatusCode.OK, response)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
            }
        }

        get("/purchases/{id}") {
            try {
                val purchaseId = call.parameters["id"] ?: throw IllegalArgumentException("Purchase ID is required")
                val purchase = DependencyContainer.purchaseUseCase.getPurchaseById(purchaseId)

                if (purchase != null) {
                    call.respond(
                        HttpStatusCode.OK,
                        PurchaseResponse(
                            id = purchase.id,
                            vehicleId = purchase.vehicleId,
                            userId = purchase.userId,
                            userEmail = purchase.userEmail,
                            purchasePrice = purchase.purchasePrice,
                            purchaseDate = purchase.purchaseDate,
                        ),
                    )
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Purchase not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
            }
        }
    }
}
