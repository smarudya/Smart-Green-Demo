package com.smartgreen.feature.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartgreen.core.designsystem.theme.SgColors

@Composable
fun ReorderRoute(viewModel: AccountViewModel, onReordered: () -> Unit, contentPadding: PaddingValues) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().background(SgColors.Cream), contentPadding = contentPadding) {
        item {
            Text(
                "Reorder",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth().background(Color.White).statusBarsPadding().padding(16.dp),
            )
            Text(
                "Your favourites, one tap away",
                color = SgColors.InkMute,
                modifier = Modifier.fillMaxWidth().background(Color.White).padding(start = 16.dp, bottom = 12.dp),
            )
            Spacer(Modifier.height(8.dp))
            OrderTabs(state.orderTab, viewModel::selectOrderTab)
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
