package com.smartgreen.core.model

enum class CartSource { Food, Mart }

data class CartLine(
    val itemId: String,
    val name: String,
    val subtitle: String,
    val unitPrice: Rupees,
    val quantity: Int,
    val source: CartSource,
    val imageUrl: String,
) {
    val total: Rupees get() = unitPrice * quantity
}

data class Cart(val lines: List<CartLine> = emptyList()) {
    val itemCount: Int get() = lines.sumOf { it.quantity }
    val isEmpty: Boolean get() = lines.isEmpty()
    fun quantityOf(itemId: String): Int = lines.firstOrNull { it.itemId == itemId }?.quantity ?: 0
    fun linesFor(source: CartSource): List<CartLine> = lines.filter { it.source == source }
}

data class BillSummary(
    val itemTotal: Rupees,
    val deliveryFee: Rupees,
    val platformFee: Rupees,
    val discount: Rupees,
    val freeDeliveryRemaining: Rupees,
) {
    val grandTotal: Rupees get() = itemTotal + deliveryFee + platformFee - discount
}

/** Central place for commerce rules so screens never hard-code thresholds. */
object PricingPolicy {
    const val FREE_DELIVERY_THRESHOLD: Rupees = 149
    const val DELIVERY_FEE: Rupees = 30
    const val PLATFORM_FEE: Rupees = 5
    const val FREECASH: Rupees = 20
    const val FREECASH_MIN_ORDER: Rupees = 99

    fun summarize(cart: Cart): BillSummary {
        val itemTotal = cart.lines.sumOf { it.total }
        if (itemTotal == 0) return BillSummary(0, 0, 0, 0, FREE_DELIVERY_THRESHOLD)
        val freeDelivery = itemTotal >= FREE_DELIVERY_THRESHOLD
        return BillSummary(
            itemTotal = itemTotal,
            deliveryFee = if (freeDelivery) 0 else DELIVERY_FEE,
            platformFee = PLATFORM_FEE,
            discount = if (itemTotal >= FREECASH_MIN_ORDER) FREECASH else 0,
            freeDeliveryRemaining = (FREE_DELIVERY_THRESHOLD - itemTotal).coerceAtLeast(0),
        )
    }
}
