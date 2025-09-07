package br.com.drivio.infrastructure.web.controllers

import br.com.drivio.domain.commands.CreateVehicleCommand
import br.com.drivio.infrastructure.config.DependencyContainer
import br.com.drivio.infrastructure.web.dto.CreateVehicleRequest
import br.com.drivio.infrastructure.web.dto.UpdateVehicleRequest
import br.com.drivio.infrastructure.web.dto.VehicleResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put

fun Route.vehicleRoutes() {
    authenticate("auth-jwt") {
        post("/vehicles") {
            try {
                val request = call.receive<CreateVehicleRequest>()
                val command =
                    CreateVehicleCommand(
                        brandId = request.brandId,
                        model = request.model,
                        year = request.year,
                        color = request.color,
                        price = request.price,
                    )
                val vehicle = DependencyContainer.vehicleUseCase.createVehicle(command)

                call.respond(
                    HttpStatusCode.Created,
                    VehicleResponse(
                        id = vehicle.id,
                        brand = vehicle.brand,
                        model = vehicle.model,
                        year = vehicle.year,
                        color = vehicle.color,
                        price = vehicle.price,
                        isSold = vehicle.isSold,
                    ),
                )
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
            }
        }

        put("/vehicles/{id}") {
            try {
                val vehicleId = call.parameters["id"] ?: throw IllegalArgumentException("Vehicle ID is required")
                val request = call.receive<UpdateVehicleRequest>()

                val existingVehicle = DependencyContainer.vehicleUseCase.getVehicleById(vehicleId)
                if (existingVehicle == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Vehicle not found"))
                    return@put
                }

                val updatedVehicle =
                    existingVehicle.copy(
                        // brand name will be resolved from brandId internally
                        model = request.model,
                        year = request.year,
                        color = request.color,
                        price = request.price,
                    )

                val result = DependencyContainer.vehicleUseCase.updateVehicle(updatedVehicle, request.brandId)
                call.respond(
                    HttpStatusCode.OK,
                    VehicleResponse(
                        id = result.id,
                        brand = result.brand,
                        model = result.model,
                        year = result.year,
                        color = result.color,
                        price = result.price,
                        isSold = result.isSold,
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

        delete("/vehicles/{id}") {
            try {
                val vehicleId = call.parameters["id"] ?: throw IllegalArgumentException("Vehicle ID is required")
                val deleted = DependencyContainer.vehicleUseCase.deleteVehicle(vehicleId)

                if (deleted) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Vehicle not found"))
                }
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
            } catch (e: IllegalStateException) {
                call.respond(HttpStatusCode.Conflict, mapOf("error" to e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
            }
        }
    }

    get("/vehicles") {
        try {
            val vehicles = DependencyContainer.vehicleUseCase.listAvailableVehicles()
            val response =
                vehicles.map { vehicle ->
                    VehicleResponse(
                        id = vehicle.id,
                        brand = vehicle.brand,
                        model = vehicle.model,
                        year = vehicle.year,
                        color = vehicle.color,
                        price = vehicle.price,
                        isSold = vehicle.isSold,
                    )
                }
            call.respond(HttpStatusCode.OK, response)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
        }
    }

    get("/vehicles/sold") {
        try {
            val vehicles = DependencyContainer.vehicleUseCase.listSoldVehicles()
            val response =
                vehicles.map { vehicle ->
                    VehicleResponse(
                        id = vehicle.id,
                        brand = vehicle.brand,
                        model = vehicle.model,
                        year = vehicle.year,
                        color = vehicle.color,
                        price = vehicle.price,
                        isSold = vehicle.isSold,
                    )
                }
            call.respond(HttpStatusCode.OK, response)
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
        }
    }

    get("/vehicles/{id}") {
        try {
            val vehicleId = call.parameters["id"] ?: throw IllegalArgumentException("Vehicle ID is required")
            val vehicle = DependencyContainer.vehicleUseCase.getVehicleById(vehicleId)

            if (vehicle != null) {
                call.respond(
                    HttpStatusCode.OK,
                    VehicleResponse(
                        id = vehicle.id,
                        brand = vehicle.brand,
                        model = vehicle.model,
                        year = vehicle.year,
                        color = vehicle.color,
                        price = vehicle.price,
                        isSold = vehicle.isSold,
                    ),
                )
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Vehicle not found"))
            }
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
        }
    }
}
