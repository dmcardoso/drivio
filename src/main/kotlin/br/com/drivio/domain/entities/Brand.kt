package br.com.drivio.domain.entities

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Brand(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
)
