package com.smartgreen.app.di

import com.smartgreen.core.data.CartRepository
import com.smartgreen.core.data.CatalogRepository
import com.smartgreen.core.data.InMemoryCartRepository
import com.smartgreen.core.data.InMemoryCatalogRepository
import com.smartgreen.core.data.InMemoryOrderRepository
import com.smartgreen.core.data.InMemoryUserRepository
import com.smartgreen.core.data.OrderRepository
import com.smartgreen.core.data.UserRepository

/**
 * Manual dependency container. Swap implementations here (e.g. Retrofit/Room-backed
 * repositories) or replace this class with Hilt/Koin modules as the app grows.
 */
interface AppContainer {
    val catalogRepository: CatalogRepository
    val cartRepository: CartRepository
    val orderRepository: OrderRepository
    val userRepository: UserRepository
}

class DemoAppContainer : AppContainer {
    override val catalogRepository: CatalogRepository by lazy { InMemoryCatalogRepository() }
    override val cartRepository: CartRepository by lazy { InMemoryCartRepository() }
    override val orderRepository: OrderRepository by lazy { InMemoryOrderRepository() }
    override val userRepository: UserRepository by lazy { InMemoryUserRepository() }
}
