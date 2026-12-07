package com.smartgreen.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartgreen.core.designsystem.component.SectionHeader
import com.smartgreen.core.designsystem.component.SegmentedToggle
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.Service

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onOpenKitchen: (String) -> Unit,
    onOpenService: (Service) -> Unit,
    onOpenAccount: () -> Unit,
    contentPadding: PaddingValues,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onToggleVeg = viewModel::toggleVeg,
        onSelectFilter = viewModel::selectFilter,
        onSelectSort = viewModel::selectSort,
        onAddDish = viewModel::addDish,
        onRemoveDish = viewModel::removeDish,
        onOpenKitchen = onOpenKitchen,
        onOpenService = onOpenService,
        onOpenAccount = onOpenAccount,
        contentPadding = contentPadding,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggleVeg: () -> Unit,
    onSelectFilter: (String) -> Unit,
    onSelectSort: (KitchenSort) -> Unit,
    onAddDish: (com.smartgreen.core.model.Dish) -> Unit,
    onRemoveDish: (com.smartgreen.core.model.Dish) -> Unit,
    onOpenKitchen: (String) -> Unit,
    onOpenService: (Service) -> Unit,
    onOpenAccount: () -> Unit,
    contentPadding: PaddingValues,
) {
    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = SgColors.Terracotta)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SgColors.Cream),
        contentPadding = contentPadding,
    ) {
        item(key = "hero") {
            HomeHero(
                state = state,
                onToggleVeg = onToggleVeg,
                onSelectFilter = onSelectFilter,
                onOpenService = onOpenService,
                onOpenAccount = onOpenAccount,
            )
        }
        item(key = "sort") {
            SegmentedToggle(
                options = KitchenSort.entries.map { it.label },
                selectedIndex = state.filters.sort.ordinal,
                onSelect = { onSelectSort(KitchenSort.entries[it]) },
                selectedColor = SgColors.Leaf,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 14.dp),
            )
        }
        item(key = "rail") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.railKitchens, key = { it.id }) { kitchen ->
                    KitchenRailCard(kitchen, onClick = { onOpenKitchen(kitchen.id) })
                }
            }
        }
        if (state.valueDishes.isNotEmpty()) {
            item(key = "value") {
                ValueStoreSection(
                    dishes = state.valueDishes,
                    cart = state.cart,
                    onAdd = onAddDish,
                    onRemove = onRemoveDish,
                )
            }
        }
        item(key = "freecash") { FreecashBanner() }
        item(key = "mind") {
            Spacer(Modifier.height(24.dp))
            SectionHeader("What's on your mind?")
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.catalog.mindCategories, key = { it.id }) { MindCategory(it) }
            }
        }
        item(key = "allHeader") {
            Spacer(Modifier.height(28.dp))
            Text(
                "${state.allKitchens.size} kitchens to explore".uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = SgColors.InkMute,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(12.dp))
        }
        items(state.allKitchens, key = { "all-${it.id}" }) { kitchen ->
            KitchenListCard(kitchen, onClick = { onOpenKitchen(kitchen.id) })
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
