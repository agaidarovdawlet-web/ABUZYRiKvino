package com.example.abuzyrikvino.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.abuzyrikvino.ui.components.CategoryChips
import com.example.abuzyrikvino.ui.components.ShimmerCard
import com.example.abuzyrikvino.ui.components.WineListCard
import com.example.abuzyrikvino.viewmodel.WineUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: WineUiState,
    contentPadding: PaddingValues,
    onWineClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onSearch: (String) -> Unit,
    onCategory: (com.example.abuzyrikvino.model.WineCategory?) -> Unit,
    onCountry: (String) -> Unit,
    onYear: (String) -> Unit,
    onPrice: (String) -> Unit,
    onRating: (Int) -> Unit,
    onResetFilters: () -> Unit
) {
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize().padding(contentPadding)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Каталог вин", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearch,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Поиск по названию, стране или сорту") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
                    )
                    CategoryChips(state.selectedCategory, onCategory, Modifier.horizontalScroll(rememberScrollState()))
                    FilterRow(
                        countries = listOf("Все") + state.wines.map { it.country }.distinct(),
                        years = listOf("Все") + state.wines.map { it.year.toString() }.distinct().sortedDescending(),
                        selectedCountry = state.countryFilter,
                        selectedYear = state.yearFilter,
                        selectedPrice = state.priceFilter,
                        selectedRating = state.ratingFilter,
                        onCountry = onCountry,
                        onYear = onYear,
                        onPrice = onPrice,
                        onRating = onRating
                    )
                }
            }
            if (state.isLoading) {
                items(4) { ShimmerCard() }
            } else if (state.catalogWines.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Ничего не найдено", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = onResetFilters) {
                                Text("Сбросить фильтры")
                            }
                        }
                    }
                }
            } else {
                items(state.catalogWines, key = { it.id }) { wine ->
                    WineListCard(wine, onClick = { onWineClick(wine.id) })
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    countries: List<String>,
    years: List<String>,
    selectedCountry: String,
    selectedYear: String,
    selectedPrice: String,
    selectedRating: Int,
    onCountry: (String) -> Unit,
    onYear: (String) -> Unit,
    onPrice: (String) -> Unit,
    onRating: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChipLine(countries.take(7), selectedCountry, onCountry)
        ChipLine(years.take(6), selectedYear, onYear)
        ChipLine(listOf("Все", "До 4000 ₽", "4000-7000 ₽", "От 7000 ₽"), selectedPrice, onPrice)
        ChipLine(listOf("Любой", "4+", "5"), if (selectedRating == 0) "Любой" else "$selectedRating+", { onRating(if (it == "Любой") 0 else it.first().digitToInt()) })
    }
}

@Composable
private fun ChipLine(values: List<String>, selected: String, onClick: (String) -> Unit) {
    androidx.compose.foundation.layout.Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        values.forEach { value ->
            FilterChip(
                selected = value == selected,
                onClick = { onClick(value) },
                label = { Text(value) }
            )
        }
    }
}
