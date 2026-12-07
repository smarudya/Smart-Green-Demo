package com.smartgreen.app.navigation

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartgreen.app.di.AppContainer
import com.smartgreen.core.designsystem.component.FloatingCartBar
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.PricingPolicy
import com.smartgreen.core.model.Service
import com.smartgreen.feature.account.AccountRoute
import com.smartgreen.feature.account.AccountViewModel
import com.smartgreen.feature.account.ReorderRoute
import com.smartgreen.feature.cart.CartRoute
import com.smartgreen.feature.cart.CartViewModel
import com.smartgreen.feature.home.HomeRoute
import com.smartgreen.feature.home.HomeViewModel
import com.smartgreen.feature.home.kitchen.KitchenRoute
import com.smartgreen.feature.home.kitchen.KitchenViewModel
import com.smartgreen.feature.mart.MartRoute
import com.smartgreen.feature.mart.MartViewModel
import kotlinx.coroutines.launch

@Composable
fun SmartGreenApp(container: AppContainer) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val cart by container.cartRepository.cart.collectAsStateWithLifecycle()
    val profile by container.userRepository.profile.collectAsStateWithLifecycle()

    val view = LocalView.current
    if (!view.isInEditMode) {
        val darkHeader = currentRoute in darkHeaderRoutes
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkHeader
        }
    }

    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute } && currentRoute != Routes.ACCOUNT
    val showCartBar = currentRoute in cartBarRoutes
    fun notify(message: String) = scope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(message)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column(if (showBottomBar) Modifier else Modifier.navigationBarsPadding()) {
                if (showCartBar) {
                    FloatingCartBar(
                        itemCount = cart.itemCount,
                        total = PricingPolicy.summarize(cart).itemTotal,
                        onViewCart = { navController.navigate(Routes.CART) },
                    )
                }
                if (showBottomBar) {
                    BottomBar(currentRoute, navController)
                }
            }
        },
    ) { padding ->
        NavHost(navController = navController, startDestination = Routes.HOME) {
            composable(Routes.HOME) {
                HomeRoute(
                    viewModel = viewModel {
                        HomeViewModel(container.catalogRepository, container.cartRepository, container.userRepository)
                    },
                    onOpenKitchen = { navController.navigate(Routes.kitchen(it)) },
                    onOpenService = { service ->
                        when (service) {
                            Service.Food -> Unit
                            Service.Mart -> navController.navigateTopLevel(Routes.MART)
                            else -> notify("${service.label} is coming soon")
                        }
                    },
                    onOpenAccount = { navController.navigate(Routes.ACCOUNT) },
                    contentPadding = padding,
                )
            }
            composable(Routes.MART) {
                MartRoute(
                    viewModel = viewModel { MartViewModel(container.catalogRepository, container.cartRepository) },
                    addressLine = profile.addressLine,
                    contentPadding = padding,
                )
            }
            composable(Routes.REORDER) {
                ReorderRoute(
                    viewModel = viewModel {
                        AccountViewModel(container.userRepository, container.orderRepository, container.cartRepository)
                    },
                    onReordered = { notify("Items added to cart") },
                    contentPadding = padding,
                )
            }
            composable(Routes.ACCOUNT) {
                AccountRoute(
                    viewModel = viewModel {
                        AccountViewModel(container.userRepository, container.orderRepository, container.cartRepository)
                    },
                    onBack = { navController.popBackStack() },
                    onReordered = { notify("Items added to cart") },
                    onMenuClick = { notify("$it — hook up your screen here") },
                    contentPadding = padding,
                )
            }
            composable(
                Routes.KITCHEN,
                arguments = listOf(navArgument(Routes.KITCHEN_ARG) { type = NavType.StringType }),
            ) { entry ->
                val kitchenId = entry.arguments?.getString(Routes.KITCHEN_ARG).orEmpty()
                KitchenRoute(
                    viewModel = viewModel {
                        KitchenViewModel(kitchenId, container.catalogRepository, container.cartRepository)
                    },
                    onBack = { navController.popBackStack() },
                    contentPadding = padding,
                )
            }
            composable(Routes.CART) {
                CartRoute(
                    viewModel = viewModel {
                        CartViewModel(container.cartRepository, container.orderRepository, container.userRepository)
                    },
                    onBack = { navController.popBackStack() },
                    onOrderPlaced = { navController.navigateTopLevel(Routes.REORDER) },
                )
            }
        }
    }
}

@Composable
private fun BottomBar(currentRoute: String?, navController: NavHostController) {
    NavigationBar(containerColor = Color.White) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = {
                    if (destination.route == Routes.ACCOUNT) {
                        navController.navigate(Routes.ACCOUNT)
                    } else {
                        navController.navigateTopLevel(destination.route)
                    }
                },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SgColors.Terracotta,
                    selectedTextColor = SgColors.Terracotta,
                    indicatorColor = SgColors.TerracottaSoft,
                    unselectedIconColor = SgColors.InkMute,
                    unselectedTextColor = SgColors.InkMute,
                ),
            )
        }
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
