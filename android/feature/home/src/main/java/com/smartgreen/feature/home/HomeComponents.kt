package com.smartgreen.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartgreen.core.designsystem.component.AddButton
import com.smartgreen.core.designsystem.component.RatingLine
import com.smartgreen.core.designsystem.component.RatingPill
import com.smartgreen.core.designsystem.component.RotatingSearchBar
import com.smartgreen.core.designsystem.component.SgImage
import com.smartgreen.core.designsystem.component.VegMark
import com.smartgreen.core.designsystem.component.rupee
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.Cart
import com.smartgreen.core.model.Category
import com.smartgreen.core.model.Dish
import com.smartgreen.core.model.FilterChip
import com.smartgreen.core.model.Kitchen
import com.smartgreen.core.model.PricingPolicy
import com.smartgreen.core.model.PromoTile
import com.smartgreen.core.model.Service

@Composable
internal fun HomeHero(
    state: HomeUiState,
    onToggleVeg: () -> Unit,
    onSelectFilter: (String) -> Unit,
    onOpenService: (Service) -> Unit,
    onOpenAccount: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(SgColors.HeroGradient)
            .statusBarsPadding()
            .padding(top = 8.dp, bottom = 16.dp),
    ) {
        LocationBar(state, onOpenAccount)
        Spacer(Modifier.height(14.dp))
        ServiceTabs(selected = Service.Food, onSelect = onOpenService)
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.06f))
                .padding(top = 14.dp),
        ) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                RotatingSearchBar(hints = state.catalog.hints, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                VegToggle(checked = state.filters.vegOnly, onToggle = onToggleVeg)
            }
            Spacer(Modifier.height(14.dp))
            FilterChipsRow(state.catalog.filters, state.filters.selectedFilterId, onSelectFilter)
            FestBanner(state.catalog.promos)
        }
    }
}

@Composable
private fun LocationBar(state: HomeUiState, onOpenAccount: () -> Unit) {
    val profile = state.profile ?: return
    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(profile.addressTitle, color = Color.White, style = MaterialTheme.typography.titleLarge)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
            }
            Text(
                profile.addressLine,
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (profile.membership.active) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SgColors.Amber)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text("FREE", color = SgColors.Forest, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            onClick = onOpenAccount,
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        ) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(26.dp).background(SgColors.Terracotta, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        profile.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                Icon(Icons.Filled.Menu, "Account", tint = Color.White, modifier = Modifier.padding(start = 4.dp).size(20.dp))
            }
        }
    }
}

private val Service.icon: ImageVector
    get() = when (this) {
        Service.Food -> Icons.Filled.Fastfood
        Service.Mart -> Icons.Filled.ShoppingBasket
        Service.Kits -> Icons.Filled.Inventory2
        Service.Nutri -> Icons.Filled.MonitorHeart
    }

