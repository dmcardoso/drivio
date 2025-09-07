package br.com.drivio.domain.entities

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.util.UUID

@Serializable
data class Vehicle(
    val id: String = UUID.randomUUID().toString(),
    val brand: String,
    val model: String,
    val year: Int,
    val color: String,
    val price: String,
    val isSold: Boolean = false,
) {
    fun getPriceAsDecimal(): BigDecimal = BigDecimal(price)
}
