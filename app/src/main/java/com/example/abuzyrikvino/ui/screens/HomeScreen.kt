package com.example.abuzyrikvino.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.abuzyrikvino.model.WineCategory
import com.example.abuzyrikvino.ui.components.FeaturedWineCard
import com.example.abuzyrikvino.ui.components.ShimmerCard
import com.example.abuzyrikvino.ui.components.WineGridCard
import com.example.abuzyrikvino.viewmodel.WineUiState
import java.time.LocalDate

@Composable
fun HomeScreen(
    state: WineUiState,
    contentPadding: PaddingValues,
    onWineClick: (Int) -> Unit,
    onCategoryClick: (WineCategory) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(18.dp)
        ) {
            Column {
                Text("Винный Гид", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("Подбирайте вина по вкусу, региону и настроению", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WineCategory.entries.forEach { category ->
                AssistChip(onClick = { onCategoryClick(category) }, label = { Text(category.title) })
            }
        }

        SectionTitle("Вино дня")
        if (state.isLoading) {
            ShimmerCard()
        } else {
            val dayWine = state.wines.takeIf { it.isNotEmpty() }
                ?.let { wines -> wines[LocalDate.now().dayOfYear % wines.size] }
            dayWine?.let { wine ->
                FeaturedWineCard(wine = wine, onClick = { onWineClick(wine.id) })
            }
        }

        SectionTitle("Популярные вина")
        if (state.isLoading) {
            repeat(2) { ShimmerCard() }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.wines.drop(1).take(4).chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { wine ->
                            WineGridCard(wine, onClick = { onWineClick(wine.id) }, modifier = Modifier.weight(1f))
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
}
