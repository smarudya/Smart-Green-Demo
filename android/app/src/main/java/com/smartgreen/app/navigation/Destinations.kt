package com.smartgreen.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val HOME = "home"
    const val MART = "mart"
    const val REORDER = "reorder"
    const val ACCOUNT = "account"
    const val CART = "cart"
    const val KITCHEN = "kitchen/{kitchenId}"
    const val KITCHEN_ARG = "kitchenId"

    fun kitchen(id: String) = "kitchen/$id"
}

enum class TopLevelDestination(val route: String, val label: String, val icon: ImageVector) {
    Food(Routes.HOME, "Food", Icons.Filled.Fastfood),
    Mart(Routes.MART, "Farm Mart", Icons.Filled.ShoppingBasket),
    Reorder(Routes.REORDER, "Reorder", Icons.Filled.Replay),
    Account(Routes.ACCOUNT, "Account", Icons.Filled.Person),
}

/** Routes that show the floating "View Cart" bar. */
internal val cartBarRoutes = setOf(Routes.HOME, Routes.MART, Routes.REORDER, Routes.KITCHEN)

/** Routes whose header is dark, so status-bar icons must be light. */
internal val darkHeaderRoutes = setOf(Routes.HOME, Routes.ACCOUNT, Routes.KITCHEN)
