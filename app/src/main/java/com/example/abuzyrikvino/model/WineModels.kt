package com.example.abuzyrikvino.model

data class Wine(
    val id: Int,
    val name: String,
    val producer: String,
    val country: String,
    val region: String,
    val year: Int,
    val grape: String,
    val category: WineCategory,
    val price: String?,
    val rating: Float,
    val reviewCount: Int,
    val imageUrl: String,
    val taste: String,
    val history: String,
    val pairing: String,
    val reviews: List<WineReview>
)

data class WineReview(
    val id: Int,
    val user: String,
    val date: String,
    val rating: Int,
    val text: String
)

enum class WineCategory(val title: String) {
    Red("Красное"),
    White("Белое"),
    Rose("Розовое"),
    Sparkling("Игристое"),
    Dessert("Десертное")
}

data class UserReviewDraft(
    val wineId: Int,
    val rating: Int,
    val text: String
) {
    companion object
}
