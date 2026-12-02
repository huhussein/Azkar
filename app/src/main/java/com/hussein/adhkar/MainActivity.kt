package com.hussein.adhkar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hussein.adhkar.ui.AdhkarViewModel
import com.hussein.adhkar.ui.screens.CategoryDetailScreen
import com.hussein.adhkar.ui.screens.HomeScreen
import com.hussein.adhkar.ui.screens.SettingsScreen
import com.hussein.adhkar.ui.theme.AdhkarAppTheme

private sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data class Category(val name: String) : ScreenRoute
    data object Settings : ScreenRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val adhkarViewModel: AdhkarViewModel = viewModel()
            AdhkarRoot(viewModel = adhkarViewModel)
        }
    }
}

@Composable
private fun AdhkarRoot(viewModel: AdhkarViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkDailyReset()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val categories by viewModel.categories.collectAsState()
    val countsMap by viewModel.countsMap.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val fontScale by viewModel.fontScale.collectAsState()

    var currentScreenKey by rememberSaveable { mutableStateOf("home") }
    var selectedCategoryName by rememberSaveable { mutableStateOf("") }

    val currentScreen: ScreenRoute = when (currentScreenKey) {
        "category" -> ScreenRoute.Category(selectedCategoryName)
        "settings" -> ScreenRoute.Settings
        else -> ScreenRoute.Home
    }

    // فرض الاتجاه من اليمين إلى اليسار (RTL) في كل شاشات التطبيق
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        AdhkarAppTheme(themeMode = themeMode) {
            when (val screen = currentScreen) {
                is ScreenRoute.Home -> {
                    HomeScreen(
                        categories = categories,
                        onCategoryClick = { catName ->
                            selectedCategoryName = catName
                            currentScreenKey = "category"
                        },
                        onSettingsClick = {
                            currentScreenKey = "settings"
                        }
                    )
                }

                is ScreenRoute.Category -> {
                    BackHandler {
                        currentScreenKey = "home"
                    }

                    val catIndex = viewModel.orderedCategoryNames.indexOf(screen.name)
                    val prevCategory = if (catIndex > 0) viewModel.orderedCategoryNames[catIndex - 1] else null
                    val nextCategory = if (catIndex >= 0 && catIndex < viewModel.orderedCategoryNames.lastIndex) {
                        viewModel.orderedCategoryNames[catIndex + 1]
                    } else {
                        null
                    }

                    CategoryDetailScreen(
                        categoryName = screen.name,
                        items = viewModel.getItemsForCategory(screen.name),
                        countsMap = countsMap,
                        fontScale = fontScale,
                        previousCategoryName = prevCategory,
                        nextCategoryName = nextCategory,
                        onBackClick = { currentScreenKey = "home" },
                        onNavigateCategory = { targetCat ->
                            selectedCategoryName = targetCat
                            currentScreenKey = "category"
                        },
                        onIncrementDhikr = { id -> viewModel.incrementDhikr(id) },
                        onResetSingleDhikr = { id -> viewModel.resetSingleDhikr(id) }
                    )
                }

                is ScreenRoute.Settings -> {
                    BackHandler {
                        currentScreenKey = "home"
                    }

                    SettingsScreen(
                        currentThemeMode = themeMode,
                        currentFontScale = fontScale,
                        onSelectThemeMode = { viewModel.setThemeMode(it) },
                        onSelectFontScale = { viewModel.setFontScale(it) },
                        onResetAllToday = { viewModel.resetAllToday() },
                        onBackClick = { currentScreenKey = "home" }
                    )
                }
            }
        }
    }
}
