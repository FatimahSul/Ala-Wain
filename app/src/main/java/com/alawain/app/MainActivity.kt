package com.alawain.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alawain.app.ui.common.LightStatusBarIcons
import com.alawain.app.ui.navigation.AlaWainApp
import com.alawain.app.ui.settings.SettingsViewModel
import com.alawain.app.ui.setup.SetupScreen
import com.alawain.app.ui.setup.SetupViewModel
import com.alawain.app.ui.theme.AlaWainTheme
import com.alawain.app.ui.theme.isDark

/** AppCompatActivity, not ComponentActivity: changing the language inside the app needs it. */
class MainActivity : AppCompatActivity() {

    private val viewModel: SettingsViewModel by viewModels { SettingsViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            settings?.let { current ->
                val dark = current.appearance.isDark()
                // Runs before any screen's own effects, so the entry screen can still override it.
                DisposableEffect(dark) {
                    matchSystemBars(dark)
                    onDispose { }
                }
                AlaWainTheme(current) {
                    if (current.setupDone) {
                        AlaWainApp(
                            settings = current,
                            onThemeChange = viewModel::setTheme,
                            onAppearanceChange = viewModel::setAppearance,
                            onCycleStartDayChange = viewModel::setCycleStartDay,
                            onBudgetAlertsChange = viewModel::setBudgetAlerts,
                        )
                    } else {
                        val setup: SetupViewModel = viewModel(factory = SetupViewModel.Factory)
                        val failed by setup.failed.collectAsStateWithLifecycle()
                        LightStatusBarIcons()
                        SetupScreen(startDay = current.cycleStartDay, failed = failed, onFinish = setup::finish)
                    }
                }
            }
        }
    }

    /** Keeps the clock and battery icons readable when the app's look differs from the phone's. */
    private fun matchSystemBars(dark: Boolean) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
