package br.com.drivio.domain.ports.outbound

import br.com.drivio.domain.entities.Vehicle

interface VehicleRepository {
    suspend fun saveWithBrandId(
        vehicle: Vehicle,
        brandId: String,
    ): Vehicle

    suspend fun findById(id: String): Vehicle?

    suspend fun update(
        vehicle: Vehicle,
        brandId: String,
    ): Vehicle

    suspend fun delete(id: String): Boolean

    suspend fun findAllAvailableOrderedByPrice(): List<Vehicle>

    suspend fun findAllSoldOrderedByPrice(): List<Vehicle>

    suspend fun markAsSold(vehicleId: String): Boolean
}
