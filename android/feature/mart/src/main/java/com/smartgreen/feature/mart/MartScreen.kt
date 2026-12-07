package com.smartgreen.feature.mart

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartgreen.core.designsystem.component.AddButton
import com.smartgreen.core.designsystem.component.AddButtonStyle
import com.smartgreen.core.designsystem.component.PriceRow
import com.smartgreen.core.designsystem.component.RotatingSearchBar
import com.smartgreen.core.designsystem.component.SectionHeader
import com.smartgreen.core.designsystem.component.SgImage
import com.smartgreen.core.designsystem.component.VegMark
import com.smartgreen.core.designsystem.component.rupee
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.BillSummary
import com.smartgreen.core.model.Category
import com.smartgreen.core.model.PricingPolicy
import com.smartgreen.core.model.Product

@Composable
fun MartRoute(viewModel: MartViewModel, addressLine: String, contentPadding: PaddingValues) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(Color.White)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
            item { MartHeader(state.content.hints, addressLine) }
            item {
                Spacer(Modifier.height(24.dp))
                SectionHeader("Farm to Door", actionLabel = "See All")
                Spacer(Modifier.height(12.dp))
                ProductRail(state.farmToDoor, state, viewModel)
            }
            item {
                Spacer(Modifier.height(28.dp))
                SectionHeader("Fresh items")
                Spacer(Modifier.height(12.dp))
                CategoryGrid(state.content.categories)
            }
            item {
                Spacer(Modifier.height(28.dp))
                SectionHeader("Sprouts & Greens", actionLabel = "See All")
                Spacer(Modifier.height(12.dp))
                ProductRail(state.sproutsAndGreens, state, viewModel)
                Spacer(Modifier.height(72.dp))
            }
        }
        FreeDeliveryStrip(
            bill = state.bill,
            hasItems = !state.cart.isEmpty,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = contentPadding.calculateBottomPadding()),
        )
    }
}

@Composable
private fun MartHeader(hints: List<String>, addressLine: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(SgColors.MartGradient)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Bolt, null, tint = SgColors.Leaf)
            Text("Farm Mart", style = MaterialTheme.typography.headlineSmall, color = SgColors.Forest)
            Spacer(Modifier.width(8.dp))
            Text(
                "20 mins", color = Color.White, style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(SgColors.Link).padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        Text(addressLine, color = SgColors.InkMute, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RotatingSearchBar(hints, Modifier.weight(1f), showMic = false)
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)
                    .border(1.dp, SgColors.Divider, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.BookmarkBorder, "Wishlist", tint = SgColors.Forest) }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Made In Small Batches", "50G Protein Per Pack").forEach {
                Text(
                    it, style = MaterialTheme.typography.labelMedium, color = SgColors.Forest,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color.White)
                        .border(1.dp, SgColors.Leaf.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun ProductRail(products: List<Product>, state: MartUiState, viewModel: MartViewModel) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                quantity = state.cart.quantityOf(product.id),
                onAdd = { viewModel.add(product) },
                onRemove = { viewModel.remove(product) },
            )
        }
    }
}

@Composable
private fun ProductCard(product: Product, quantity: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Column(Modifier.width(120.dp)) {
        Box(Modifier.size(120.dp)) {
            SgImage(product.imageUrl, Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)), product.name, SgColors.Mint)
            product.tag?.let {
                Text(
                    it, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.clip(RoundedCornerShape(topStart = 14.dp, bottomEnd = 10.dp))
                        .background(SgColors.Link).padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Icon(
                Icons.Filled.BookmarkBorder, null, tint = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(20.dp),
            )
            VegMark(true, Modifier.align(Alignment.BottomStart).padding(6.dp).background(Color.White))
            AddButton(
                quantity, onAdd, onRemove, style = AddButtonStyle.Mart,
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            product.packSize, style = MaterialTheme.typography.labelMedium, color = SgColors.Link,
            modifier = Modifier.clip(RoundedCornerShape(6.dp)).border(1.dp, SgColors.Link.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                .background(SgColors.Sky).padding(horizontal = 6.dp, vertical = 1.dp),
        )
        Spacer(Modifier.height(4.dp))
        PriceRow(product.price, product.mrp)
        Text(product.unitPriceLabel, style = MaterialTheme.typography.bodySmall, color = SgColors.InkMute)
        Text("${product.discountPercent}% OFF", style = MaterialTheme.typography.labelMedium, color = SgColors.Leaf)
        Text("${product.name} (${product.localName})", style = MaterialTheme.typography.bodyMedium, maxLines = 2)
        Text(product.etaLabel, style = MaterialTheme.typography.labelSmall, color = SgColors.InkMute)
    }
}

@Composable
private fun CategoryGrid(categories: List<Category>) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        categories.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { category ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(SgColors.Sky)
                                .padding(10.dp),
                        ) {
                            SgImage(category.imageUrl, Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)), category.name, SgColors.Sky)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(category.name, style = MaterialTheme.typography.labelLarge)
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun FreeDeliveryStrip(bill: BillSummary, hasItems: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(SgColors.Mint)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val text = when {
            !hasItems -> buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Black)) { append("FREE DELIVERY") }
                append(" on orders above ${rupee(PricingPolicy.FREE_DELIVERY_THRESHOLD)}")
            }
            bill.freeDeliveryRemaining > 0 -> buildAnnotatedString {
                append("Add ")
                withStyle(SpanStyle(fontWeight = FontWeight.Black)) { append(rupee(bill.freeDeliveryRemaining)) }
                append(" more for FREE DELIVERY")
            }
            else -> buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Black, color = SgColors.Leaf)) { append("Yay! FREE DELIVERY unlocked") }
            }
        }
        Text(text, style = MaterialTheme.typography.bodyMedium)
        if (hasItems) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = {
                    (bill.itemTotal.toFloat() / PricingPolicy.FREE_DELIVERY_THRESHOLD).coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = SgColors.Leaf,
                trackColor = Color.White,
            )
        }
    }
}
