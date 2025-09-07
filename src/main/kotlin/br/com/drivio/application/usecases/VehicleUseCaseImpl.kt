package br.com.drivio.application.usecases

import br.com.drivio.domain.commands.CreateVehicleCommand
import br.com.drivio.domain.entities.Vehicle
import br.com.drivio.domain.ports.inbound.VehicleUseCase
import br.com.drivio.domain.ports.outbound.VehicleRepository
import java.math.BigDecimal

class VehicleUseCaseImpl(
    private val vehicleRepository: VehicleRepository,
) : VehicleUseCase {
    override suspend fun createVehicle(command: CreateVehicleCommand): Vehicle {
        validateVehicleData(command.brandId, command.model, command.year, command.color, command.price)

        val vehicle =
            Vehicle(
                brand = "", // Will be resolved when fetching after save
                model = command.model.trim(),
                year = command.year,
                color = command.color.trim(),
                price = command.price,
            )

        return vehicleRepository.saveWithBrandId(vehicle, command.brandId)
    }

    override suspend fun updateVehicle(
        vehicle: Vehicle,
        brandId: String,
    ): Vehicle {
        val existingVehicle =
            vehicleRepository.findById(vehicle.id)
                ?: throw IllegalArgumentException("Vehicle not found")

        if (existingVehicle.isSold) {
            throw IllegalStateException("Cannot update sold vehicle")
        }

        validateVehicleData(brandId, vehicle.model, vehicle.year, vehicle.color, vehicle.price)
        return vehicleRepository.update(vehicle, brandId)
    }

    override suspend fun getVehicleById(id: String): Vehicle? = vehicleRepository.findById(id)

    override suspend fun deleteVehicle(id: String): Boolean {
        val vehicle =
            vehicleRepository.findById(id)
                ?: throw IllegalArgumentException("Vehicle not found")

        if (vehicle.isSold) {
            throw IllegalStateException("Cannot delete sold vehicle")
        }

        return vehicleRepository.delete(id)
    }

    override suspend fun listAvailableVehicles(): List<Vehicle> = vehicleRepository.findAllAvailableOrderedByPrice()

    override suspend fun listSoldVehicles(): List<Vehicle> = vehicleRepository.findAllSoldOrderedByPrice()

    private fun validateVehicleData(
        brandId: String,
        model: String,
        year: Int,
        color: String,
        price: String,
    ) {
        if (brandId.isBlank()) throw IllegalArgumentException("BrandId cannot be empty")
        // Basic UUID format check
        runCatching {
            java.util.UUID.fromString(brandId)
        }.getOrElse { throw IllegalArgumentException("Invalid brandId format") }

        if (model.isBlank()) throw IllegalArgumentException("Model cannot be empty")
        if (year < 1900 || year > 2030) throw IllegalArgumentException("Invalid year")
        if (color.isBlank()) throw IllegalArgumentException("Color cannot be empty")

        try {
            val priceDecimal = BigDecimal(price)
            if (priceDecimal <= BigDecimal.ZERO) {
                throw IllegalArgumentException("Price must be greater than zero")
            }
        } catch (e: NumberFormatException) {
            throw IllegalArgumentException("Invalid price format")
        }
    }
}
