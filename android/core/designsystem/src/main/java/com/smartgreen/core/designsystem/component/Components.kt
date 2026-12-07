package com.smartgreen.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smartgreen.core.designsystem.theme.SgColors
import kotlinx.coroutines.delay

fun rupee(amount: Int): String = "₹" + "%,d".format(amount)

/** Remote image with a flat colour placeholder so the UI stays intact offline. */
@Composable
fun SgImage(
    url: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    placeholder: Color = SgColors.TerracottaSoft,
) {
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        placeholder = ColorPainter(placeholder),
        error = ColorPainter(placeholder),
        modifier = modifier,
    )
}

@Composable
fun VegMark(isVeg: Boolean = true, modifier: Modifier = Modifier) {
    val color = if (isVeg) SgColors.Leaf else Color(0xFFD32F2F)
    Box(
        modifier = modifier
            .size(14.dp)
            .border(1.5.dp, color, RoundedCornerShape(3.dp))
            .padding(3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
    }
}

@Composable
fun RatingLine(rating: Double, trailing: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(17.dp).background(SgColors.Leaf, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Star, null, tint = Color.White, modifier = Modifier.size(11.dp))
        }
        Spacer(Modifier.width(4.dp))
        Text(
            "$rating • $trailing",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun RatingPill(rating: Double, count: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(SgColors.LeafSoft)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Star, null, tint = SgColors.Leaf, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(2.dp))
        Text("$rating ($count)", style = MaterialTheme.typography.labelMedium, color = SgColors.Leaf)
    }
}

enum class AddButtonStyle { Food, Mart }

/** "+" button that becomes a quantity stepper once the item is in the cart. */
@Composable
fun AddButton(
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    style: AddButtonStyle = AddButtonStyle.Food,
) {
    val accent = if (style == AddButtonStyle.Mart) SgColors.Link else SgColors.Leaf
    val shape = RoundedCornerShape(10.dp)
    if (quantity == 0) {
        Surface(
            onClick = onAdd,
            shape = shape,
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            shadowElevation = 2.dp,
            modifier = modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, "Add", tint = accent, modifier = Modifier.size(22.dp))
            }
        }
    } else {
        Row(
            modifier
                .height(36.dp)
                .clip(shape)
                .background(accent),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Remove, "Remove", tint = Color.White,
                modifier = Modifier.clickable(onClick = onRemove).padding(8.dp).size(16.dp),
            )
            AnimatedContent(
                targetState = quantity,
                transitionSpec = { slideInVertically { -it } togetherWith slideOutVertically { it } },
                label = "qty",
            ) {
                Text("$it", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
            Icon(
                Icons.Filled.Add, "Add", tint = Color.White,
                modifier = Modifier.clickable(onClick = onAdd).padding(8.dp).size(16.dp),
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionColor: Color = SgColors.Link,
    onAction: () -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (actionLabel != null) {
            Row(Modifier.clickable(onClick = onAction), verticalAlignment = Alignment.CenterVertically) {
                Text(actionLabel, color = actionColor, style = MaterialTheme.typography.titleSmall)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = actionColor)
            }
        }
    }
}

@Composable
fun SegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = SgColors.Terracotta,
    selectedBackground: Color = Color.White,
    trackColor: Color = Color(0xFFEDEFF2),
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .padding(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) selectedBackground else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) selectedColor else SgColors.InkMute,
                )
            }
        }
    }
}

/** Search field with a rotating "Search for '…'" hint, as on quick-commerce home screens. */
@Composable
fun RotatingSearchBar(
    hints: List<String>,
    modifier: Modifier = Modifier,
    showMic: Boolean = true,
    onClick: () -> Unit = {},
) {
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(hints) {
        while (hints.size > 1) {
            delay(2500)
            index = (index + 1) % hints.size
        }
    }
    Row(
        modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, SgColors.Divider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, null, tint = SgColors.InkMute)
        Spacer(Modifier.width(10.dp))
        Text("Search for ", color = SgColors.InkMute, style = MaterialTheme.typography.bodyLarge)
        AnimatedContent(
            targetState = hints.getOrElse(index) { "" },
            transitionSpec = { slideInVertically { it } togetherWith slideOutVertically { -it } },
            label = "hint",
            modifier = Modifier.weight(1f),
        ) {
            Text("'$it'", color = SgColors.InkMute, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
        }
        if (showMic) {
            Box(Modifier.width(1.dp).height(24.dp).background(SgColors.Divider))
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Filled.Mic, "Voice search", tint = SgColors.Terracotta)
        }
    }
}

@Composable
fun PriceRow(price: Int, mrp: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Text(rupee(price), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        if (mrp > price) {
            Spacer(Modifier.width(4.dp))
            Text(
                rupee(mrp),
                style = MaterialTheme.typography.bodySmall,
                color = SgColors.InkFaint,
                textDecoration = TextDecoration.LineThrough,
            )
        }
    }
}

@Composable
fun FloatingCartBar(
    itemCount: Int,
    total: Int,
    onViewCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = itemCount > 0,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
        modifier = modifier,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SgColors.Leaf)
                .clickable(onClick = onViewCart)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "$itemCount item${if (itemCount > 1) "s" else ""} | ${rupee(total)}",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("View Cart", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
            }
        }
    }
}
