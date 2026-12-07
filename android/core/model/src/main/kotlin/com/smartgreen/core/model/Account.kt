package com.smartgreen.core.model

data class UserProfile(
    val name: String,
    val phone: String,
    val email: String,
    val addressTitle: String,
    val addressLine: String,
    val membership: Membership,
)

data class Membership(val planName: String, val active: Boolean, val savedAmount: Rupees, val days: Int)

enum class OrderStatus(val label: String) { Placed("Placed"), OnTheWay("On the way"), Delivered("Delivered") }

data class OrderLine(val itemId: String, val name: String, val quantity: Int, val unitPrice: Rupees)

data class Order(
    val id: String,
    val source: CartSource,
    val storeName: String,
    val storeArea: String,
    val imageUrl: String,
    val lines: List<OrderLine>,
    val total: Rupees,
    val placedAtLabel: String,
    val status: OrderStatus,
    val foodRating: Int = 0,
    val deliveryRating: Int = 0,
)
