package com.smartgreen.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PricingPolicyTest {
    private fun line(price: Int, qty: Int = 1) =
        CartLine("id$price", "Item", "", price, qty, CartSource.Mart, "")

    @Test
    fun emptyCartHasNoFees() {
        val bill = PricingPolicy.summarize(Cart())
        assertEquals(0, bill.grandTotal)
        assertEquals(PricingPolicy.FREE_DELIVERY_THRESHOLD, bill.freeDeliveryRemaining)
    }

    @Test
    fun belowThresholdChargesDelivery() {
        val bill = PricingPolicy.summarize(Cart(listOf(line(50))))
        assertEquals(PricingPolicy.DELIVERY_FEE, bill.deliveryFee)
        assertEquals(0, bill.discount)
        assertEquals(99, bill.freeDeliveryRemaining)
    }

    @Test
    fun aboveThresholdIsFreeAndAppliesFreecash() {
        val bill = PricingPolicy.summarize(Cart(listOf(line(80, 2))))
        assertEquals(0, bill.deliveryFee)
        assertEquals(PricingPolicy.FREECASH, bill.discount)
        assertEquals(160 + PricingPolicy.PLATFORM_FEE - PricingPolicy.FREECASH, bill.grandTotal)
    }
}
