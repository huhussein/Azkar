package com.hussein.adhkar.data

data class DhikrItem(
    val id: Int,
    val category: String,
    val title: String,
    val text: String,
    val count: String?,
    val note: String?,
    val source: String
) {
    val hasCounter: Boolean
        get() = count != null

    val targetCount: Int?
        get() = parseTargetCount(count)
}

data class CategorySummary(
    val name: String,
    val subtitle: String,
    val totalItems: Int,
    val countableItems: Int,
    val completedItems: Int,
    val badgeLabel: String
) {
    val isAllCompleted: Boolean
        get() = countableItems > 0 && completedItems >= countableItems
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "حسب النظام"),
    LIGHT("light", "الوضع النهاري"),
    DARK("dark", "الوضع الليلي");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.find { it.key == key } ?: SYSTEM
    }
}

enum class FontScaleOption(val key: String, val label: String, val scale: Float) {
    SMALL("small", "صغير", 0.88f),
    MEDIUM("medium", "متوسط", 1.0f),
    LARGE("large", "كبير", 1.18f),
    EXTRA_LARGE("xlarge", "كبير جداً", 1.36f);

    companion object {
        fun fromKey(key: String?): FontScaleOption =
            entries.find { it.key == key } ?: MEDIUM
    }
}

fun toArabicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

fun parseTargetCount(countText: String?): Int? {
    if (countText == null) return null
    val trimmed = countText.trim()

    // الأذكار المفتوحة غير المقيدة بعدد معين
    if (trimmed.startsWith("في أي وقت")) {
        return null
    }

    // الأذكار ذات الأعداد المحددة بناءً على صيغ الملف حرفياً
    return when {
        trimmed.startsWith("٣٣ + ٣٣") -> 100
        trimmed.startsWith("١٠٠ مرة") -> 100
        trimmed.startsWith("٧٠ مرة") -> 70
        trimmed.startsWith("١٠ مرات") -> 10
        trimmed.startsWith("٧ مرات") || trimmed.startsWith("سبع مرات") -> 7
        trimmed.startsWith("٤ مرات") -> 4
        trimmed.startsWith("٣ مرات") -> 3
        else -> 1
    }
}

fun categorySubtitle(categoryName: String): String {
    return when (categoryName) {
        "أذكار الصباح" -> "من الفجر إلى الضحى"
        "أذكار المساء" -> "من العصر إلى المغرب"
        "بعد الصلاة" -> "أذكار ما بعد السلام"
        "تسابيح عظيمة" -> "أفضل ما يقال من الذكر"
        "قبل النوم" -> "أذكار النوم"
        "الاستيقاظ" -> "أول ما تقوله لما تصحى"
        "أذكار الصلاة" -> "ما يقال داخل الصلاة"
        "أذكار المسجد" -> "الذهاب والدخول والخروج"
        "أذكار الوضوء" -> "قبل الوضوء وبعده"
        "أذكار الأذان" -> "إجابة المؤذن وبعدها"
        "إرشادات الرقية" -> "إزاي تستخدم قسم الرقية"
        "الرقية الشرعية" -> "آيات وأدعية الرقية"
        "جوامع الدعاء" -> "أدعية جامعة"
        "أدعية نبوية" -> "لكل حال دعاء"
        "الأدعية القرآنية" -> "دعوات من كتاب الله"
        "أدعية الأنبياء" -> "دعوات الأنبياء في القرآن"
        "الأذكار المطلقة" -> "ذكر غير مقيد بوقت ولا عدد"
        else -> ""
    }
}

fun categoryBadgeText(categoryName: String, totalCount: Int): String {
    val arNum = toArabicDigits(totalCount)
    return when (categoryName) {
        "إرشادات الرقية" -> "إرشادات"
        "جوامع الدعاء", "أدعية نبوية", "الأدعية القرآنية", "أدعية الأنبياء" -> "$arNum دعاء"
        else -> "$arNum ذكر"
    }
}
