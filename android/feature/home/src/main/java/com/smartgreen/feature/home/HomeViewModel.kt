package com.smartgreen.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartgreen.core.data.CartRepository
import com.smartgreen.core.data.CatalogRepository
import com.smartgreen.core.data.UserRepository
import com.smartgreen.core.data.toCartLine
import com.smartgreen.core.model.Cart
import com.smartgreen.core.model.Category
import com.smartgreen.core.model.Dish
import com.smartgreen.core.model.FilterChip
import com.smartgreen.core.model.Kitchen
import com.smartgreen.core.model.PromoTile
import com.smartgreen.core.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class KitchenSort(val label: String) { TopRated("Top Rated"), Fast("Food in 15 mins") }

data class HomeCatalog(
    val hints: List<String> = emptyList(),
    val filters: List<FilterChip> = emptyList(),
    val promos: List<PromoTile> = emptyList(),
    val kitchens: List<Kitchen> = emptyList(),
    val valueDishes: List<Dish> = emptyList(),
    val mindCategories: List<Category> = emptyList(),
)

data class HomeFilters(
    val vegOnly: Boolean = false,
    val selectedFilterId: String = "all",
    val sort: KitchenSort = KitchenSort.TopRated,
)

data class HomeUiState(
    val loading: Boolean = true,
    val profile: UserProfile? = null,
    val catalog: HomeCatalog = HomeCatalog(),
    val filters: HomeFilters = HomeFilters(),
    val cart: Cart = Cart(),
) {
    val railKitchens: List<Kitchen>
        get() = catalog.kitchens
            .filter { !filters.vegOnly || it.isPureVeg }
            .let { list ->
                when (filters.sort) {
                    KitchenSort.TopRated -> list.sortedByDescending { it.rating }
                    KitchenSort.Fast -> list.filter { it.fastDelivery }
                }
            }

    val allKitchens: List<Kitchen>
        get() = catalog.kitchens.filter { !filters.vegOnly || it.isPureVeg }

    val valueDishes: List<Dish>
        get() = catalog.valueDishes.filter { !filters.vegOnly || it.isVeg }
}

class HomeViewModel(
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
    userRepository: UserRepository,
) : ViewModel() {

    private val catalog = MutableStateFlow<HomeCatalog?>(null)
    private val filters = MutableStateFlow(HomeFilters())

    val uiState: StateFlow<HomeUiState> = combine(
        catalog, filters, cartRepository.cart, userRepository.profile,
    ) { catalog, filters, cart, profile ->
        HomeUiState(
            loading = catalog == null,
            profile = profile,
            catalog = catalog ?: HomeCatalog(),
            filters = filters,
            cart = cart,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            catalog.value = HomeCatalog(
                hints = catalogRepository.foodSearchHints(),
                filters = catalogRepository.foodFilters(),
                promos = catalogRepository.promoTiles(),
                kitchens = catalogRepository.kitchens(),
                valueDishes = catalogRepository.valueStoreDishes(),
                mindCategories = catalogRepository.mindCategories(),
            )
        }
    }

    fun toggleVeg() = filters.update { it.copy(vegOnly = !it.vegOnly) }
    fun selectFilter(id: String) = filters.update { it.copy(selectedFilterId = id) }
    fun selectSort(sort: KitchenSort) = filters.update { it.copy(sort = sort) }
    fun addDish(dish: Dish) = cartRepository.add(dish.toCartLine())
    fun removeDish(dish: Dish) = cartRepository.decrement(dish.id)
}
