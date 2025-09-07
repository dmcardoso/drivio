package br.com.drivio.application.usecases

import br.com.drivio.domain.entities.Brand
import br.com.drivio.domain.ports.inbound.BrandUseCase
import br.com.drivio.domain.ports.outbound.BrandRepository
import java.util.UUID

class BrandUseCaseImpl(
    private val brandRepository: BrandRepository,
) : BrandUseCase {
    override suspend fun create(name: String): Brand {
        val normalized = validateName(name)
        // enforce uniqueness
        val exists = brandRepository.findByName(normalized)
        if (exists != null) throw IllegalArgumentException("Brand name already exists")
        return brandRepository.save(Brand(name = normalized))
    }

    override suspend fun update(
        id: String,
        name: String,
    ): Brand {
        validateId(id)
        val normalized = validateName(name)
        val existing = brandRepository.findById(id) ?: throw IllegalArgumentException("Brand not found")
        // Check name uniqueness when changed
        if (!existing.name.equals(normalized, ignoreCase = false)) {
            val other = brandRepository.findByName(normalized)
            if (other != null && other.id != id) throw IllegalArgumentException("Brand name already exists")
        }
        return brandRepository.update(existing.copy(name = normalized))
    }

    override suspend fun delete(id: String): Boolean {
        validateId(id)
        if (brandRepository.hasVehicles(id)) {
            throw IllegalStateException("Cannot delete brand with associated vehicles")
        }
        return brandRepository.delete(id)
    }

    override suspend fun findById(id: String): Brand? {
        validateId(id)
        return brandRepository.findById(id)
    }

    override suspend fun listAll(): List<Brand> = brandRepository.findAll()

    private fun validateName(name: String): String {
        val normalized = name.trim()
        if (normalized.isBlank()) throw IllegalArgumentException("Name cannot be empty")
        if (normalized.length > 100) throw IllegalArgumentException("Name is too long")
        return normalized
    }

    private fun validateId(id: String) {
        runCatching { UUID.fromString(id) }.getOrElse { throw IllegalArgumentException("Invalid id format") }
    }
}
