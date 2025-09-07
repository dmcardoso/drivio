package br.com.drivio.infrastructure.database

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object Brands : UUIDTable("brands") {
    val name = varchar("name", 100).uniqueIndex()
}

object Vehicles : UUIDTable("vehicles") {
    val brandId = reference("brand_id", Brands)
    val model = varchar("model", 100)
    val year = integer("year")
    val color = varchar("color", 50)
    val price = decimal("price", 15, 2)
    val isSold = bool("is_sold").default(false)
    val createdAt = timestamp("created_at").default(Instant.now())
    val updatedAt = timestamp("updated_at").default(Instant.now())
}

object Purchases : UUIDTable("purchases") {
    val vehicleId = reference("vehicle_id", Vehicles).uniqueIndex("purchases_vehicle_id_key")
    val userId = varchar("user_id", 100)
    val userEmail = varchar("user_email", 255)
    val purchasePrice = decimal("purchase_price", 15, 2)
    val purchaseDate = timestamp("purchase_date").default(Instant.now())
}
