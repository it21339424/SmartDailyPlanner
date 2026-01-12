package com.example.smartdailyplanner.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.ContextCompat
import com.example.smartdailyplanner.R

class ThemeManager(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "theme_prefs"
        private const val KEY_THEME_COLOR = "theme_color"

        @Volatile
        private var instance: ThemeManager? = null

        fun getInstance(context: Context): ThemeManager {
            return instance ?: synchronized(this) {
                instance ?: ThemeManager(context.applicationContext).also { instance = it }
            }
        }
    }


    enum class Theme(val value: String, val displayName: String, val colorResId: Int) {
        DEFAULT("default", "Default Light", R.color.theme_default),
        BLUE("blue", "Ocean Blue", R.color.theme_blue),
        GREEN("green", "Forest Green", R.color.theme_green),
        PURPLE("purple", "Royal Purple", R.color.theme_purple),
        ORANGE("orange", "Sunset Orange", R.color.theme_orange),
        PINK("pink", "Rose Pink", R.color.theme_pink),
        TEAL("teal", "Mint Teal", R.color.theme_teal),
        DARK("dark", "Dark Gray", R.color.theme_dark);

        companion object {
            fun fromValue(value: String): Theme {
                return values().find { it.value == value } ?: DEFAULT
            }
        }
    }


    fun saveTheme(theme: Theme) {
        sharedPreferences.edit()
            .putString(KEY_THEME_COLOR, theme.value)
            .apply()
    }


    fun getCurrentTheme(): Theme {
        val value = sharedPreferences.getString(KEY_THEME_COLOR, "default") ?: "default"
        return Theme.fromValue(value)
    }


    fun getThemeColorRes(): Int {
        return getCurrentTheme().colorResId
    }


    fun getThemeColor(context: Context): Int {
        return ContextCompat.getColor(context, getThemeColorRes())
    }
}