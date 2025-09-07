package br.com.drivio.infrastructure.adapters

import br.com.drivio.domain.entities.Vehicle
import br.com.drivio.domain.ports.outbound.VehicleRepository
import br.com.drivio.infrastructure.database.Brands
import br.com.drivio.infrastructure.database.Vehicles
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.Instant
import java.util.UUID

class VehicleRepositoryImpl : VehicleRepository {
    override suspend fun saveWithBrandId(
        vehicle: Vehicle,
        brandId: String,
    ): Vehicle =
        transaction {
            val now = Instant.now()
            Vehicles.insert {
                it[id] = UUID.fromString(vehicle.id)
                it[Vehicles.brandId] = UUID.fromString(brandId)
                it[model] = vehicle.model
                it[year] = vehicle.year
                it[color] = vehicle.color
                it[price] = vehicle.getPriceAsDecimal()
                it[isSold] = vehicle.isSold
                it[createdAt] = now
                it[updatedAt] = now
            }
            // Return freshly fetched with brand name
            (Vehicles innerJoin Brands)
                .selectAll()
                .where { Vehicles.id eq UUID.fromString(vehicle.id) }
                .single()
                .let { mapRowToVehicle(it) }
        }

    override suspend fun findById(id: String): Vehicle? =
        transaction {
            (Vehicles innerJoin Brands)
                .selectAll()
                .where { Vehicles.id eq UUID.fromString(id) }
                .singleOrNull()
                ?.let { mapRowToVehicle(it) }
        }

    override suspend fun update(
        vehicle: Vehicle,
        brandId: String,
    ): Vehicle =
        transaction {
            Vehicles.update({ Vehicles.id eq UUID.fromString(vehicle.id) }) {
                it[Vehicles.brandId] = UUID.fromString(brandId)
                it[model] = vehicle.model
                it[year] = vehicle.year
                it[color] = vehicle.color
                it[price] = vehicle.getPriceAsDecimal()
                it[isSold] = vehicle.isSold
                it[updatedAt] = Instant.now()
            }
            // Return freshly fetched with brand name
            (Vehicles innerJoin Brands)
                .selectAll()
                .where { Vehicles.id eq UUID.fromString(vehicle.id) }
                .single()
                .let { mapRowToVehicle(it) }
        }

    override suspend fun delete(id: String): Boolean =
        transaction {
            Vehicles.deleteWhere { Vehicles.id eq UUID.fromString(id) } > 0
        }

    override suspend fun findAllAvailableOrderedByPrice(): List<Vehicle> =
        transaction {
            (Vehicles innerJoin Brands)
                .selectAll()
                .where { Vehicles.isSold eq false }
                .orderBy(Vehicles.price to SortOrder.ASC)
                .map { mapRowToVehicle(it) }
        }

    override suspend fun findAllSoldOrderedByPrice(): List<Vehicle> =
        transaction {
            (Vehicles innerJoin Brands)
                .selectAll()
                .where { Vehicles.isSold eq true }
                .orderBy(Vehicles.price to SortOrder.ASC)
                .map { mapRowToVehicle(it) }
        }

    override suspend fun markAsSold(vehicleId: String): Boolean =
        transaction {
            Vehicles.update({ Vehicles.id eq UUID.fromString(vehicleId) }) {
                it[isSold] = true
                it[updatedAt] = Instant.now()
            } > 0
        }

    private fun mapRowToVehicle(row: ResultRow): Vehicle =
        Vehicle(
            id = row[Vehicles.id].toString(),
            brand = row[Brands.name],
            model = row[Vehicles.model],
            year = row[Vehicles.year],
            color = row[Vehicles.color],
            price = row[Vehicles.price].toString(),
            isSold = row[Vehicles.isSold],
        )
}
