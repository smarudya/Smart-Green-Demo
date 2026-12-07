package com.smartgreen.feature.cart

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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartgreen.core.designsystem.component.AddButton
import com.smartgreen.core.designsystem.component.SgImage
import com.smartgreen.core.designsystem.component.rupee
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.BillSummary
import com.smartgreen.core.model.CartLine
import com.smartgreen.core.model.CartSource

@Composable
fun CartRoute(viewModel: CartViewModel, onBack: () -> Unit, onOrderPlaced: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    state.placedOrder?.let { order ->
        AlertDialog(
            onDismissRequest = {},
            containerColor = Color.White,
            icon = { Icon(Icons.Filled.CheckCircle, null, tint = SgColors.Leaf, modifier = Modifier.size(48.dp)) },
            title = { Text("Order placed!") },
            text = { Text("Order ${order.id} · ${rupee(order.total)}\nArriving in about 20 minutes.") },
            confirmButton = {
                TextButton(onClick = { viewModel.acknowledgeOrder(); onOrderPlaced() }) { Text("Track in Orders") }
            },
        )
    }

    Column(Modifier.fillMaxSize().background(SgColors.Cream)) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).statusBarsPadding().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Your Cart", style = MaterialTheme.typography.titleLarge)
        }
        if (state.cart.isEmpty) {
            EmptyCart(onBack)
            return@Column
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            state.profile?.let { profile ->
                item {
                    Card {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, null, tint = SgColors.Terracotta)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Delivering to ${profile.addressTitle}", style = MaterialTheme.typography.titleSmall)
                                Text(profile.addressLine, color = SgColors.InkMute, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            CartSource.entries.forEach { source ->
                val lines = state.cart.linesFor(source)
                if (lines.isNotEmpty()) {
                    item(key = source.name) {
                        Card {
                            Text(
                                if (source == CartSource.Food) "Kitchens" else "Farm Mart · 20 mins",
                                style = MaterialTheme.typography.labelLarge,
                                color = SgColors.InkMute,
                            )
                            lines.forEach { line ->
                                CartLineRow(line, onAdd = { viewModel.increment(line) }, onRemove = { viewModel.decrement(line) })
                            }
                        }
                    }
                }
            }
            item { BillCard(state.bill) }
        }
        Row(
            Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(rupee(state.bill.grandTotal), style = MaterialTheme.typography.titleLarge)
                Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = SgColors.InkMute)
            }
            Button(
                onClick = viewModel::placeOrder,
                colors = ButtonDefaults.buttonColors(containerColor = SgColors.Leaf),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(52.dp),
            ) { Text("Place Order", fontWeight = FontWeight.ExtraBold) }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

@Composable
private fun CartLineRow(line: CartLine, onAdd: () -> Unit, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SgImage(line.imageUrl, Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)), line.name)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(line.name, style = MaterialTheme.typography.titleSmall)
            Text(line.subtitle, color = SgColors.InkMute, style = MaterialTheme.typography.bodySmall)
        }
        AddButton(line.quantity, onAdd, onRemove)
        Spacer(Modifier.width(12.dp))
        Text(rupee(line.total), style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(56.dp))
    }
}

@Composable
private fun BillCard(bill: BillSummary) {
    Card {
        Text("Bill Details", style = MaterialTheme.typography.titleMedium)
        BillRow("Item total", rupee(bill.itemTotal))
        BillRow("Delivery fee", if (bill.deliveryFee == 0) "FREE" else rupee(bill.deliveryFee), highlight = bill.deliveryFee == 0)
        BillRow("Platform fee", rupee(bill.platformFee))
        if (bill.discount > 0) BillRow("Freecash applied", "−${rupee(bill.discount)}", highlight = true)
        if (bill.freeDeliveryRemaining > 0) {
            Text(
                "Add ${rupee(bill.freeDeliveryRemaining)} more for free delivery",
                color = SgColors.Terracotta,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        HorizontalDivider(color = SgColors.Divider)
        BillRow("To pay", rupee(bill.grandTotal), bold = true)
    }
}

@Composable
private fun BillRow(label: String, value: String, highlight: Boolean = false, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            label, modifier = Modifier.weight(1f),
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (bold) SgColors.Ink else SgColors.InkMute,
        )
        Text(
            value,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (highlight) SgColors.Leaf else SgColors.Ink,
        )
    }
}

@Composable
private fun EmptyCart(onBrowse: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(96.dp).background(SgColors.TerracottaSoft, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ShoppingCart, null, tint = SgColors.Terracotta, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("Your cart is empty", style = MaterialTheme.typography.titleLarge)
            Text("Add fresh items from kitchens or Farm Mart", color = SgColors.InkMute)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBrowse, colors = ButtonDefaults.buttonColors(containerColor = SgColors.Terracotta)) {
                Text("Browse")
            }
        }
    }
}
