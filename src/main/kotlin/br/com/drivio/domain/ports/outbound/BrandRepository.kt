package br.com.drivio.domain.ports.outbound

import br.com.drivio.domain.entities.Brand

interface BrandRepository {
    suspend fun save(brand: Brand): Brand

    suspend fun update(brand: Brand): Brand

    suspend fun delete(id: String): Boolean

    suspend fun findById(id: String): Brand?

    suspend fun findByName(name: String): Brand?

    suspend fun findAll(): List<Brand>

    suspend fun hasVehicles(brandId: String): Boolean
}
