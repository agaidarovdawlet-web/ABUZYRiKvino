package com.example.abuzyrikvino.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.abuzyrikvino.model.Wine
import com.example.abuzyrikvino.model.WineReview
import com.example.abuzyrikvino.ui.components.RatingStars
import com.example.abuzyrikvino.ui.components.WineImage

@Composable
fun WineDetailScreen(
    wine: Wine?,
    isFavorite: Boolean,
    reviews: List<WineReview>,
    contentPadding: PaddingValues,
    onFavorite: () -> Unit,
    onAddReview: () -> Unit
) {
    if (wine == null) {
        Box(Modifier.fillMaxSize().padding(contentPadding), contentAlignment = Alignment.Center) {
            Text("Вино не найдено")
        }
        return
    }
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Описание", "История", "Отзывы", "Еда")

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
    ) {
        Box(Modifier.fillMaxWidth().height(320.dp)) {
            WineImage(wine.imageUrl, wine.name, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000)))))
            Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                Text(wine.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text("${wine.producer} · ${wine.country}, ${wine.region}", color = Color.White.copy(alpha = 0.88f))
                RatingStars(wine.rating, Modifier.padding(top = 8.dp), "${wine.reviewCount} отзывов")
            }
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            InfoGrid(wine)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onAddReview, modifier = Modifier.weight(1f)) { Text("Добавить отзыв") }
                FilledTonalButton(onClick = onFavorite) {
                    Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null)
                    Spacer(Modifier.padding(3.dp))
                    Text(if (isFavorite) "В избранном" else "В избранное")
                }
                FilledTonalButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Попробуйте ${wine.name}: ${wine.taste.take(120)}")
                    }
                    context.startActivity(Intent.createChooser(send, "Поделиться вином"))
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                }
            }

            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
                }
            }
            when (tab) {
                0 -> Text(wine.taste, style = MaterialTheme.typography.bodyLarge)
                1 -> Text(wine.history, style = MaterialTheme.typography.bodyLarge)
                2 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { reviews.forEach { ReviewCard(it) } }
                else -> Text(wine.pairing, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun InfoGrid(wine: Wine) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            InfoPill("Год", wine.year.toString(), Modifier.weight(1f))
            InfoPill("Сорт", wine.grape, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            InfoPill("Регион", wine.region, Modifier.weight(1f))
            InfoPill("Цена", wine.price ?: "По запросу", Modifier.weight(1f))
        }
    }
}

@Composable
private fun InfoPill(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ReviewCard(review: WineReview) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(review.user, fontWeight = FontWeight.SemiBold)
                    Text(review.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RatingStars(review.rating.toFloat())
            }
            Text(review.text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
