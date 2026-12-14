package com.example.i18n

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    fun toggle(): AppLanguage = if (this == AR) EN else AR

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: AR
    }
}
