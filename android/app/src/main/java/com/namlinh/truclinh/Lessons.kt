package com.namlinh.truclinh

import java.util.Locale

/**
 * One lesson tile. [first] is shown big (a letter or an emoji), [second] is the word
 * under it, and [say] is what the app reads aloud when the tile is tapped.
 */
data class LessonItem(val first: String, val second: String, val say: String)

/** All lesson content for Tiếng Việt and English, grouped by topic name. */
object Lessons {

    // Bảng chữ cái: letter, picture (may be empty), word that starts with the letter.
    private val alphabet = listOf(
        Triple("a", "", "anh"), Triple("ă", "", "ăn"), Triple("â", "", "ấm"),
        Triple("b", "🐮", "bò"), Triple("c", "🐟", "cá"), Triple("d", "🥥", "dừa"),
        Triple("đ", "💡", "đèn"), Triple("e", "👶", "em bé"), Triple("ê", "🐸", "ếch"),
        Triple("g", "🐔", "gà"), Triple("h", "🌸", "hoa"), Triple("i", "", "in"),
        Triple("k", "🍦", "kem"), Triple("l", "🐷", "lợn"), Triple("m", "🐱", "mèo"),
        Triple("n", "🍄", "nấm"), Triple("o", "🐝", "ong"), Triple("ô", "🐌", "ốc"),
        Triple("ơ", "🌶️", "ớt"), Triple("p", "🔋", "pin"), Triple("q", "🍎", "quả"),
        Triple("r", "🐢", "rùa"), Triple("s", "📚", "sách"), Triple("t", "🦐", "tôm"),
        Triple("u", "🥤", "uống"), Triple("ư", "", "ướt"), Triple("v", "🦆", "vịt"),
        Triple("x", "🚗", "xe"), Triple("y", "❤️", "yêu")
    )

    val vietnamese: Map<String, List<LessonItem>> = linkedMapOf(
        "Bảng chữ cái" to alphabet.map { (letter, emoji, word) ->
            LessonItem(
                first = "${letter.uppercase(Locale.forLanguageTag("vi-VN"))} $letter",
                second = if (emoji.isEmpty()) word else "$emoji $word",
                say = "$letter, $word"
            )
        },
        "Con vật" to listOf(
            LessonItem("🐱", "mèo", "mèo"), LessonItem("🐶", "chó", "chó"), LessonItem("🐟", "cá", "cá"),
            LessonItem("🐔", "gà", "gà"), LessonItem("🐮", "bò", "bò"), LessonItem("🦆", "vịt", "vịt")
        ),
        "Hoa quả" to listOf(
            LessonItem("🍎", "táo", "táo"), LessonItem("🍌", "chuối", "chuối"), LessonItem("🍊", "cam", "cam"),
            LessonItem("🍇", "nho", "nho"), LessonItem("🍉", "dưa hấu", "dưa hấu"), LessonItem("🍓", "dâu", "dâu")
        ),
        "Màu sắc" to listOf(
            LessonItem("🔴", "đỏ", "đỏ"), LessonItem("🟡", "vàng", "vàng"), LessonItem("🟢", "xanh lá", "xanh lá"),
            LessonItem("🔵", "xanh dương", "xanh dương"), LessonItem("🟠", "cam", "cam"), LessonItem("🟣", "tím", "tím")
        ),
        "Gia đình" to listOf(
            LessonItem("👨", "bố", "bố"), LessonItem("👩", "mẹ", "mẹ"), LessonItem("👦", "anh", "anh"),
            LessonItem("👧", "chị", "chị"), LessonItem("👴", "ông", "ông"), LessonItem("👵", "bà", "bà")
        ),
        "Đồ vật" to listOf(
            LessonItem("🏠", "nhà", "nhà"), LessonItem("🛏️", "giường", "giường"), LessonItem("⚽", "bóng", "bóng"),
            LessonItem("🪁", "diều", "diều"), LessonItem("🍚", "cơm", "cơm"), LessonItem("🥛", "sữa", "sữa")
        )
    )

    val english: Map<String, List<LessonItem>> = linkedMapOf(
        "Animals" to listOf(
            LessonItem("🐱", "Cat", "Cat"), LessonItem("🐶", "Dog", "Dog"), LessonItem("🐟", "Fish", "Fish"),
            LessonItem("🐦", "Bird", "Bird"), LessonItem("🐮", "Cow", "Cow"), LessonItem("🦆", "Duck", "Duck")
        ),
        "Fruits" to listOf(
            LessonItem("🍎", "Apple", "Apple"), LessonItem("🍌", "Banana", "Banana"), LessonItem("🍊", "Orange", "Orange"),
            LessonItem("🍇", "Grapes", "Grapes"), LessonItem("🍉", "Watermelon", "Watermelon"), LessonItem("🍓", "Strawberry", "Strawberry")
        ),
        "Colors" to listOf(
            LessonItem("🔴", "Red", "Red"), LessonItem("🟡", "Yellow", "Yellow"), LessonItem("🟢", "Green", "Green"),
            LessonItem("🔵", "Blue", "Blue"), LessonItem("🟠", "Orange", "Orange"), LessonItem("🟣", "Purple", "Purple")
        ),
        "Family" to listOf(
            LessonItem("👩", "Mom", "Mom"), LessonItem("👨", "Dad", "Dad"), LessonItem("👦", "Brother", "Brother"),
            LessonItem("👧", "Sister", "Sister"), LessonItem("👵", "Grandma", "Grandma"), LessonItem("👴", "Grandpa", "Grandpa")
        ),
        "Daily Things" to listOf(
            LessonItem("📚", "Book", "Book"), LessonItem("⚽", "Ball", "Ball"), LessonItem("🛏️", "Bed", "Bed"),
            LessonItem("🏠", "House", "House"), LessonItem("🥛", "Milk", "Milk"), LessonItem("🍚", "Rice", "Rice")
        )
    )
}
