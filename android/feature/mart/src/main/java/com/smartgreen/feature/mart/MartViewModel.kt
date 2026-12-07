package com.smartgreen.feature.mart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartgreen.core.data.CartRepository
import com.smartgreen.core.data.CatalogRepository
import com.smartgreen.core.data.toCartLine
import com.smartgreen.core.model.BillSummary
import com.smartgreen.core.model.Cart
import com.smartgreen.core.model.Category
import com.smartgreen.core.model.PricingPolicy
import com.smartgreen.core.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MartContent(
    val hints: List<String> = emptyList(),
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
)

data class MartUiState(
    val content: MartContent = MartContent(),
    val cart: Cart = Cart(),
    val bill: BillSummary = PricingPolicy.summarize(Cart()),
) {
    val farmToDoor: List<Product> get() = content.products.take(5)
    val sproutsAndGreens: List<Product> get() = content.products.drop(4)
}

class MartViewModel(
    catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {
    private val content = MutableStateFlow(MartContent())

    val uiState: StateFlow<MartUiState> = combine(content, cartRepository.cart) { content, cart ->
        MartUiState(content, cart, PricingPolicy.summarize(cart))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MartUiState())

    init {
        viewModelScope.launch {
            content.value = MartContent(
                hints = catalogRepository.martSearchHints(),
                products = catalogRepository.martProducts(),
                categories = catalogRepository.martCategories(),
            )
        }
    }

    fun add(product: Product) = cartRepository.add(product.toCartLine())
    fun remove(product: Product) = cartRepository.decrement(product.id)
}
