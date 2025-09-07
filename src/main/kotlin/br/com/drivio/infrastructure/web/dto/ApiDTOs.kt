package br.com.drivio.infrastructure.web.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateVehicleRequest(
    val brandId: String,
    val model: String,
    val year: Int,
    val color: String,
    val price: String,
)

@Serializable
data class UpdateVehicleRequest(
    val brandId: String,
    val model: String,
    val year: Int,
    val color: String,
    val price: String,
)

@Serializable
data class VehicleResponse(
    val id: String,
    val brand: String,
    val model: String,
    val year: Int,
    val color: String,
    val price: String,
    val isSold: Boolean,
)

@Serializable
data class PurchaseVehicleRequest(
    val vehicleId: String,
)

@Serializable
data class PurchaseResponse(
    val id: String,
    val vehicleId: String,
    val userId: String,
    val userEmail: String,
    val purchasePrice: String,
    val purchaseDate: String?,
)

@Serializable
data class CreateBrandRequest(
    val name: String,
)

@Serializable
data class UpdateBrandRequest(
    val name: String,
)

@Serializable
data class BrandResponse(
    val id: String,
    val name: String,
)
