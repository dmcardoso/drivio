package br.com.drivio.domain.entities

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.util.UUID

@Serializable
data class Purchase(
    val id: String = UUID.randomUUID().toString(),
    val vehicleId: String,
    val userId: String,
    val userEmail: String,
    val purchasePrice: String,
    val purchaseDate: String? = null,
) {
    fun getPurchasePriceAsDecimal(): BigDecimal = BigDecimal(purchasePrice)
}
