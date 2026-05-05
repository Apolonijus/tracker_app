package com.rokas.basketballtracker.ui

enum class AppLanguage(val code: String) {
    English("en"),
    Lithuanian("lt");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code == code } ?: English
        }
    }
}

fun AppLanguage.pick(english: String, lithuanian: String): String {
    return if (this == AppLanguage.Lithuanian) lithuanian else english
}

fun localizeShotType(name: String, language: AppLanguage): String {
    return when (name) {
        "Layup" -> language.pick("Layup", "Metimas is po krepsio")
        "Mid-Range" -> language.pick("Mid-Range", "Vidutinis nuotolis")
        "Three" -> language.pick("Three", "Tritaskis")
        "Half-Court Shot" -> language.pick("Half-Court Shot", "Metimas nuo vidurio")
        "Free Throw" -> language.pick("Free Throw", "Baudos metimas")
        else -> name
    }
}

fun localizeZoneName(name: String, language: AppLanguage): String {
    return when (name) {
        "Paint" -> language.pick("Paint", "Baudos aikstele")
        "Left Baseline Mid" -> language.pick("Left Baseline Mid", "Kaire galine vidutinis")
        "Right Baseline Mid" -> language.pick("Right Baseline Mid", "Desine galine vidutinis")
        "Left Elbow" -> language.pick("Left Elbow", "Kairys alkune")
        "Right Elbow" -> language.pick("Right Elbow", "Desinys alkune")
        "Free Throw Area" -> language.pick("Free Throw Area", "Baudos zonos vidurys")
        "Left Corner 3" -> language.pick("Left Corner 3", "Kairys kampas 3")
        "Right Corner 3" -> language.pick("Right Corner 3", "Desinys kampas 3")
        "Left Wing 3" -> language.pick("Left Wing 3", "Kairys sonas 3")
        "Right Wing 3" -> language.pick("Right Wing 3", "Desinys sonas 3")
        "Top 3" -> language.pick("Top 3", "Virsaus 3")
        "Half-Court Shot" -> language.pick("Half-Court Shot", "Metimas nuo vidurio")
        "Exact Spot" -> language.pick("Exact Spot", "Tikslus taskas")
        "Unknown" -> language.pick("Unknown", "Nezinoma")
        else -> name
    }
}
