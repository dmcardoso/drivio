package br.com.drivio.application.usecases

import br.com.drivio.domain.commands.PurchaseVehicleCommand
import br.com.drivio.domain.entities.Purchase
import br.com.drivio.domain.ports.inbound.PurchaseUseCase
import br.com.drivio.domain.ports.outbound.PurchaseRepository
import br.com.drivio.domain.ports.outbound.VehicleRepository

class PurchaseUseCaseImpl(
    private val purchaseRepository: PurchaseRepository,
    private val vehicleRepository: VehicleRepository,
) : PurchaseUseCase {
    override suspend fun purchaseVehicle(command: PurchaseVehicleCommand): Purchase {
        val vehicle =
            vehicleRepository.findById(command.vehicleId)
                ?: throw IllegalArgumentException("Vehicle not found")

        if (vehicle.isSold) {
            throw IllegalStateException("Vehicle is already sold")
        }

        val existingPurchase = purchaseRepository.findByVehicleId(command.vehicleId)
        if (existingPurchase != null) {
            throw IllegalStateException("Vehicle is already purchased")
        }

        val purchase =
            Purchase(
                vehicleId = command.vehicleId,
                userId = command.userId,
                userEmail = command.userEmail,
                purchasePrice = vehicle.price,
            )

        val savedPurchase = purchaseRepository.save(purchase)

        vehicleRepository.markAsSold(command.vehicleId)

        return savedPurchase
    }

    override suspend fun getPurchaseById(id: String): Purchase? = purchaseRepository.findById(id)

    override suspend fun getUserPurchases(userId: String): List<Purchase> = purchaseRepository.findByUserId(userId)
}
