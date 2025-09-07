package br.com.drivio.domain.ports.outbound

import br.com.drivio.domain.entities.Purchase

interface PurchaseRepository {
    suspend fun save(purchase: Purchase): Purchase

    suspend fun findById(id: String): Purchase?

    suspend fun findByUserId(userId: String): List<Purchase>

    suspend fun findByVehicleId(vehicleId: String): Purchase?
}
