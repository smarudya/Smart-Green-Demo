package com.smartgreen.core.model

/** Prices are whole rupees; switch to paise (Long) before wiring a real payment gateway. */
typealias Rupees = Int

enum class Service(val label: String, val badge: String? = null) {
    Food("Food"),
    Mart("Farm Mart", badge = "20 mins"),
    Kits("Weekly Kits"),
    Nutri("Nutri"),
}

data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val area: String,
    val rating: Double,
    val etaLabel: String,
    val offerTitle: String,
    val offerSubtitle: String,
    val imageUrl: String,
    val isAd: Boolean = false,
    val isMember: Boolean = false,
    val isPureVeg: Boolean = true,
    val fastDelivery: Boolean = false,
)

data class Dish(
    val id: String,
    val kitchenId: String,
    val kitchenName: String,
    val name: String,
    val description: String,
    val price: Rupees,
    val mrp: Rupees,
    val rating: Double,
    val ratingCount: String,
    val imageUrl: String,
    val isVeg: Boolean = true,
)

data class Product(
    val id: String,
    val name: String,
    val localName: String,
    val packSize: String,
    val price: Rupees,
    val mrp: Rupees,
    val unitPriceLabel: String,
    val etaLabel: String,
    val imageUrl: String,
    val tag: String? = null,
) {
    val discountPercent: Int get() = if (mrp <= 0) 0 else ((mrp - price) * 100) / mrp
}

data class Category(val id: String, val name: String, val imageUrl: String)

data class PromoTile(val id: String, val title: String, val subtitle: String, val imageUrl: String)

data class FilterChip(val id: String, val label: String, val badge: String? = null)
