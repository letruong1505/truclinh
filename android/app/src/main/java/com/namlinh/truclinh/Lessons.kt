package com.namlinh.truclinh

import java.util.Locale

/**
 * One lesson tile. [first] is shown big (a letter or an emoji), [second] is the word
 * under it, and [say] is what the app reads aloud when the tile is tapped.
 */
data class LessonItem(val first: String, val second: String, val say: String)

/**
 * All lesson content for Tiếng Việt and English, grouped by topic name.
 * Every topic has 9 items so it fills a 3x3 grid. The alphabet has more and is paged.
 */
object Lessons {

    /** A picture with its word, read aloud as the word. */
    private fun pic(emoji: String, word: String) = LessonItem(emoji, word, word)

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
            pic("🐱", "mèo"), pic("🐶", "chó"), pic("🐟", "cá"),
            pic("🐔", "gà"), pic("🐮", "bò"), pic("🦆", "vịt"),
            pic("🐷", "heo"), pic("🐘", "voi"), pic("🐵", "khỉ")
        ),
        "Hoa quả" to listOf(
            pic("🍎", "táo"), pic("🍌", "chuối"), pic("🍊", "cam"),
            pic("🍇", "nho"), pic("🍉", "dưa hấu"), pic("🍓", "dâu"),
            pic("🥭", "xoài"), pic("🍍", "dứa"), pic("🍐", "lê")
        ),
        "Màu sắc" to listOf(
            pic("🔴", "đỏ"), pic("🟡", "vàng"), pic("🟢", "xanh lá"),
            pic("🔵", "xanh dương"), pic("🟠", "cam"), pic("🟣", "tím"),
            pic("⚪", "trắng"), pic("⚫", "đen"), pic("💗", "hồng")
        ),
        "Gia đình" to listOf(
            pic("👨", "bố"), pic("👩", "mẹ"), pic("👦", "anh"),
            pic("👧", "chị"), pic("🧒", "em"), pic("👴", "ông"),
            pic("👵", "bà"), pic("👶", "bé"), pic("🧔", "chú")
        ),
        "Đồ vật" to listOf(
            pic("🏠", "nhà"), pic("🛏️", "giường"), pic("⚽", "bóng"),
            pic("🪁", "diều"), pic("💡", "đèn"), pic("📚", "sách"),
            pic("🚗", "xe"), pic("🥛", "sữa"), pic("🍚", "cơm")
        ),
        "Cơ thể" to listOf(
            pic("👀", "mắt"), pic("👃", "mũi"), pic("👄", "miệng"),
            pic("👂", "tai"), pic("✋", "tay"), pic("🦶", "chân"),
            pic("🧠", "đầu"), pic("💇", "tóc"), pic("🦷", "răng")
        ),
        "Phương tiện" to listOf(
            pic("🚗", "ô tô"), pic("🛵", "xe máy"), pic("🚲", "xe đạp"),
            pic("🚆", "tàu"), pic("✈️", "máy bay"), pic("⛵", "thuyền"),
            pic("🚌", "xe buýt"), pic("🚚", "xe tải"), pic("🚒", "xe cứu hỏa")
        ),
        "Đồ ăn" to listOf(
            pic("🥖", "bánh mì"), pic("🥚", "trứng"), pic("🍦", "kem"),
            pic("🍬", "kẹo"), pic("🍰", "bánh"), pic("🍪", "bánh quy"),
            pic("🥣", "cháo"), pic("🍜", "phở"), pic("🍖", "thịt")
        )
    )

    val english: Map<String, List<LessonItem>> = linkedMapOf(
        "Animals" to listOf(
            pic("🐱", "Cat"), pic("🐶", "Dog"), pic("🐟", "Fish"),
            pic("🐦", "Bird"), pic("🐮", "Cow"), pic("🦆", "Duck"),
            pic("🐷", "Pig"), pic("🐴", "Horse"), pic("🐘", "Elephant")
        ),
        "Fruits" to listOf(
            pic("🍎", "Apple"), pic("🍌", "Banana"), pic("🍊", "Orange"),
            pic("🍇", "Grapes"), pic("🍉", "Watermelon"), pic("🍓", "Strawberry"),
            pic("🥭", "Mango"), pic("🍍", "Pineapple"), pic("🍐", "Pear")
        ),
        "Colors" to listOf(
            pic("🔴", "Red"), pic("🟡", "Yellow"), pic("🟢", "Green"),
            pic("🔵", "Blue"), pic("🟠", "Orange"), pic("🟣", "Purple"),
            pic("⚪", "White"), pic("⚫", "Black"), pic("💗", "Pink")
        ),
        "Family" to listOf(
            pic("👩", "Mom"), pic("👨", "Dad"), pic("👦", "Brother"),
            pic("👧", "Sister"), pic("👵", "Grandma"), pic("👴", "Grandpa"),
            pic("👶", "Baby"), pic("🧒", "Child"), pic("🧔", "Uncle")
        ),
        "Daily Things" to listOf(
            pic("📚", "Book"), pic("⚽", "Ball"), pic("🛏️", "Bed"),
            pic("🏠", "House"), pic("🥛", "Milk"), pic("🍚", "Rice"),
            pic("🚗", "Car"), pic("✏️", "Pen"), pic("👒", "Hat")
        ),
        "Body" to listOf(
            pic("👀", "Eye"), pic("👃", "Nose"), pic("👄", "Mouth"),
            pic("👂", "Ear"), pic("✋", "Hand"), pic("🦶", "Foot"),
            pic("🧠", "Head"), pic("💇", "Hair"), pic("🦷", "Tooth")
        ),
        "Transport" to listOf(
            pic("🚗", "Car"), pic("🚌", "Bus"), pic("🚲", "Bike"),
            pic("🚆", "Train"), pic("✈️", "Plane"), pic("⛵", "Boat"),
            pic("🚚", "Truck"), pic("🛵", "Motorbike"), pic("🚒", "Fire truck")
        ),
        "Food" to listOf(
            pic("🥖", "Bread"), pic("🥚", "Egg"), pic("🍰", "Cake"),
            pic("🍬", "Candy"), pic("🍪", "Cookie"), pic("🍦", "Ice cream"),
            pic("🍲", "Soup"), pic("🍜", "Noodles"), pic("🍖", "Meat")
        ),
        "Sports" to listOf(
            pic("⚽", "Football"), pic("🏀", "Basketball"), pic("🎾", "Tennis"),
            pic("🏐", "Volleyball"), pic("🏊", "Swimming"), pic("🏃", "Running"),
            pic("🪁", "Kite"), pic("🛹", "Skateboard"), pic("🚲", "Bicycle")
        ),
        "School" to listOf(
            pic("✏️", "Pencil"), pic("📚", "Book"), pic("🎒", "Bag"),
            pic("📏", "Ruler"), pic("🖍️", "Crayon"), pic("🪑", "Chair"),
            pic("📝", "Paper"), pic("✂️", "Scissors"), pic("🖥️", "Computer")
        ),
        "Weather" to listOf(
            pic("☀️", "Sun"), pic("🌧️", "Rain"), pic("☁️", "Cloud"),
            pic("🌬️", "Wind"), pic("❄️", "Snow"), pic("⭐", "Star"),
            pic("🌙", "Moon"), pic("🌈", "Rainbow"), pic("🌳", "Tree")
        ),
        "Clothes" to listOf(
            pic("👕", "Shirt"), pic("👖", "Pants"), pic("👗", "Dress"),
            pic("👟", "Shoes"), pic("🧦", "Socks"), pic("🧢", "Cap"),
            pic("🧥", "Jacket"), pic("👓", "Glasses"), pic("🧤", "Gloves")
        ),
        "Vegetables" to listOf(
            pic("🥕", "Carrot"), pic("🍅", "Tomato"), pic("🥔", "Potato"),
            pic("🌽", "Corn"), pic("🥒", "Cucumber"), pic("🧅", "Onion"),
            pic("🥦", "Broccoli"), pic("🌶️", "Pepper"), pic("🍆", "Eggplant")
        )
    )
}
