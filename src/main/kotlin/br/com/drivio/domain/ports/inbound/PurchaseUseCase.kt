package br.com.drivio.domain.ports.inbound

import br.com.drivio.domain.commands.PurchaseVehicleCommand
import br.com.drivio.domain.entities.Purchase

interface PurchaseUseCase {
    suspend fun purchaseVehicle(command: PurchaseVehicleCommand): Purchase

    suspend fun getPurchaseById(id: String): Purchase?

    suspend fun getUserPurchases(userId: String): List<Purchase>
}
