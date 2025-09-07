package br.com.drivio.domain.commands

data class CreateVehicleCommand(
    val brandId: String,
    val model: String,
    val year: Int,
    val color: String,
    val price: String,
)
