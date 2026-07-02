package com.example.abuzyrikvino.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.abuzyrikvino.ui.components.RatingStars

@Composable
fun AddReviewScreen(
    wineName: String,
    contentPadding: PaddingValues,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    val valid = rating > 0 && text.trim().length >= 10

    Column(
        Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Отзыв о $wineName", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Ваша оценка", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        RatingStars(rating.toFloat(), onRatingSelected = { rating = it })
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 5,
            label = { Text("Текст отзыва") },
            supportingText = { Text("Минимум 10 символов") },
            isError = text.isNotBlank() && text.trim().length < 10
        )
        Button(onClick = { onSubmit(rating, text) }, enabled = valid, modifier = Modifier.fillMaxWidth()) {
            Text("Отправить")
        }
    }
}
