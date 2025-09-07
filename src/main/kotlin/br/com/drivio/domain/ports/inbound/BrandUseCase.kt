package br.com.drivio.domain.ports.inbound

import br.com.drivio.domain.entities.Brand

interface BrandUseCase {
    suspend fun create(name: String): Brand

    suspend fun update(
        id: String,
        name: String,
    ): Brand

    suspend fun delete(id: String): Boolean

    suspend fun findById(id: String): Brand?

    suspend fun listAll(): List<Brand>
}
