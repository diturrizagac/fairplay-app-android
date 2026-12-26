package com.iturrizaga.fairplay

import android.content.Intent
import android.content.Context
import android.content.ContextWrapper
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
 * Overrides the resources of LocalContext with the app's language. The context still wraps the
 * Activity, so screens can open other apps from it.
 *
 * Dialogs, sheets and menus open their own window and read their text from the Activity, not from
 * LocalContext, so the Activity's resources get the locale too.
 */
@Composable
internal fun LocalizedContent(locale: Locale, content: @Composable () -> Unit) {
    val outerContext = LocalContext.current
    val activity = LocalActivity.current
    val configuration = LocalConfiguration.current
    val localizedContext = remember(outerContext, locale, configuration) { outerContext.withLocale(locale) }
    remember(activity, locale, configuration) { activity?.resources?.applyLocale(locale) }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalActivity provides activity,
        content = content
    )
}

private fun Context.withLocale(locale: Locale): Context {
    val config = Configuration(resources.configuration).apply { setLocale(locale) }
    val localized = createConfigurationContext(config).resources
    return object : ContextWrapper(this) {
        override fun getResources(): Resources = localized
    }
}

// Deprecated in favour of createConfigurationContext, which cannot reach an Activity that already exists.
@Suppress("DEPRECATION")
private fun Resources.applyLocale(locale: Locale) =
    updateConfiguration(Configuration(configuration).apply { setLocale(locale) }, displayMetrics)
