package com.example.abuzyrikvino.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.abuzyrikvino.model.UserReviewDraft
import com.example.abuzyrikvino.model.WineReview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.wineDataStore by preferencesDataStore("wine_guide")

class WineRepository(private val context: Context) {
    private val favoritesKey = stringSetPreferencesKey("favorites")
    private val recentKey = stringSetPreferencesKey("recent_wines")
    private val reviewsKey = stringSetPreferencesKey("user_reviews")

    private val safeData = context.wineDataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val favoriteIds: Flow<Set<Int>> = safeData.map { prefs ->
        prefs[favoritesKey].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }

    val recentIds: Flow<List<Int>> = safeData.map { prefs ->
        prefs[recentKey].orEmpty()
            .mapNotNull { value ->
                val parts = value.split(":", limit = 2)
                val order = parts.getOrNull(0)?.toIntOrNull()
                val id = parts.getOrNull(1)?.toIntOrNull()
                if (order != null && id != null) order to id else null
            }
            .sortedBy { it.first }
            .map { it.second }
    }

    val userReviews: Flow<List<UserReviewDraft>> = safeData.map { prefs ->
        prefs[reviewsKey].orEmpty().mapNotNull { UserReviewDraft.decode(it) }
    }

    suspend fun setFavorite(wineId: Int, favorite: Boolean) {
        context.wineDataStore.edit { prefs ->
            val current = prefs[favoritesKey].orEmpty().toMutableSet()
            if (favorite) current.add(wineId.toString()) else current.remove(wineId.toString())
            prefs[favoritesKey] = current
        }
    }

    suspend fun setRecent(ids: List<Int>) {
        context.wineDataStore.edit { prefs ->
            prefs[recentKey] = ids.distinct().take(8).mapIndexed { index, id -> "$index:$id" }.toSet()
        }
    }

    suspend fun addReview(review: UserReviewDraft) {
        context.wineDataStore.edit { prefs ->
            prefs[reviewsKey] = prefs[reviewsKey].orEmpty() + review.encode()
        }
    }
}

private fun UserReviewDraft.encode(): String =
    listOf(wineId.toString(), rating.toString(), text.replace("|", " ")).joinToString("|")

private fun UserReviewDraft.Companion.decode(value: String): UserReviewDraft? {
    val parts = value.split("|", limit = 3)
    return UserReviewDraft(
        wineId = parts.getOrNull(0)?.toIntOrNull() ?: return null,
        rating = parts.getOrNull(1)?.toIntOrNull() ?: return null,
        text = parts.getOrNull(2)?.takeIf { it.length >= 10 } ?: return null
    )
}

object SampleWineData {
    private const val IMAGE = "https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?auto=format&fit=crop&w=900&q=80"

    fun wines(): List<com.example.abuzyrikvino.model.Wine> {
        val names = listOf(
            "Chateau Margaux" to Triple("Франция", "Бордо", "Каберне Совиньон"),
            "Barolo" to Triple("Италия", "Пьемонт", "Неббиоло"),
            "Sauvignon Blanc" to Triple("Новая Зеландия", "Мальборо", "Совиньон Блан"),
            "Prosecco Valdobbiadene" to Triple("Италия", "Венето", "Глера"),
            "Rose Provence" to Triple("Франция", "Прованс", "Гренаш"),
            "Rioja Reserva" to Triple("Испания", "Риоха", "Темпранильо"),
            "Saperavi Qvevri" to Triple("Грузия", "Кахетия", "Саперави"),
            "Malbec Mendoza" to Triple("Аргентина", "Мендоса", "Мальбек"),
            "Riesling Spatlese" to Triple("Германия", "Мозель", "Рислинг"),
            "Chianti Classico" to Triple("Италия", "Тоскана", "Санджовезе"),
            "Cava Brut Nature" to Triple("Испания", "Каталония", "Макабео"),
            "Gewurztraminer" to Triple("Франция", "Эльзас", "Гевюрцтраминер"),
            "Tokaji Aszu" to Triple("Венгрия", "Токай", "Фурминт"),
            "Pinot Noir Central Otago" to Triple("Новая Зеландия", "Центральный Отаго", "Пино Нуар"),
            "Porto Tawny" to Triple("Португалия", "Дору", "Турига Насьонал"),
            "Albarino Rias Baixas" to Triple("Испания", "Риас Байшас", "Альбариньо"),
            "Carmenere Colchagua" to Triple("Чили", "Кольчагуа", "Карменер"),
            "Moscato d'Asti" to Triple("Италия", "Пьемонт", "Москато")
        )
        return names.mapIndexed { index, item ->
            val category = when (index % 5) {
                0 -> com.example.abuzyrikvino.model.WineCategory.Red
                1 -> com.example.abuzyrikvino.model.WineCategory.Red
                2 -> com.example.abuzyrikvino.model.WineCategory.White
                3 -> com.example.abuzyrikvino.model.WineCategory.Sparkling
                else -> if (index == 12 || index == 14 || index == 17) com.example.abuzyrikvino.model.WineCategory.Dessert else com.example.abuzyrikvino.model.WineCategory.Rose
            }
            val (name, origin) = item
            com.example.abuzyrikvino.model.Wine(
                id = index + 1,
                name = name,
                producer = producerFor(name),
                country = origin.first,
                region = origin.second,
                year = 2014 + index % 10,
                grape = origin.third,
                category = category,
                price = "${2400 + index * 430} ₽",
                rating = 3.8f + (index % 7) * 0.18f,
                reviewCount = 42 + index * 13,
                imageUrl = IMAGE,
                taste = tasteFor(category, origin.third),
                history = historyFor(name, origin.first, origin.second),
                pairing = pairingFor(category),
                reviews = reviewsFor(index + 1)
            )
        }
    }

