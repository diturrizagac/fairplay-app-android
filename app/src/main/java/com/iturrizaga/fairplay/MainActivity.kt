package com.iturrizaga.fairplay

import android.content.Intent
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.iturrizaga.fairplay.core.app.AppViewModel
import com.iturrizaga.fairplay.core.app.AppAction
import com.iturrizaga.fairplay.features.deeplink.DeepLinkAction
import com.iturrizaga.fairplay.ui.AppContent
import com.iturrizaga.fairplay.ui.components.ConvocadosBackdrop
import com.iturrizaga.fairplay.ui.theme.FairplayTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // The backdrop is always dark, so the bar icons stay light in both system themes.
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        if (savedInstanceState == null) openLink(intent)
        setContent {
            val state by viewModel.state.collectAsState()
            LocalizedContent(locale = state.language.locale) {
                FairplayTheme {
                    ConvocadosBackdrop {
                        Scaffold(modifier = Modifier.fillMaxSize(), containerColor = Color.Transparent) { _ ->
                            AppContent(viewModel)
                        }
                    }
                }
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openLink(intent)
    }

    private fun openLink(intent: Intent?) {
        intent?.dataString?.let { viewModel.send(AppAction.DeepLink(DeepLinkAction.Open(it))) }
    }
}

/**
 * Overrides LocalContext with a locale-configured context. That context is not an Activity,
 * and LocalActivity is derived by unwrapping LocalContext, so it would be null below this point.
 * The Activity is read from the outer context and provided explicitly, so dialogs can use it.
 *
 * Dialogs, sheets and menus open their own window and read their text from the Activity, not from
 * LocalContext, so the Activity's resources get the locale too.
 */
@Composable
internal fun LocalizedContent(locale: Locale, content: @Composable () -> Unit) {
    val outerContext = LocalContext.current
    val activity = LocalActivity.current
    val localizedContext = outerContext.withLocale(locale)
    remember(activity, locale, LocalConfiguration.current) { activity?.resources?.applyLocale(locale) }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalActivity provides activity,
        content = content
    )
}

private fun Context.withLocale(locale: Locale): Context {
    val config = Configuration(resources.configuration).apply { setLocale(locale) }
    return createConfigurationContext(config)
}

// Deprecated in favour of createConfigurationContext, which cannot reach an Activity that already exists.
@Suppress("DEPRECATION")
private fun Resources.applyLocale(locale: Locale) =
    updateConfiguration(Configuration(configuration).apply { setLocale(locale) }, displayMetrics)
