package com.smartgreen.feature.account

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartgreen.core.designsystem.component.SegmentedToggle
import com.smartgreen.core.designsystem.component.rupee
import com.smartgreen.core.designsystem.theme.SgColors
import com.smartgreen.core.model.CartSource
import com.smartgreen.core.model.UserProfile

private data class MenuEntry(val label: String, val icon: ImageVector, val badge: String? = null)

private val quickTiles = listOf(
    MenuEntry("Saved Address", Icons.Filled.Place),
    MenuEntry("Payment Modes", Icons.Filled.Payments),
    MenuEntry("My Refunds", Icons.Filled.Replay),
    MenuEntry("Green Money", Icons.Filled.AccountBalanceWallet),
)

private val menuEntries = listOf(
    MenuEntry("Smart Green Credit Card", Icons.Filled.CreditCard),
    MenuEntry("My Vouchers", Icons.Filled.ConfirmationNumber),
    MenuEntry("Partner Rewards", Icons.Filled.EmojiEvents, badge = "NEW"),
    MenuEntry("Account Statement", Icons.Filled.Description),
    MenuEntry("Corporate Rewards", Icons.Filled.BusinessCenter),
    MenuEntry("Student Rewards", Icons.Filled.School),
    MenuEntry("My Farm Mart Wishlist", Icons.Filled.BookmarkBorder),
    MenuEntry("Favourites", Icons.Filled.FavoriteBorder),
    MenuEntry("E-Gift Cards", Icons.Filled.CardGiftcard),
    MenuEntry("Allow kitchens to contact you", Icons.AutoMirrored.Filled.Chat),
)

@Composable
fun AccountRoute(
    viewModel: AccountViewModel,
    onBack: () -> Unit,
    onReordered: () -> Unit,
    onMenuClick: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = state.profile ?: return
    LazyColumn(Modifier.fillMaxSize().background(SgColors.Cream), contentPadding = contentPadding) {
        item { ProfileHeader(profile, onBack, onMenuClick) }
        item {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MembershipCard(profile, state.membershipExpanded, viewModel::toggleMembership)
                UpgradeBanner { onMenuClick("Green One Black") }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickTiles.forEach { tile ->
                        QuickTile(tile, Modifier.weight(1f)) { onMenuClick(tile.label) }
                    }
                }
                MenuList(onMenuClick)
            }
        }
        item {
            Text(
                "PAST ORDERS",
                style = MaterialTheme.typography.labelLarge,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 10.dp),
            )
            OrderTabs(state.orderTab, viewModel::selectOrderTab)
        }
        if (state.visibleOrders.isEmpty()) {
            item {
                Text(
                    "No orders yet", color = SgColors.InkMute, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                )
            }
        }
        items(state.visibleOrders, key = { it.id }) { order ->
            OrderCard(
                order = order,
                onReorder = { viewModel.reorder(order); onReordered() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
internal fun OrderTabs(selected: CartSource, onSelect: (CartSource) -> Unit) {
    SegmentedToggle(
        options = listOf("Food", "Farm Mart"),
        selectedIndex = selected.ordinal,
        onSelect = { onSelect(CartSource.entries[it]) },
        selectedColor = Color.White,
        selectedBackground = SgColors.Ink,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

@Composable
private fun ProfileHeader(profile: UserProfile, onBack: () -> Unit, onMenuClick: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(SgColors.AccountGradient)
            .statusBarsPadding()
            .padding(bottom = 24.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Surface(
                onClick = { onMenuClick("Help") },
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.2f),
            ) {
                Text("Help", color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
            }
            IconButton(onClick = { onMenuClick("More") }) { Icon(Icons.Filled.MoreVert, "More", tint = Color.White) }
        }
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(profile.name, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(profile.phone, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                Text(profile.email, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
            }
            Box(
                Modifier
                    .size(84.dp)
                    .border(BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)), CircleShape)
                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
                    .clickable { onMenuClick("Add photo") },
                contentAlignment = Alignment.Center,
            ) {
                Text("ADD\nPHOTO", color = Color.White, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun MembershipCard(profile: UserProfile, expanded: Boolean, onToggle: () -> Unit) {
    val membership = profile.membership
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White)
            .border(1.dp, SgColors.Divider, RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle).padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(membership.planName, color = SgColors.Terracotta, fontWeight = FontWeight.Black, fontSize = 22.sp)
            Spacer(Modifier.width(8.dp))
            if (membership.active) {
                Text(
                    "ACTIVE", color = Color.White, style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(SgColors.Leaf).padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Icon(if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = SgColors.InkMute)
        }
        Spacer(Modifier.height(6.dp))
        Text("${rupee(membership.savedAmount)} saved in ${membership.days} days", style = MaterialTheme.typography.titleSmall)
        Text("Explore all ${membership.planName} benefits", color = SgColors.InkMute, style = MaterialTheme.typography.bodyMedium)
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "Free delivery on orders above ₹149",
                    "Extra 10% off on weekly kits",
                    "Priority slots for Mom's & Family Kitchen",
                ).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}

@Composable
private fun UpgradeBanner(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SgColors.Forest)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "BLACK", color = SgColors.Amber, style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.border(1.dp, SgColors.Amber, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            "Your exclusive invite to upgrade is here! Join Green One Black now",
            color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f),
        )
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
    }
}

@Composable
private fun QuickTile(entry: MenuEntry, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.aspectRatio(0.95f).clip(RoundedCornerShape(16.dp)).background(Color.White)
            .border(1.dp, SgColors.Divider, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(entry.icon, null, tint = SgColors.Ink, modifier = Modifier.size(22.dp))
        Text(entry.label, style = MaterialTheme.typography.bodySmall, color = SgColors.InkMute, lineHeight = 15.sp)
    }
}

@Composable
private fun MenuList(onMenuClick: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White)
            .border(1.dp, SgColors.Divider, RoundedCornerShape(20.dp)),
    ) {
        menuEntries.forEachIndexed { index, entry ->
            Row(
                Modifier.fillMaxWidth().clickable { onMenuClick(entry.label) }.padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(entry.icon, null, tint = SgColors.Ink, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(16.dp))
                Text(entry.label, style = MaterialTheme.typography.bodyLarge)
                entry.badge?.let {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        it, color = Color.White, style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(SgColors.Terracotta).padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SgColors.InkFaint)
            }
            if (index < menuEntries.lastIndex) {
                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = SgColors.Divider)
            }
        }
    }
}