    private fun producerFor(name: String) = when {
        name.contains("Margaux") -> "Premier Grand Cru Classe"
        name.contains("Barolo") -> "Cantina del Piemonte"
        name.contains("Saperavi") -> "Kakheti Estate"
        name.contains("Tokaji") -> "Royal Tokaji"
        else -> "Дом ${name.substringBefore(' ')}"
    }

    private fun tasteFor(category: com.example.abuzyrikvino.model.WineCategory, grape: String) = when (category) {
        com.example.abuzyrikvino.model.WineCategory.Red -> "В аромате раскрываются темные ягоды, специи и легкая нота дуба. Вкус плотный, но собранный, с мягкими танинами и долгим фруктовым послевкусием. Сорт $grape добавляет структуру и спокойную пряность. После нескольких минут в бокале появляются нюансы кожи, табака и сушеной вишни."
        com.example.abuzyrikvino.model.WineCategory.White -> "Аромат свежий: цитрус, зеленое яблоко, белые цветы и минеральная прохлада. Вкус живой, с чистой кислотностью и аккуратной травянистой гранью. Сорт $grape делает профиль ярким и гастрономичным. Финал сухой, освежающий, с легкой солоноватой нотой."
        com.example.abuzyrikvino.model.WineCategory.Rose -> "Вино пахнет клубникой, красной смородиной и лепестками розы. Вкус легкий, сухой, с сочной ягодностью и нежной кремовой текстурой. Сорт $grape дает мягкую пряность и красивый цвет. Послевкусие чистое, с оттенком грейпфрута."
        com.example.abuzyrikvino.model.WineCategory.Sparkling -> "Мелкий перляж несет ароматы груши, белого персика и свежей выпечки. Вкус сухой, бодрый, с деликатной фруктовой сладостью на середине. Сорт $grape сохраняет легкость и прозрачность стиля. Финал звонкий, с цитрусовой свежестью."
        com.example.abuzyrikvino.model.WineCategory.Dessert -> "Аромат насыщенный: мед, курага, цедра апельсина и теплые специи. Сладость уравновешена кислотностью, поэтому вкус остается живым и не перегруженным. Сорт $grape добавляет глубину и янтарные оттенки. Послевкусие долгое, с нотами орехов и сухофруктов."
    }

    private fun historyFor(name: String, country: String, region: String) =
        "$name связано с регионом $region и отражает винодельческие традиции страны $country. Его стиль сформировался благодаря местному климату, почвам и долгой работе семейных хозяйств. Вино стало известным потому, что хорошо показывает характер сорта и выдержки. В разные годы его подавали на региональных праздниках и использовали как образец местной гастрономии. Интересный факт: лучшие бутылки этого стиля часто развиваются десятилетиями, меняя фруктовые тона на пряные и минеральные. Сегодня оно ценится за узнаваемость, стабильное качество и способность сочетаться с кухней своего региона."

    private fun pairingFor(category: com.example.abuzyrikvino.model.WineCategory) = when (category) {
        com.example.abuzyrikvino.model.WineCategory.Red -> "Стейк, утка, рагу из грибов, выдержанные сыры."
        com.example.abuzyrikvino.model.WineCategory.White -> "Морепродукты, козий сыр, салаты с цитрусом, белая рыба."
        com.example.abuzyrikvino.model.WineCategory.Rose -> "Тартар из тунца, овощи гриль, салат нисуаз, мягкие сыры."
        com.example.abuzyrikvino.model.WineCategory.Sparkling -> "Устрицы, брускетты, прошутто, жареный миндаль."
        com.example.abuzyrikvino.model.WineCategory.Dessert -> "Голубые сыры, паштет, яблочный тарт, ореховые десерты."
    }

    private fun reviewsFor(wineId: Int) = listOf(
        WineReview(wineId * 10 + 1, "Анна", "12.06.2026", 5, "Глубокий аромат и очень ровный баланс. Хорошо раскрылось после декантации."),
        WineReview(wineId * 10 + 2, "Михаил", "02.06.2026", 4, "Понравилась гастрономичность, особенно с сыром. Финал чуть короче ожиданий."),
        WineReview(wineId * 10 + 3, "Ирина", "18.05.2026", 4, "Элегантное вино на вечер, без лишней тяжести и с красивой ягодной нотой.")
    )
}
