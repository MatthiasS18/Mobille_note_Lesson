package com.g58810.project_1.model

import com.example.project_1.R

/**
 * Represents languages with their ISO abbreviations and associated flag icons.
 */
enum class Language(val abbreviation: String, val flagsCountry: Int) {
    ENGLISH("en", R.drawable.united_kingdom_flag_icon),
    FRENCH("fr", R.drawable.france_flag_icon),
    DUTCH("nl", R.drawable.netherlands_flag_icon),
    ARABIC("ar", R.drawable.iraq_flag_icon),
    RUSSIAN("ru", R.drawable.russia_flag_icon),
    ARAMAIC("arc", R.drawable.assyrian_flag_icon),
    HEBREW("iw", R.drawable.israel_flag_icon),
    KURDISH("ku", R.drawable.kurdish_flag_icon),
    JAPANESE("ja", R.drawable.japan_flag_icon),
    LINGALA("ln", R.drawable.democratic_republic_of_the_congo_flag_icon),
    KOREAN("ko", R.drawable.south_korea_flag_icon),
    TURKISH("tr", R.drawable.turkey_flag_icon),
    GREEK("el", R.drawable.greece_flag_icon),
    ARMENIAN("hy", R.drawable.armenia_flag_icon),
    ITALIAN("it", R.drawable.italy_flag_icon);
}

/**
 * Returns the [Language] corresponding to the given abbreviation.
 */
fun getLanguage(abbreviation: String): Language {
    return when (abbreviation) {
        Language.ENGLISH.abbreviation -> Language.ENGLISH
        Language.FRENCH.abbreviation -> Language.FRENCH
        Language.DUTCH.abbreviation -> Language.DUTCH
        Language.ARABIC.abbreviation -> Language.ARABIC
        Language.RUSSIAN.abbreviation -> Language.RUSSIAN
        Language.ARAMAIC.abbreviation -> Language.ARAMAIC
        Language.HEBREW.abbreviation -> Language.HEBREW
        Language.KURDISH.abbreviation -> Language.KURDISH
        Language.JAPANESE.abbreviation -> Language.JAPANESE
        Language.LINGALA.abbreviation -> Language.LINGALA
        Language.KOREAN.abbreviation -> Language.KOREAN
        Language.TURKISH.abbreviation -> Language.TURKISH
        Language.GREEK.abbreviation -> Language.GREEK
        Language.ARMENIAN.abbreviation -> Language.ARMENIAN
        Language.ITALIAN.abbreviation -> Language.ITALIAN
        else -> throw IllegalArgumentException("Unknown abbreviation: $abbreviation")
    }
}








