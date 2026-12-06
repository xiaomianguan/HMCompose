package hmcompose.example

import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.core.view.WindowCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import hmcompose.HmTheme
import hmcompose.hmDarkColors
import hmcompose.hmLightColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.hasExtra("dark")) {
            val dark = intent.getBooleanExtra("dark", false)
            val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        } else {
            enableEdgeToEdge()
        }
        setContent {
            val dark = intent.getBooleanExtra("dark", isSystemInDarkTheme())
            val background = if (dark) hmDarkColors().background else hmLightColors().background
            SideEffect {
                window.setBackgroundDrawable(ColorDrawable(background.toArgb()))
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            when {
                intent.hasExtra("shell") -> HmTheme(dark = dark) { AppShell(intent.getIntExtra("shell", 3)) }
                intent.getStringExtra("scene") == "spinner" -> HmTheme(dark = dark) { SpinnerScene() }
                intent.getStringExtra("scene") == "segments" -> HmTheme(dark = dark) { SegmentsScene() }
                intent.getStringExtra("scene") == "longlist" -> HmTheme(dark = dark) { LongListScene() }
                intent.getStringExtra("scene") == "chips" -> HmTheme(dark = dark) { ChipsScene() }
                intent.getStringExtra("scene") == "pickers" -> HmTheme(dark = dark) { PickersScene() }
                intent.getStringExtra("scene") == "refresh" -> HmTheme(dark = dark) { RefreshScene() }
                intent.getStringExtra("scene") == "popups" -> HmTheme(dark = dark) { PopupsScene() }
                intent.getStringExtra("scene") == "controls" -> HmTheme(dark = dark) { ControlsScene() }
                intent.getStringExtra("scene") == "charts" -> HmTheme(dark = dark) { ChartsScene() }
                intent.getStringExtra("scene") == "misc" -> HmTheme(dark = dark) { MiscScene() }
                intent.getStringExtra("scene") == "navfree" -> HmTheme(dark = dark) { NavFreeScene() }
                intent.getStringExtra("scene") == "forms" -> HmTheme(dark = dark) { FormsScene() }
                intent.getStringExtra("scene") == "inputs" -> HmTheme(dark = dark) { InputsScene() }
                intent.getStringExtra("scene") == "inputs-menu" -> HmTheme(dark = dark) { InputsScene(menu = true) }
                intent.getStringExtra("scene")?.startsWith("overlay-") == true ->
                    HmTheme(dark = dark) { OverlaysScene(intent.getStringExtra("scene")!!.removePrefix("overlay-")) }
                intent.getBooleanExtra("compare", false) -> ComparisonCatalog()
                intent.getBooleanExtra("catalog", false) -> Catalog()
                else -> {
                    val navigator = hmcompose.example.gallery.rememberSampleNavigator()
                    androidx.activity.compose.BackHandler(navigator.canPop) { navigator.pop() }
                    hmcompose.example.gallery.SampleApp(navigator, onDarkChange = { appDark ->
                        window.setBackgroundDrawable(ColorDrawable((if (appDark) hmDarkColors() else hmLightColors()).background.toArgb()))
                        WindowCompat.getInsetsController(window, window.decorView).apply {
                            isAppearanceLightStatusBars = !appDark
                            isAppearanceLightNavigationBars = !appDark
                        }
                    })
                }
            }
        }
    }
}
