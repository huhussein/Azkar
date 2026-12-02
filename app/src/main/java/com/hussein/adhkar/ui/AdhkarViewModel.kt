package com.hussein.adhkar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hussein.adhkar.data.AdhkarRepository
import com.hussein.adhkar.data.CategorySummary
import com.hussein.adhkar.data.DhikrItem
import com.hussein.adhkar.data.FontScaleOption
import com.hussein.adhkar.data.PreferencesManager
import com.hussein.adhkar.data.ThemeMode
import com.hussein.adhkar.data.categoryBadgeText
import com.hussein.adhkar.data.categorySubtitle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AdhkarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AdhkarRepository(application)
    private val prefsManager = PreferencesManager(application)

    val allItems: List<DhikrItem> = repository.loadAllAdhkar()

    val orderedCategoryNames: List<String> = allItems
        .map { it.category }
        .distinct()

    val countsMap: StateFlow<Map<Int, Int>> = prefsManager.countsMap
    val themeMode: StateFlow<ThemeMode> = prefsManager.themeMode
    val fontScale: StateFlow<FontScaleOption> = prefsManager.fontScale

    val categories: StateFlow<List<CategorySummary>> = countsMap
        .map { counts ->
            orderedCategoryNames.map { catName ->
                val catItems = allItems.filter { it.category == catName }
                val countable = catItems.filter { it.targetCount != null }
                val completed = countable.count { item ->
                    val current = counts[item.id] ?: 0
                    val target = item.targetCount ?: 1
                    current >= target
                }
                CategorySummary(
                    name = catName,
                    subtitle = categorySubtitle(catName),
                    totalItems = catItems.size,
                    countableItems = countable.size,
                    completedItems = completed,
                    badgeLabel = categoryBadgeText(catName, catItems.size)
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        // فحص مستمر كل ٣٠ ثانية لتصفير العدادات تلقائياً عند دخول يوم جديد أثناء فتح التطبيق
        viewModelScope.launch {
            while (isActive) {
                prefsManager.checkAndResetIfNewDay()
                delay(30_000L)
            }
        }
    }

    fun checkDailyReset() {
        prefsManager.checkAndResetIfNewDay()
    }

    fun getItemsForCategory(categoryName: String): List<DhikrItem> {
        return allItems.filter { it.category == categoryName }
    }

    fun incrementDhikr(dhikrId: Int): Int {
        return prefsManager.incrementCount(dhikrId)
    }

    fun resetSingleDhikr(dhikrId: Int) {
        prefsManager.resetSingleCount(dhikrId)
    }

    fun resetAllToday() {
        prefsManager.resetAllCounts()
    }

    fun setThemeMode(mode: ThemeMode) {
        prefsManager.setThemeMode(mode)
    }

    fun setFontScale(option: FontScaleOption) {
        prefsManager.setFontScale(option)
    }
}
