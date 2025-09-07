package br.com.drivio.domain.ports.inbound

import br.com.drivio.domain.commands.CreateVehicleCommand
import br.com.drivio.domain.entities.Vehicle

interface VehicleUseCase {
    suspend fun createVehicle(command: CreateVehicleCommand): Vehicle

    suspend fun updateVehicle(
        vehicle: Vehicle,
        brandId: String,
    ): Vehicle

    suspend fun getVehicleById(id: String): Vehicle?

    suspend fun deleteVehicle(id: String): Boolean

    suspend fun listAvailableVehicles(): List<Vehicle>

    suspend fun listSoldVehicles(): List<Vehicle>
}
