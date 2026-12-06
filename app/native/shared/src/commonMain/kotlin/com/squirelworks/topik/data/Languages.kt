package com.squirelworks.topik.data

/**
 * Gloss languages. krdict ships eleven translation languages plus Korean definitions.
 * The other languages from the HSK / JLPT set have no krdict gloss file, so the app
 * shows English for them.
 */
data class GlossLanguage(
    val code: String,
    val folder: String?,
    val name: String,
    val nativeName: String,
    val rtl: Boolean,
) {
    val usesEnglishGlosses: Boolean get() = folder == null
}

object GlossLanguages {
    val all: List<GlossLanguage> = listOf(
        language("en", "english", "English", "English", false),
        language("ar", "arabic", "Arabic", "العربية", true),
        language("zh-Hans", "chinese", "Chinese (Simplified)", "中文", false),
        language("zh-Hant", null, "Chinese (Traditional)", "繁體中文", false),
        language("fr", "french", "French", "Français", false),
        language("de", null, "German", "Deutsch", false),
        language("el", null, "Greek", "Ελληνικά", false),
        language("hi", null, "Hindi", "हिन्दी", false),
        language("id", "indonesian", "Indonesian", "Bahasa Indonesia", false),
        language("ja", "japanese", "Japanese", "日本語", false),
        language("kk", null, "Kazakh", "Қазақша", false),
        language("ko", "korean", "Korean", "한국어", false),
        language("la", null, "Latin", "Latina", false),
        language("mn", "mongolian", "Mongolian", "Монгол", false),
        language("ru", "russian", "Russian", "Русский", false),
        language("es", "spanish", "Spanish", "Español", false),
        language("th", "thai", "Thai", "ไทย", false),
        language("vi", "vietnamese", "Vietnamese", "Tiếng Việt", false),
    )

    val english: GlossLanguage = all.first { it.code == "en" }

    fun byCode(code: String): GlossLanguage = all.firstOrNull { it.code == code } ?: english

    private fun language(
        code: String,
        folder: String?,
        name: String,
        nativeName: String,
        rtl: Boolean,
    ) = GlossLanguage(code, folder, name, nativeName, rtl)
}
