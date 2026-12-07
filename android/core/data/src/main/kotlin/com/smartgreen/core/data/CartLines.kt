package com.smartgreen.core.data

import com.smartgreen.core.model.CartLine
import com.smartgreen.core.model.CartSource
import com.smartgreen.core.model.Dish
import com.smartgreen.core.model.Order
import com.smartgreen.core.model.Product

fun Dish.toCartLine() = CartLine(id, name, kitchenName, price, 1, CartSource.Food, imageUrl)

fun Product.toCartLine() = CartLine(id, name, packSize, price, 1, CartSource.Mart, imageUrl)

fun CartRepository.reorder(order: Order) {
    order.lines.forEach { line ->
        val cartLine = CartLine(line.itemId, line.name, order.storeName, line.unitPrice, 1, order.source, order.imageUrl)
        repeat(line.quantity) { add(cartLine) }
    }
}
