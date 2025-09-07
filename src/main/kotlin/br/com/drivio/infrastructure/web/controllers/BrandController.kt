package br.com.drivio.infrastructure.web.controllers

import br.com.drivio.infrastructure.config.DependencyContainer
import br.com.drivio.infrastructure.web.dto.BrandResponse
import br.com.drivio.infrastructure.web.dto.CreateBrandRequest
import br.com.drivio.infrastructure.web.dto.UpdateBrandRequest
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

fun Route.brandRoutes() {
    // Public reads
    get("/brands") {
        try {
            val brands = DependencyContainer.brandUseCase.listAll()
            call.respond(HttpStatusCode.OK, brands.map { BrandResponse(id = it.id, name = it.name) })
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
        }
    }

    get("/brands/{id}") {
        try {
            val id =
                call.parameters["id"]
                    ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Brand ID is required"))
            val brand = DependencyContainer.brandUseCase.findById(id)
            if (brand != null) {
                call.respond(HttpStatusCode.OK, BrandResponse(id = brand.id, name = brand.name))
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Brand not found"))
            }
        } catch (e: IllegalArgumentException) {
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
        }
    }

    // Authenticated writes
    authenticate("auth-jwt") {
        post("/brands") {
            try {
                val request = call.receive<CreateBrandRequest>()
                val created = DependencyContainer.brandUseCase.create(request.name)
                call.respond(HttpStatusCode.Created, BrandResponse(id = created.id, name = created.name))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
            }
        }

        put("/brands/{id}") {
            try {
                val id = call.parameters["id"] ?: throw IllegalArgumentException("Brand ID is required")
                val request = call.receive<UpdateBrandRequest>()
                val updated = DependencyContainer.brandUseCase.update(id, request.name)
                call.respond(HttpStatusCode.OK, BrandResponse(id = updated.id, name = updated.name))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal server error"))
            }
        }

        delete("/brands/{id}") {
            try {
                val id = call.parameters["id"] ?: throw IllegalArgumentException("Brand ID is required")
                val deleted = DependencyContainer.brandUseCase.delete(id)
                if (deleted) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Brand not found"))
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
}
