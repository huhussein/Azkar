package com.hussein.adhkar.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("adhkar_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _fontScale = MutableStateFlow(
        FontScaleOption.fromKey(prefs.getString(KEY_FONT_SCALE, FontScaleOption.MEDIUM.key))
    )
    val fontScale: StateFlow<FontScaleOption> = _fontScale.asStateFlow()

    private val _countsMap = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val countsMap: StateFlow<Map<Int, Int>> = _countsMap.asStateFlow()

    init {
        checkAndResetIfNewDay()
        _countsMap.value = loadSavedCounts()
    }

    private fun todayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    @Synchronized
    fun checkAndResetIfNewDay(): Boolean {
        val today = todayDateString()
        val savedDate = prefs.getString(KEY_LAST_RESET_DATE, null)
        if (savedDate != today) {
            val editor = prefs.edit()
            prefs.all.keys
                .filter { it.startsWith(PREFIX_COUNT) }
                .forEach { editor.remove(it) }
            editor.putString(KEY_LAST_RESET_DATE, today)
            editor.apply()
            _countsMap.value = emptyMap()
            return true
        }
        return false
    }

    private fun loadSavedCounts(): Map<Int, Int> {
        val map = mutableMapOf<Int, Int>()
        for ((key, value) in prefs.all) {
            if (key.startsWith(PREFIX_COUNT) && value is Int && value > 0) {
                val id = key.removePrefix(PREFIX_COUNT).toIntOrNull()
                if (id != null) {
                    map[id] = value
                }
            }
        }
        return map
    }

    fun incrementCount(dhikrId: Int): Int {
        checkAndResetIfNewDay()
        val current = _countsMap.value[dhikrId] ?: 0
        val next = current + 1
        prefs.edit().putInt("$PREFIX_COUNT$dhikrId", next).apply()
        _countsMap.value = _countsMap.value.toMutableMap().apply {
            put(dhikrId, next)
        }
        return next
    }

    fun resetSingleCount(dhikrId: Int) {
        prefs.edit().remove("$PREFIX_COUNT$dhikrId").apply()
        _countsMap.value = _countsMap.value.toMutableMap().apply {
            remove(dhikrId)
        }
    }

    fun resetAllCounts() {
        val editor = prefs.edit()
        prefs.all.keys
            .filter { it.startsWith(PREFIX_COUNT) }
            .forEach { editor.remove(it) }
        editor.putString(KEY_LAST_RESET_DATE, todayDateString())
        editor.apply()
        _countsMap.value = emptyMap()
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
        _themeMode.value = mode
    }

    fun setFontScale(option: FontScaleOption) {
        prefs.edit().putString(KEY_FONT_SCALE, option.key).apply()
        _fontScale.value = option
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_LAST_RESET_DATE = "last_reset_date"
        private const val PREFIX_COUNT = "dhikr_count_"
    }
}
