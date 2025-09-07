package br.com.drivio.infrastructure.adapters

import br.com.drivio.domain.entities.Brand
import br.com.drivio.domain.ports.outbound.BrandRepository
import br.com.drivio.infrastructure.database.Brands
import br.com.drivio.infrastructure.database.Vehicles
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.util.UUID

class BrandRepositoryImpl : BrandRepository {
    override suspend fun save(brand: Brand): Brand =
        transaction {
            Brands.insert {
                it[id] = UUID.fromString(brand.id)
                it[name] = brand.name.trim()
            }
            brand
        }

    override suspend fun update(brand: Brand): Brand =
        transaction {
            Brands.update({ Brands.id eq UUID.fromString(brand.id) }) {
                it[name] = brand.name.trim()
            }
            brand
        }

    override suspend fun delete(id: String): Boolean =
        transaction {
            Brands.deleteWhere { Brands.id eq UUID.fromString(id) } > 0
        }

    override suspend fun findById(id: String): Brand? =
        transaction {
            Brands
                .select { Brands.id eq UUID.fromString(id) }
                .singleOrNull()
                ?.let { mapRow(it) }
        }

    override suspend fun findByName(name: String): Brand? =
        transaction {
            Brands
                .select { Brands.name eq name }
                .singleOrNull()
                ?.let { mapRow(it) }
        }

    override suspend fun findAll(): List<Brand> =
        transaction {
            Brands.selectAll().map { mapRow(it) }
        }

    override suspend fun hasVehicles(brandId: String): Boolean =
        transaction {
            Vehicles
                .select { Vehicles.brandId eq UUID.fromString(brandId) }
                .limit(1)
                .any()
        }

    private fun mapRow(row: ResultRow): Brand =
        Brand(
            id = row[Brands.id].value.toString(),
            name = row[Brands.name],
        )
}
