package br.com.drivio.infrastructure.adapters

import br.com.drivio.domain.entities.Purchase
import br.com.drivio.domain.ports.outbound.PurchaseRepository
import br.com.drivio.infrastructure.database.Purchases
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

class PurchaseRepositoryImpl : PurchaseRepository {
    override suspend fun save(purchase: Purchase): Purchase =
        transaction {
            Purchases.insert {
                it[id] = UUID.fromString(purchase.id)
                it[vehicleId] = UUID.fromString(purchase.vehicleId)
                it[userId] = purchase.userId
                it[userEmail] = purchase.userEmail
                it[purchasePrice] = purchase.getPurchasePriceAsDecimal()
            }
            purchase
        }

    override suspend fun findById(id: String): Purchase? =
        transaction {
            Purchases
                .selectAll()
                .where { Purchases.id eq UUID.fromString(id) }
                .singleOrNull()
                ?.let { mapRowToPurchase(it) }
        }

    override suspend fun findByUserId(userId: String): List<Purchase> =
        transaction {
            Purchases
                .selectAll()
                .where { Purchases.userId eq userId }
                .map { mapRowToPurchase(it) }
        }

    override suspend fun findByVehicleId(vehicleId: String): Purchase? =
        transaction {
            Purchases
                .selectAll()
                .where { Purchases.vehicleId eq UUID.fromString(vehicleId) }
                .singleOrNull()
                ?.let { mapRowToPurchase(it) }
        }

    private fun mapRowToPurchase(row: ResultRow): Purchase =
        Purchase(
            id = row[Purchases.id].toString(),
            vehicleId = row[Purchases.vehicleId].toString(),
            userId = row[Purchases.userId],
            userEmail = row[Purchases.userEmail],
            purchasePrice = row[Purchases.purchasePrice].toString(),
            purchaseDate = row[Purchases.purchaseDate].toString(),
        )
}
