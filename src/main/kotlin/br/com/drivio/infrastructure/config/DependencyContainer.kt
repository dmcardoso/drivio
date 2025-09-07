package br.com.drivio.infrastructure.config

import br.com.drivio.application.usecases.BrandUseCaseImpl
import br.com.drivio.application.usecases.PurchaseUseCaseImpl
import br.com.drivio.application.usecases.VehicleUseCaseImpl
import br.com.drivio.domain.ports.inbound.BrandUseCase
import br.com.drivio.domain.ports.inbound.PurchaseUseCase
import br.com.drivio.domain.ports.inbound.VehicleUseCase
import br.com.drivio.domain.ports.outbound.BrandRepository
import br.com.drivio.domain.ports.outbound.PurchaseRepository
import br.com.drivio.domain.ports.outbound.VehicleRepository
import br.com.drivio.infrastructure.adapters.BrandRepositoryImpl
import br.com.drivio.infrastructure.adapters.PurchaseRepositoryImpl
import br.com.drivio.infrastructure.adapters.VehicleRepositoryImpl

object DependencyContainer {
    private val vehicleRepository: VehicleRepository by lazy { VehicleRepositoryImpl() }
    private val purchaseRepository: PurchaseRepository by lazy { PurchaseRepositoryImpl() }
    private val brandRepository: BrandRepository by lazy { BrandRepositoryImpl() }

    val vehicleUseCase: VehicleUseCase by lazy {
        VehicleUseCaseImpl(vehicleRepository)
    }

    val purchaseUseCase: PurchaseUseCase by lazy {
        PurchaseUseCaseImpl(
            purchaseRepository,
            vehicleRepository,
        )
    }

    val brandUseCase: BrandUseCase by lazy {
        BrandUseCaseImpl(brandRepository)
    }
}
