package com.smartgreen.feature.home.kitchen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.smartgreen.core.data.CartRepository
import com.smartgreen.core.data.CatalogRepository
import com.smartgreen.core.data.toCartLine
import com.smartgreen.core.designsystem.component.AddButton
import com.smartgreen.core.designsystem.component.PriceRow
import com.smartgreen.core.designsystem.component.RatingLine
import com.smartgreen.core.designsystem.component.RatingPill
import com.smartgreen.core.designsystem.component.SgImage
import com.smartgreen.core.designsystem.component.VegMark
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.Cart
import com.smartgreen.core.model.Dish
import com.smartgreen.core.model.Kitchen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KitchenUiState(val kitchen: Kitchen? = null, val dishes: List<Dish> = emptyList(), val cart: Cart = Cart())

class KitchenViewModel(
    kitchenId: String,
    catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {
    private val content = MutableStateFlow<Pair<Kitchen?, List<Dish>>>(null to emptyList())

    val uiState: StateFlow<KitchenUiState> = combine(content, cartRepository.cart) { (kitchen, dishes), cart ->
        KitchenUiState(kitchen, dishes, cart)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KitchenUiState())

    init {
        viewModelScope.launch {
            content.value = catalogRepository.kitchen(kitchenId) to catalogRepository.dishesFor(kitchenId)
        }
    }

    fun add(dish: Dish) = cartRepository.add(dish.toCartLine())
    fun remove(dish: Dish) = cartRepository.decrement(dish.id)
}

@Composable
fun KitchenRoute(viewModel: KitchenViewModel, onBack: () -> Unit, contentPadding: PaddingValues) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val kitchen = state.kitchen ?: return
    LazyColumn(Modifier.fillMaxSize().background(Color.White), contentPadding = contentPadding) {
        item {
            Box {
                SgImage(kitchen.imageUrl, Modifier.fillMaxWidth().height(220.dp), kitchen.name)
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.statusBarsPadding().padding(8.dp).background(Color.White, CircleShape),
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            }
        }
        item {
            Column(
                Modifier
                    .offset(y = (-24).dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(16.dp),
            ) {
                Text(kitchen.name, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                RatingLine(kitchen.rating, kitchen.etaLabel)
                Text("${kitchen.cuisine} · ${kitchen.area}", color = SgColors.InkMute)
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SgColors.TerracottaSoft)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LocalOffer, null, tint = SgColors.Terracotta, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${kitchen.offerTitle} ${kitchen.offerSubtitle}",
                        style = MaterialTheme.typography.titleSmall,
                        color = SgColors.TerracottaDeep,
                    )
                }
            }
        }
        item {
            Text(
                "MENU",
                style = MaterialTheme.typography.labelLarge,
                color = SgColors.InkMute,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        if (state.dishes.isEmpty()) {
            item {
                Text(
                    "Menu is being prepared. Check back soon.",
                    color = SgColors.InkMute,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        items(state.dishes, key = { it.id }) { dish ->
            DishRow(
                dish = dish,
                quantity = state.cart.quantityOf(dish.id),
                onAdd = { viewModel.add(dish) },
                onRemove = { viewModel.remove(dish) },
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = SgColors.Divider)
        }
    }
}

@Composable
private fun DishRow(dish: Dish, quantity: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            VegMark(dish.isVeg)
            Spacer(Modifier.height(6.dp))
            Text(dish.name, style = MaterialTheme.typography.titleMedium)
            PriceRow(dish.price, dish.mrp)
            Spacer(Modifier.height(4.dp))
            RatingPill(dish.rating, dish.ratingCount)
            Spacer(Modifier.height(6.dp))
            Text(dish.description, color = SgColors.InkMute, style = MaterialTheme.typography.bodyMedium)
        }
        Box(Modifier.size(120.dp)) {
            SgImage(dish.imageUrl, Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)), dish.name)
            AddButton(
                quantity, onAdd, onRemove,
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = 12.dp),
            )
        }
    }
}
