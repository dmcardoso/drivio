package br.com.drivio.domain.commands

data class PurchaseVehicleCommand(
    val vehicleId: String,
    val userId: String,
    val userEmail: String,
)
