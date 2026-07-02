package com.example.abuzyrikvino.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.abuzyrikvino.data.SampleWineData
import com.example.abuzyrikvino.data.WineRepository
import com.example.abuzyrikvino.model.UserReviewDraft
import com.example.abuzyrikvino.model.Wine
import com.example.abuzyrikvino.model.WineCategory
import com.example.abuzyrikvino.model.WineReview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WineUiState(
    val wines: List<Wine> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val searchQuery: String = "",
    val selectedCategory: WineCategory? = null,
    val countryFilter: String = "Все",
    val yearFilter: String = "Все",
    val priceFilter: String = "Все",
    val ratingFilter: Int = 0,
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = true,
    val recentIds: List<Int> = emptyList(),
    val userReviews: List<UserReviewDraft> = emptyList(),
    val snackbarMessage: String? = null
) {
    val catalogWines: List<Wine>
        get() = wines.filter { wine ->
            val matchesQuery = searchQuery.isBlank() ||
                wine.name.contains(searchQuery, true) ||
                wine.country.contains(searchQuery, true) ||
                wine.grape.contains(searchQuery, true)
            val matchesCategory = selectedCategory == null || wine.category == selectedCategory
            val matchesCountry = countryFilter == "Все" || wine.country == countryFilter
            val matchesYear = yearFilter == "Все" || wine.year.toString() == yearFilter
            val matchesPrice = when (priceFilter) {
                "До 4000 ₽" -> wine.priceValue <= 4000
                "4000-7000 ₽" -> wine.priceValue in 4001..7000
                "От 7000 ₽" -> wine.priceValue >= 7000
                else -> true
            }
            val matchesRating = ratingFilter == 0 || wine.rating >= ratingFilter
            matchesQuery && matchesCategory && matchesCountry && matchesYear && matchesPrice && matchesRating
        }

    val favoriteWines: List<Wine>
        get() = wines.filter { it.id in favoriteIds }

    val recentWines: List<Wine>
        get() = recentIds.mapNotNull { id -> wines.firstOrNull { it.id == id } }

    val ratedCount: Int
        get() = userReviews.size

    val averageUserRating: Float
        get() = if (userReviews.isEmpty()) 0f else userReviews.map { it.rating }.average().toFloat()
}

private val Wine.priceValue: Int
    get() = price?.filter { it.isDigit() }?.toIntOrNull() ?: 0

class WineViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WineRepository(application.applicationContext)
    private val localState = MutableStateFlow(WineUiState())

    val uiState: StateFlow<WineUiState> = combine(
        localState,
        repository.favoriteIds,
        repository.recentIds,
        repository.userReviews
    ) { state, favorites, recent, reviews ->
        state.copy(favoriteIds = favorites, recentIds = recent, userReviews = reviews)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WineUiState())

    init {
        viewModelScope.launch {
            delay(650)
            localState.update { it.copy(wines = SampleWineData.wines(), isLoading = false) }
        }
    }

    fun updateSearch(query: String) = localState.update { it.copy(searchQuery = query) }
    fun selectCategory(category: WineCategory?) = localState.update { it.copy(selectedCategory = category) }
    fun updateCountry(country: String) = localState.update { it.copy(countryFilter = country) }
    fun updateYear(year: String) = localState.update { it.copy(yearFilter = year) }
    fun updatePrice(price: String) = localState.update { it.copy(priceFilter = price) }
    fun updateRating(rating: Int) = localState.update { it.copy(ratingFilter = rating) }
    fun resetFilters() = localState.update {
        it.copy(
            searchQuery = "",
            selectedCategory = null,
            countryFilter = "Все",
            yearFilter = "Все",
            priceFilter = "Все",
            ratingFilter = 0
        )
    }

    fun refresh() {
        viewModelScope.launch {
            localState.update { it.copy(isRefreshing = true) }
            delay(900)
            localState.update { it.copy(isRefreshing = false) }
        }
    }

    fun openWine(wineId: Int) {
        viewModelScope.launch {
            val recent = (listOf(wineId) + uiState.value.recentIds.filterNot { it == wineId }).take(8)
            repository.setRecent(recent)
        }
    }

    fun toggleFavorite(wineId: Int) {
        viewModelScope.launch {
            val isFavorite = wineId in uiState.value.favoriteIds
            repository.setFavorite(wineId, !isFavorite)
            localState.update {
                it.copy(snackbarMessage = if (isFavorite) "Удалено из избранного" else "Добавлено в избранное")
            }
        }
    }

    fun removeFavorite(wineId: Int) {
        viewModelScope.launch {
            repository.setFavorite(wineId, false)
            localState.update { it.copy(snackbarMessage = "Удалено из избранного") }
        }
    }

    fun addReview(wineId: Int, rating: Int, text: String) {
        val cleanText = text.trim()
        if (rating !in 1..5 || cleanText.length < 10) {
            localState.update { it.copy(snackbarMessage = "Поставьте оценку и напишите минимум 10 символов") }
            return
        }
        viewModelScope.launch {
            repository.addReview(UserReviewDraft(wineId, rating, cleanText))
            localState.update { it.copy(snackbarMessage = "Отзыв отправлен") }
        }
    }

    fun reviewsFor(wine: Wine): List<WineReview> {
        val generated = uiState.value.userReviews.filter { it.wineId == wine.id }.mapIndexed { index, review ->
            WineReview(1000 + index, "Вы", "Сегодня", review.rating, review.text)
        }
        return generated + wine.reviews
    }

    fun clearSnackbar() = localState.update { it.copy(snackbarMessage = null) }
}
