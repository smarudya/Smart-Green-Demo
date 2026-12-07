package com.smartgreen.feature.account

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.smartgreen.core.designsystem.component.SgImage
import com.smartgreen.core.designsystem.component.rupee
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.Order
import com.smartgreen.core.model.OrderStatus

@Composable
fun OrderCard(order: Order, onReorder: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, SgColors.Divider, RoundedCornerShape(20.dp)),
    ) {
        Row(
            Modifier.fillMaxWidth().background(Color(0xFFF7F8FA)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SgImage(order.imageUrl, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)), order.storeName)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(order.storeName, style = MaterialTheme.typography.titleMedium)
                Text(order.storeArea, color = SgColors.InkMute, style = MaterialTheme.typography.bodySmall)
            }
            val delivered = order.status == OrderStatus.Delivered
            Text(
                order.status.label,
                color = if (delivered) SgColors.Leaf else SgColors.Terracotta,
                style = MaterialTheme.typography.titleSmall,
            )
            if (delivered) {
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.CheckCircle, null, tint = SgColors.Leaf, modifier = Modifier.size(18.dp))
            }
        }
        Column(Modifier.padding(14.dp)) {
            order.lines.take(2).forEach { line ->
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${line.quantity} X",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFF1F3F5))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(line.name, style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (order.lines.size > 2) {
                Text(
                    "& ${order.lines.size - 2} more", color = SgColors.InkMute,
                    textDecoration = TextDecoration.Underline, style = MaterialTheme.typography.bodySmall,
                )
            }
            if (order.status == OrderStatus.Delivered) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = SgColors.Divider)
                Row(Modifier.fillMaxWidth().height(64.dp).padding(top = 10.dp)) {
                    Ratings("Food Rating", order.foodRating, Modifier.weight(1f))
                    Box(Modifier.width(1.dp).fillMaxHeight().background(SgColors.Divider))
                    Ratings("Delivery Rating", order.deliveryRating, Modifier.weight(1f).padding(start = 12.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onReorder,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SgColors.TerracottaSoft, contentColor = SgColors.Terracotta),
            ) { Text("Reorder", fontWeight = FontWeight.ExtraBold) }
            Spacer(Modifier.height(8.dp))
            Text(
                "Ordered: ${order.placedAtLabel} • Bill Total: ${rupee(order.total)}",
                color = SgColors.InkMute,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun Ratings(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, color = SgColors.InkMute, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(4.dp))
        Row {
            repeat(5) { index ->
                Icon(
                    Icons.Filled.Star, null,
                    tint = if (index < value) SgColors.Star else Color(0xFFDDE0E4),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