@Composable
fun ServiceTabs(selected: Service, onSelect: (Service) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Service.entries.forEach { service ->
            val isSelected = service == selected
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                    .background(if (isSelected) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = if (isSelected) 0.35f else 0.1f),
                        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                    )
                    .clickable { onSelect(service) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    Icon(service.icon, null, tint = SgColors.Amber, modifier = Modifier.size(34.dp).padding(bottom = 4.dp))
                    service.badge?.let {
                        Text(
                            it,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .offset(y = 6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SgColors.Link)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    service.label,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun VegToggle(checked: Boolean, onToggle: () -> Unit) {
    Column(
        Modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("VEG", fontWeight = FontWeight.Black, fontSize = 11.sp, color = SgColors.Ink)
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.scale(0.6f).height(22.dp),
            colors = SwitchDefaults.colors(checkedTrackColor = SgColors.Leaf),
        )
    }
}

private val FilterChip.icon: ImageVector
    get() = when (id) {
        "99" -> Icons.Filled.Sell
        "offers" -> Icons.Filled.Discount
        "bolt" -> Icons.Filled.Bolt
        "tiffin" -> Icons.Filled.LunchDining
        "healthy" -> Icons.Filled.Spa
        else -> Icons.Filled.GridView
    }

@Composable
private fun FilterChipsRow(filters: List<FilterChip>, selectedId: String, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        items(filters, key = { it.id }) { chip ->
            val selected = chip.id == selectedId
            Column(
                Modifier.clickable { onSelect(chip.id) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.TopCenter) {
                    Icon(chip.icon, null, tint = Color.White.copy(alpha = if (selected) 1f else 0.75f), modifier = Modifier.size(24.dp))
                    chip.badge?.let {
                        Text(
                            it, fontSize = 7.sp, fontWeight = FontWeight.Black, color = Color.White,
                            modifier = Modifier.offset(y = (-6).dp).clip(RoundedCornerShape(3.dp))
                                .background(SgColors.Terracotta).padding(horizontal = 3.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(chip.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .width(34.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (selected) Color.White else Color.Transparent),
                )
            }
        }
    }
}

@Composable
private fun FestBanner(promos: List<PromoTile>) {
    Column(Modifier.padding(top = 16.dp)) {
        Text(
            buildAnnotatedString {
                append("GREEN")
                withStyle(SpanStyle(color = SgColors.Amber)) { append("FEST") }
            },
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(promos, key = { it.id }) { promo ->
                Box(
                    Modifier
                        .width(118.dp)
                        .height(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SgColors.PromoTile),
                ) {
                    SgImage(
                        promo.imageUrl,
                        Modifier.size(64.dp).align(Alignment.BottomEnd).offset(x = 8.dp, y = 8.dp).clip(CircleShape),
                    )
                    Column(Modifier.padding(10.dp)) {
                        Text(promo.title, color = Color.White, style = MaterialTheme.typography.labelLarge)
                        Text(promo.subtitle, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            buildAnnotatedString {
                append("FREE DELIVERY WITH GREEN ONE ABOVE ")
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) { append("₹199") }
                append(" ")
                withStyle(SpanStyle(color = SgColors.Amber)) { append(rupee(PricingPolicy.FREE_DELIVERY_THRESHOLD)) }
            },
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
    }
}

@Composable
internal fun KitchenRailCard(kitchen: Kitchen, onClick: () -> Unit) {
    Column(Modifier.width(140.dp).clickable(onClick = onClick)) {
        Box(Modifier.size(140.dp).clip(RoundedCornerShape(18.dp))) {
            SgImage(kitchen.imageUrl, Modifier.fillMaxSize(), kitchen.name)
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.75f)),
                ),
            )
            if (kitchen.isMember) {
                Text(
                    "one", color = SgColors.TerracottaDeep, fontWeight = FontWeight.Black, fontSize = 12.sp,
                    modifier = Modifier.padding(8.dp).clip(RoundedCornerShape(6.dp)).background(Color.White)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
            Icon(
                Icons.Filled.FavoriteBorder, "Favourite", tint = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(22.dp),
            )
            Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
                Text(kitchen.offerTitle, color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Text(kitchen.offerSubtitle, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            if (kitchen.isAd) {
                Text(
                    "AD", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(kitchen.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        RatingLine(kitchen.rating, kitchen.etaLabel)
        Text(kitchen.cuisine, style = MaterialTheme.typography.bodyMedium, color = SgColors.InkMute, maxLines = 1)
    }
}

@Composable
internal fun ValueStoreSection(
    dishes: List<Dish>,
    cart: Cart,
    onAdd: (Dish) -> Unit,
    onRemove: (Dish) -> Unit,
) {
    Column(
        Modifier
            .padding(start = 12.dp, end = 12.dp, top = 24.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(SgColors.Sky)
            .border(1.dp, SgColors.Link.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
            .padding(vertical = 16.dp),
    ) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "₹99", fontWeight = FontWeight.Black, fontSize = 22.sp, color = SgColors.Amber,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(SgColors.Ink).padding(horizontal = 6.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("store", fontWeight = FontWeight.Black, fontSize = 22.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                buildAnnotatedString {
                    append("Meals at ₹99 + ")
                    withStyle(SpanStyle(color = SgColors.Terracotta)) { append("Free Delivery") }
                },
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Text("View All", color = SgColors.Link, style = MaterialTheme.typography.titleSmall)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SgColors.Link)
        }
        Spacer(Modifier.height(14.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(dishes, key = { it.id }) { dish ->
                DishRailCard(dish, cart.quantityOf(dish.id), onAdd = { onAdd(dish) }, onRemove = { onRemove(dish) })
            }
        }
    }
}

@Composable
private fun DishRailCard(dish: Dish, quantity: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Column(Modifier.width(124.dp)) {
        Box(Modifier.size(124.dp)) {
            SgImage(dish.imageUrl, Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)), dish.name)
            AddButton(
                quantity = quantity, onAdd = onAdd, onRemove = onRemove,
                modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Top) {
            VegMark(dish.isVeg, Modifier.padding(top = 3.dp))
            Spacer(Modifier.width(4.dp))
            Text(dish.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                rupee(dish.mrp), style = MaterialTheme.typography.bodySmall, color = SgColors.InkFaint,
                textDecoration = TextDecoration.LineThrough,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                rupee(dish.price), fontWeight = FontWeight.Black,
                modifier = Modifier.background(SgColors.Amber).padding(horizontal = 4.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        RatingPill(dish.rating, dish.ratingCount)
        Spacer(Modifier.height(4.dp))
        Text(dish.kitchenName, style = MaterialTheme.typography.bodySmall, color = SgColors.InkMute, maxLines = 1)
    }
}

@Composable
internal fun FreecashBanner() {
    Row(
        Modifier
            .padding(top = 24.dp)
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(SgColors.Forest, SgColors.ForestLight)))
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Use your Freecash : ${rupee(PricingPolicy.FREECASH)}",
                color = Color.White, style = MaterialTheme.typography.titleLarge,
            )
            Text(
                "Auto-applied on orders above ${rupee(PricingPolicy.FREECASH_MIN_ORDER)}",
                color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium,
            )
        }
        Box(
            Modifier.size(56.dp).background(SgColors.Amber, CircleShape)
                .border(3.dp, Color(0xFFFFD978), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("₹", fontSize = 26.sp, fontWeight = FontWeight.Black, color = SgColors.TerracottaDeep)
        }
    }
}

@Composable
internal fun MindCategory(category: Category) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SgImage(category.imageUrl, Modifier.size(76.dp).clip(CircleShape), category.name)
        Spacer(Modifier.height(6.dp))
        Text(category.name, style = MaterialTheme.typography.labelLarge, color = SgColors.InkMute)
    }
}

@Composable
internal fun KitchenListCard(kitchen: Kitchen, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(120.dp).aspectRatio(0.85f).clip(RoundedCornerShape(18.dp))) {
            SgImage(kitchen.imageUrl, Modifier.fillMaxSize(), kitchen.name)
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.7f)),
                ),
            )
            Text(
                "${kitchen.offerTitle} ${kitchen.offerSubtitle}",
                color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(kitchen.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            RatingLine(kitchen.rating, kitchen.etaLabel)
            Spacer(Modifier.height(2.dp))
            Text(kitchen.cuisine, color = SgColors.InkMute, style = MaterialTheme.typography.bodyMedium)
            Text(kitchen.area, color = SgColors.InkMute, style = MaterialTheme.typography.bodyMedium)
            if (kitchen.isPureVeg) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegMark(true)
                    Spacer(Modifier.width(4.dp))
                    Text("Pure Veg", color = SgColors.Leaf, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
